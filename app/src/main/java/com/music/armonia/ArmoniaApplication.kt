package com.music.armonia

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import com.music.armonia.auth.AuthStore
import com.music.armonia.playback.AudioCache
import com.music.armonia.playback.LastPlayed
import com.music.armonia.data.innertube.Innertube
import com.music.armonia.data.LikeState
import com.music.armonia.data.settings.AppSettings
import com.music.armonia.data.history.PlaybackHistory
import com.music.armonia.data.settings.SearchHistory
import com.music.armonia.data.sources.SourceRegistry
import com.music.armonia.data.stats.ArtistFacts
import com.music.armonia.data.stats.ListeningStats
import com.music.armonia.download.Downloads
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ArmoniaApplication : Application(), SingletonImageLoader.Factory {

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            android.os.StrictMode.setThreadPolicy(
                android.os.StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyLog()
                    .build(),
            )
        }
        // Fast synchronous setups needed immediately for first frame
        AppSettings.init(this)
        // Cache location setup is path-only; keep it ready before the first
        // track can request cached lyrics.
        com.music.armonia.data.lyrics.LyricsRepository.init(this)
        com.music.armonia.playback.eq.EqualizerManager.init(this)
        com.music.armonia.playback.AudioOutputStatus.initMonitoring(this)
        authStore = AuthStore(this)

        // The Downloads manifest is what paints the local Downloads screen.
        // Hydrate it independently of slower optional startup stores so opening
        // that page never waits behind source/module initialization.
        kotlin.concurrent.thread(name = "armonia-download-index") {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND)
            Downloads.init(this@ArmoniaApplication)
        }

        // Offload non-blocking disk stores, encrypted keystores, and network observers
        // to a dedicated background startup thread so the main UI thread renders instantly at 120 FPS
        kotlin.concurrent.thread(name = "armonia-startup-init") {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND)
            val cookie = authStore.cookie
            Innertube.cookie = cookie
            if (cookie != null) {
                CoroutineScope(Dispatchers.IO).launch { Innertube.ensureSessionScope() }
            }

            SourceRegistry.init(this@ArmoniaApplication)
            com.music.armonia.data.sources.RemoteSourcesManager.init(this@ArmoniaApplication)
            CoroutineScope(Dispatchers.IO).launch {
                com.music.armonia.data.sources.RemoteSourcesManager.syncRemoteSources()
            }
            SearchHistory.init(this@ArmoniaApplication)
            PlaybackHistory.init(this@ArmoniaApplication)
            LikeState.init(this@ArmoniaApplication)
            LastPlayed.init(this@ArmoniaApplication)
            ListeningStats.init(this@ArmoniaApplication)
            ArtistFacts.init(this@ArmoniaApplication)
            AudioCache.init(this@ArmoniaApplication)
            com.music.armonia.playback.OutputDeviceCapability.init(this@ArmoniaApplication)
            com.music.armonia.playback.OriginalVersion.init(this@ArmoniaApplication)
            com.music.armonia.data.canvas.CanvasCache.init(this@ArmoniaApplication)
            com.music.armonia.data.canvas.CanvasRepository.init(this@ArmoniaApplication)

            if (AppSettings.consumeVersionUpdate(BuildConfig.VERSION_CODE)) {
                AudioCache.clear()
                SingletonImageLoader.get(this@ArmoniaApplication).let { loader ->
                    loader.memoryCache?.clear()
                    loader.diskCache?.clear()
                }
            }
        }
    }

    /**
     * Artwork loading, which was previously left entirely on Coil's defaults.
     *
     * The defaults aren't unreasonable, but the disk cache is sized at 2% of
     * free space — which on a full phone is the 10MB floor, a few screens of
     * covers, and covers are exactly the thing worth still having tomorrow.
     * Naming a directory alongside it keeps that cache somewhere identifiable
     * rather than in the process's temp dir.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val isLowRam = am?.isLowRamDevice == true || Runtime.getRuntime().maxMemory() < 256L * 1024 * 1024
        val memoryPercent = if (isLowRam) 0.06 else 0.10
        val maxDiskBytes = if (isLowRam) 60L * 1024 * 1024 else 120L * 1024 * 1024

        val imageOkHttpClient = com.music.armonia.data.Http.client.newBuilder()
            .addInterceptor { chain ->
                val request = chain.request()
                val newRequest = if (request.header("User-Agent") == null) {
                    request.newBuilder()
                        .header("User-Agent", "armonia/1.0 (Android)")
                        .build()
                } else request
                chain.proceed(newRequest)
            }
            .build()

        return ImageLoader.Builder(context)
            .components {
                add(coil3.network.okhttp.OkHttpNetworkFetcherFactory(callFactory = { imageOkHttpClient }))
                add(SvgDecoder.Factory(renderToBitmap = true))
            }
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, memoryPercent)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(maxDiskBytes)
                    .build()
            }
            // Instant image pop-in without triggering concurrent alpha animation loops on scroll
            .crossfade(false)
            .build()
    }

    companion object {
        lateinit var authStore: AuthStore
            private set
    }
}
