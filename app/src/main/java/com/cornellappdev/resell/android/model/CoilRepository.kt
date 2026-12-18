package com.cornellappdev.resell.android.model

import android.content.Context
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import com.cornellappdev.resell.android.model.classes.ResellApiResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles background image URL loading.
 */
@Singleton
class CoilRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /**
     * Image states by URL, evicting least recently used past [MAX_CACHE_BYTES] of bitmaps.
     * Evicted images reload on next request, usually from Coil's cache.
     */
    private val imageCache = object : LruCache<String, Entry>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Entry): Int = value.bytes
    }

    /**
     * [bytes] is fixed per entry because LruCache requires a stable size; a new entry is put
     * once the bitmap loads.
     */
    private class Entry(
        val state: MutableStateFlow<ResellApiResponse<ImageBitmap>>,
        val bytes: Int = 0,
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Returns a [StateFlow] of an [ResellApiResponse] corresponding to a loading or loaded image
     * bitmap for the input [imageUrl], starting the load if it hasn't been started. If the image
     * previously resulted in an error, calling this function will attempt to re-load.
     *
     * Loads images with Coil.
     */
    fun imageState(imageUrl: String): StateFlow<ResellApiResponse<ImageBitmap>> {
        // A new image starts out as an error, so that loading it is the same as retrying it.
        val state = synchronized(imageCache) {
            imageCache.get(imageUrl)?.state
                ?: MutableStateFlow<ResellApiResponse<ImageBitmap>>(ResellApiResponse.Error)
                    .also { imageCache.put(imageUrl, Entry(it)) }
        }
        // compareAndSet so that only one of several callers starts the load.
        if (state.compareAndSet(ResellApiResponse.Error, ResellApiResponse.Pending)) {
            load(imageUrl, state)
        }
        return state.asStateFlow()
    }

    private fun load(imageUrl: String, state: MutableStateFlow<ResellApiResponse<ImageBitmap>>) {
        val imageRequest = ImageRequest.Builder(context)
            .data(imageUrl)
            .build()

        scope.launch {
            val drawable = context.imageLoader.execute(imageRequest).drawable
            if (drawable == null) {
                state.value = ResellApiResponse.Error
                return@launch
            }
            val bitmap = drawable.toBitmap()
            state.value = ResellApiResponse.Success(bitmap.asImageBitmap())
            // Re-put to count the bitmap's size, unless evicted or replaced while loading.
            synchronized(imageCache) {
                if (imageCache.get(imageUrl)?.state === state) {
                    imageCache.put(imageUrl, Entry(state, bitmap.allocationByteCount))
                }
            }
        }
    }

    private companion object {
        /** 1/8 of the heap, per Android's bitmap cache guidance. */
        val MAX_CACHE_BYTES = (Runtime.getRuntime().maxMemory() / 8)
            .coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }
}
