package com.tasklock.app.ui.selector

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tasklock.app.TaskLockApplication
import com.tasklock.app.data.repository.StrictActionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class InstalledAppItem(
    val packageName: String,
    val appName: String,
    val icon: ImageBitmap?
)

data class AppSelectorUiState(
    val apps: List<InstalledAppItem> = emptyList(),
    val blockedPackages: Set<String> = emptySet(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val strictModeActiveWithIncompleteTasks: Boolean = false
)

class AppSelectorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as TaskLockApplication).repository

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(true)

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    val uiState: StateFlow<AppSelectorUiState> = combine(
        _installedApps,
        repository.observeBlockedPackageNames(),
        _searchQuery,
        _isLoading,
        repository.strictModeEnabled,
        repository.observeTodayIncompleteCount()
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allApps = values[0] as List<InstalledAppItem>
        @Suppress("UNCHECKED_CAST")
        val blocked = values[1] as Set<String>
        val query = values[2] as String
        val loading = values[3] as Boolean
        val strictMode = values[4] as Boolean
        val incompleteCount = values[5] as Int

        val filtered = if (query.isBlank()) {
            allApps
        } else {
            val q = query.trim().lowercase()
            allApps.filter {
                it.appName.lowercase().contains(q) || it.packageName.lowercase().contains(q)
            }
        }.sortedWith(
            compareByDescending<InstalledAppItem> { blocked.contains(it.packageName) }
                .thenBy { it.appName.lowercase() }
        )

        AppSelectorUiState(
            apps = filtered,
            blockedPackages = blocked,
            searchQuery = query,
            isLoading = loading,
            strictModeActiveWithIncompleteTasks = strictMode && incompleteCount > 0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AppSelectorUiState()
    )

    init {
        loadInstalledApps()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleAppBlocked(app: InstalledAppItem, shouldBlock: Boolean) {
        viewModelScope.launch {
            when (val result = repository.setAppBlocked(app.packageName, app.appName, shouldBlock)) {
                is StrictActionResult.Success -> Unit
                is StrictActionResult.BlockedByStrictMode -> {
                    _events.emit(result.reason)
                }
            }
        }
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            _isLoading.value = true
            val apps = withContext(Dispatchers.IO) {
                val appContext = getApplication<Application>()
                val pm = appContext.packageManager
                val selfPackage = appContext.packageName

                val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }

                val resolveInfos = pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.MATCH_ALL
                )

                resolveInfos
                    .asSequence()
                    .mapNotNull { info ->
                        val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                        if (pkg == selfPackage) return@mapNotNull null
                        val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                        val iconBitmap = try {
                            info.loadIcon(pm)?.toBitmap(width = 96, height = 96)?.asImageBitmap()
                        } catch (_: Exception) {
                            null
                        }
                        InstalledAppItem(
                            packageName = pkg,
                            appName = label,
                            icon = iconBitmap
                        )
                    }
                    .distinctBy { it.packageName }
                    .sortedBy { it.appName.lowercase() }
                    .toList()
            }
            _installedApps.value = apps
            _isLoading.value = false
        }
    }
}
