package com.music.armonia.data

import android.content.Context
import com.music.armonia.data.model.HomeShelf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

/**
 * High-performance disk cache for armonia's Home feed.
 *
 * Implements Stale-While-Revalidate:
 * 1. The visible Home page loads cached shelves from disk on Dispatchers.IO.
 * 2. A background worker silently fetches fresh feed and updates disk cache.
 * 3. Stored in context.cacheDir so it never uses permanent user storage
 *    and can be safely reclaimed if device space is low.
 */
object HomeFeedCache {
    private const val CACHE_FILE_NAME = "home_feed_cache.json"
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }
    private val serializer = ListSerializer(HomeShelf.serializer())

    /** Loads and parses the cached shelves off the UI thread. */
    suspend fun load(context: Context): List<HomeShelf>? = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(context.cacheDir, CACHE_FILE_NAME)
            if (!file.exists() || file.length() == 0L) return@runCatching null
            val content = file.readText()
            json.decodeFromString(serializer, content).takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    /**
     * Asynchronously writes the shelves to disk cache via an atomic file swap
     * to prevent corrupted state on sudden termination.
     */
    fun save(context: Context, shelves: List<HomeShelf>) {
        if (shelves.size < 2) return // Don't overwrite cache with incomplete 1-shelf feed
        scope.launch {
            runCatching {
                val cacheDir = context.cacheDir
                val finalFile = File(cacheDir, CACHE_FILE_NAME)
                val tempFile = File(cacheDir, "$CACHE_FILE_NAME.tmp")

                val encoded = json.encodeToString(serializer, shelves)
                tempFile.writeText(encoded)
                if (tempFile.exists()) {
                    if (finalFile.exists()) finalFile.delete()
                    tempFile.renameTo(finalFile)
                }
            }
        }
    }

    /**
     * Clears the cached home feed from disk.
     */
    fun clear(context: Context) {
        runCatching {
            val file = File(context.cacheDir, CACHE_FILE_NAME)
            if (file.exists()) file.delete()
        }
    }
}

