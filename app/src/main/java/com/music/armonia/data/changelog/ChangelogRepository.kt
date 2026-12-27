package com.music.armonia.data.changelog

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ReleaseChangelog(
    val version: String,
    val date: String,
    val isLatest: Boolean = false,
    val summary: String,
    val items: List<String>,
)

/** Standalone build: remote changelog fetching is permanently disabled. */
object ChangelogRepository {
    val FALLBACK_RELEASES: List<ReleaseChangelog> = emptyList()

    private val _releases = MutableStateFlow<List<ReleaseChangelog>>(emptyList())
    val releases = _releases.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    suspend fun refresh(force: Boolean = false) = Unit
}
