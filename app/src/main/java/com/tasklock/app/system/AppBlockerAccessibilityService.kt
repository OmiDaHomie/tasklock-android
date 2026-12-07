package com.tasklock.app.system

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent
import com.tasklock.app.TaskLockApplication
import com.tasklock.app.data.repository.TaskLockRepository
import com.tasklock.app.ui.overlay.BlockedOverlayActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Monitors foreground window transitions in real time via AccessibilityService.
 *
 * When a user launches or switches to an app in the Room blocklist while today's
 * uncompleted task count is > 0, this service immediately launches [BlockedOverlayActivity]
 * over the distracting app.
 */
class AppBlockerAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private lateinit var repository: TaskLockRepository

    // Cached in-memory state updated reactively from Room so event interception is O(1)
    private val blockedPackagesCache = MutableStateFlow<Set<String>>(emptySet())
    private val incompleteCountCache = MutableStateFlow(0)

    // Debounce state to prevent overlay flickering or recursive triggers
    @Volatile
    private var lastBlockedPackage: String? = null

    @Volatile
    private var lastTriggerTimestampMs: Long = 0L

    override fun onCreate() {
        super.onCreate()
        repository = (application as TaskLockApplication).repository

        serviceScope.launch {
            repository.observeBlockedPackageNames().collectLatest { packages ->
                blockedPackagesCache.value = packages
            }
        }

        serviceScope.launch {
            repository.observeTodayIncompleteCount().collectLatest { count ->
                incompleteCountCache.value = count
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 100L
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }

        // Refresh date boundary in case the device crossed midnight while idle
        repository.refreshCurrentDate()

        val eventPackage = event.packageName?.toString()?.takeIf { it.isNotBlank() }
            ?: PermissionHelper.getForegroundPackageFromUsageStats(this)
            ?: return

        // Never intercept TaskLock itself or system UI/overlay components
        if (eventPackage == packageName || isIgnoredSystemPackage(eventPackage)) {
            return
        }

        val incompleteCount = incompleteCountCache.value
        if (incompleteCount <= 0) {
            return
        }

        val blockedPackages = blockedPackagesCache.value
        if (!blockedPackages.contains(eventPackage)) {
            return
        }

        // Debounce rapid consecutive window-state-changed bursts for the same package
        val now = System.currentTimeMillis()
        if (eventPackage == lastBlockedPackage &&
            (now - lastTriggerTimestampMs) < DEBOUNCE_WINDOW_MS
        ) {
            return
        }

        lastBlockedPackage = eventPackage
        lastTriggerTimestampMs = now

        launchBlockingOverlay(eventPackage)
    }

    private fun launchBlockingOverlay(blockedPackageName: String) {
        val appLabel = resolveAppLabel(blockedPackageName)
        val intent = Intent(this, BlockedOverlayActivity::class.java).apply {
            putExtra(BlockedOverlayActivity.EXTRA_BLOCKED_PACKAGE, blockedPackageName)
            putExtra(BlockedOverlayActivity.EXTRA_BLOCKED_APP_NAME, appLabel)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION
            )
        }
        startActivity(intent)
    }

    private fun resolveAppLabel(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName
        }
    }

    private fun isIgnoredSystemPackage(pkg: String): Boolean {
        return pkg == "com.android.systemui" ||
            pkg == "android" ||
            pkg.contains("inputmethod", ignoreCase = true)
    }

    override fun onInterrupt() {
        // Required override; no-op
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val DEBOUNCE_WINDOW_MS = 1_200L
    }
}
