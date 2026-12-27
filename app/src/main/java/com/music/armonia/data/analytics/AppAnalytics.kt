package com.music.armonia.data.analytics

import android.content.Context

/** Standalone build: analytics and telemetry are permanently disabled. */
object AppAnalytics {
    fun init(context: Context) = Unit
    fun logSongPlayed(title: String, artist: String) = Unit
}
