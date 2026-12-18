package com.cornellappdev.resell.android.model.pdp

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads images by URL through the app's shared Coil [coil.ImageLoader], relying on its bounded
 * memory cache.
 */
@Singleton
class ImageBitmapLoader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /** Returns the image at [imageUrl], or null if it fails to load. */
    suspend fun getBitmap(imageUrl: String): ImageBitmap? {
        val request = ImageRequest.Builder(context)
            .data(imageUrl)
            .build()

        val result = context.imageLoader.execute(request)
        return if (result is SuccessResult) result.drawable.toBitmap().asImageBitmap() else null
    }
}
