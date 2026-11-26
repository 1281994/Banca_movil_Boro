@file:OptIn(ExperimentalForeignApi::class)

package it.ioon.bancamovilboro.all_rewards.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.interop.UIKitView
import androidx.compose.ui.layout.ContentScale
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import it.ioon.bancamovilboro.network.createHttpClientEngine
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIImage
import platform.UIKit.UIImageView
import platform.UIKit.UIViewContentMode

@Composable
actual fun RewardProductImage(
    imageUrl: String?,
    fallback: DrawableResource,
    contentDescription: String?,
    modifier: Modifier,
    contentScale: ContentScale,
) {
    var loadedImage by remember(imageUrl) { mutableStateOf<UIImage?>(null) }
    var loadFinished by remember(imageUrl) { mutableStateOf(imageUrl.isNullOrBlank()) }
    val httpClient = remember { RewardProductImageHttpClient.get() }

    LaunchedEffect(imageUrl) {
        if (imageUrl.isNullOrBlank()) {
            loadedImage = null
            loadFinished = true
        } else {
            loadFinished = false
            loadedImage =
                withContext(Dispatchers.Default) {
                    loadImageFromUrl(httpClient, imageUrl)
                }
            loadFinished = true
        }
    }

    val uiImage = loadedImage
    if (uiImage != null) {
        UIKitView(
            factory = {
                UIImageView().apply {
                    image = uiImage
                    contentMode = UIViewContentMode.UIViewContentModeScaleAspectFill
                    clipsToBounds = true
                }
            },
            modifier = modifier,
            update = { view ->
                view.image = uiImage
            },
        )
    } else if (!loadFinished && !imageUrl.isNullOrBlank()) {
        Box(modifier = modifier.background(Color(0x14000000)))
    } else {
        Image(
            painter = painterResource(fallback),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    }
}

private suspend fun loadImageFromUrl(client: HttpClient, url: String): UIImage? {
    return try {
        val bytes: ByteArray = client.get(url).body()
        val data = bytes.toNSData()
        UIImage.imageWithData(data)
    } catch (_: Exception) {
        null
    }
}

private fun ByteArray.toNSData(): NSData =
    usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = size.toULong())
    }

private object RewardProductImageHttpClient {
    private val client: HttpClient by lazy {
        HttpClient(createHttpClientEngine())
    }

    fun get(): HttpClient = client
}
