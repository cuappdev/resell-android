package com.cornellappdev.resell.android.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Makes a single photo picker. Still needs to have `.launch()` called.
 */
@Composable
fun singlePhotoPicker(onResult: (Uri?) -> Unit) =
    rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = onResult
    )

/** Max longest side, in px, for picked images; full-res camera photos can take ~50 MB. */
private const val MAX_PICKED_IMAGE_DIMENSION = 2048

/**
 * Decodes the image at [uri], downsampled by an integer factor to fit within
 * [MAX_PICKED_IMAGE_DIMENSION] (so it may land well under, e.g. 2100 px -> 1050 px). Returns null
 * if it can't be read.
 */
suspend fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return withContext(Dispatchers.IO) {
        try {
            ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(context.contentResolver, uri)
            ) { decoder, info, _ ->
                val longestSide = maxOf(info.size.width, info.size.height)
                val sampleSize = (longestSide + MAX_PICKED_IMAGE_DIMENSION - 1) /
                    MAX_PICKED_IMAGE_DIMENSION
                decoder.setTargetSampleSize(sampleSize.coerceAtLeast(1))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
