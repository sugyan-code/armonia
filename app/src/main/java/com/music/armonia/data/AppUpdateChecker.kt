package com.music.armonia.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Standalone build: in-app update fetching is permanently disabled.
 * Kept as a no-op stub so existing callers cannot perform any update network requests.
 */
object AppUpdateChecker {

    data class UpdateInfo(
        val version: String,
        val releaseUrl: String,
        val apkUrl: String?,
        val notes: String?,
        val apkSizeBytes: Long? = null,
    )

    private val _available = MutableStateFlow<UpdateInfo?>(null)
    val available = _available.asStateFlow()

    private val _latestKnown = MutableStateFlow<UpdateInfo?>(null)
    val latestKnown = _latestKnown.asStateFlow()

    private val _promptDialog = MutableStateFlow(false)
    val promptDialog = _promptDialog.asStateFlow()

    fun triggerDialog(scope: CoroutineScope? = null) = Unit

    fun consumeDialog() {
        _promptDialog.value = false
    }

    sealed interface DownloadState {
        data object Idle : DownloadState
        data class Downloading(
            val fraction: Float,
            val bytesDownloaded: Long = 0L,
            val totalBytes: Long = 0L,
        ) : DownloadState {
            val percent: Int get() = (fraction * 100).toInt()
        }
        data class Ready(val file: File) : DownloadState
        data class Failed(val message: String) : DownloadState
    }

    private val _download = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val download = _download.asStateFlow()

    sealed interface CheckResult {
        data class UpdateAvailable(val info: UpdateInfo) : CheckResult
        data class UpToDate(val currentVersion: String, val latestVersion: String) : CheckResult
        data class Error(val message: String) : CheckResult
    }

    suspend fun check(context: Context? = null): CheckResult =
        CheckResult.UpToDate("", "")

    suspend fun fetchLatest(): UpdateInfo? = null

    suspend fun clearCache(context: Context) = Unit

    suspend fun downloadApk(context: Context, explicitInfo: UpdateInfo? = null) = Unit

    fun cancelDownload() = Unit

    fun resetDownload() {
        _download.value = DownloadState.Idle
    }

    fun installApk(context: Context, file: File) = Unit

    fun isNewer(latest: String, current: String): Boolean = false

    fun ensureNotificationChannel(context: Context) = Unit

    fun startNetworkUpdateObserver(context: Context) = Unit

    fun schedulePeriodicCheck(context: Context) = Unit

    fun postUpdateNotification(context: Context, info: UpdateInfo) = Unit
}
