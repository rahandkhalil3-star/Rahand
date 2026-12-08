package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage

@Composable
fun PlaceBannerImage(
    @DrawableRes bannerRes: Int,
    customImageBase64: String?,
    customImageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val decodedBitmap = remember(customImageBase64) {
        val raw = customImageBase64?.trim()
        if (raw.isNullOrEmpty()) {
            null
        } else {
            try {
                val bytes = Base64.decode(raw, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        }
    }

    when {
        decodedBitmap != null -> {
            Image(
                bitmap = decodedBitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        !customImageUrl.isNullOrBlank() && customImageUrl.trim().startsWith("https://") -> {
            AsyncImage(
                model = customImageUrl.trim(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                placeholder = painterResource(id = bannerRes),
                error = painterResource(id = bannerRes),
                modifier = modifier
            )
        }
        else -> {
            Image(
                painter = painterResource(id = bannerRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
    }
}
