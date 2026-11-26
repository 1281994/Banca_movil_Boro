@file:OptIn(ExperimentalForeignApi::class)

package it.ioon.bancamovilboro.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.interop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.CoreFoundation.CFDataCreate
import platform.CoreFoundation.kCFAllocatorDefault
import platform.CoreGraphics.CGImageRelease
import platform.Foundation.NSDictionary
import platform.Foundation.NSNumber
import platform.ImageIO.CGImageSourceCopyPropertiesAtIndex
import platform.ImageIO.CGImageSourceCreateImageAtIndex
import platform.ImageIO.CGImageSourceCreateWithData
import platform.ImageIO.CGImageSourceGetCount
import platform.ImageIO.kCGImagePropertyGIFDelayTime
import platform.ImageIO.kCGImagePropertyGIFDictionary
import platform.ImageIO.kCGImagePropertyGIFUnclampedDelayTime
import platform.UIKit.UIImage
import platform.UIKit.UIImageView
import platform.UIKit.UIColor
import platform.UIKit.UIViewContentMode

private val SplashIosDecodeFallback = Color(0xFF001B48)

private fun decodeAnimatedGif(bytes: ByteArray): UIImage? {
    if (bytes.isEmpty()) return null
    return bytes.usePinned { pinned ->
        val cfData = CFDataCreate(
            kCFAllocatorDefault,
            pinned.addressOf(0).reinterpret(),
            bytes.size.convert(),
        ) ?: return@usePinned null
        val source = CGImageSourceCreateWithData(cfData, null) ?: return@usePinned null
        val count = CGImageSourceGetCount(source)
        if (count == 0uL) return@usePinned null
        if (count == 1uL) {
            val cg = CGImageSourceCreateImageAtIndex(source, 0uL, null) ?: return@usePinned null
            val img = UIImage.imageWithCGImage(cg)
            CGImageRelease(cg)
            return@usePinned img
        }
        val frames = mutableListOf<UIImage>()
        var totalDuration = 0.0
        for (i in 0uL until count) {
            val cg = CGImageSourceCreateImageAtIndex(source, i, null) ?: continue
            val frame = UIImage.imageWithCGImage(cg)
            CGImageRelease(cg)
            frames.add(frame)
            val props = CGImageSourceCopyPropertiesAtIndex(source, i, null) as? NSDictionary
            val gif = props?.objectForKey(kCGImagePropertyGIFDictionary) as? NSDictionary
            var delay = (gif?.objectForKey(kCGImagePropertyGIFUnclampedDelayTime) as? NSNumber)?.doubleValue ?: 0.0
            if (delay <= 0.0) {
                delay = (gif?.objectForKey(kCGImagePropertyGIFDelayTime) as? NSNumber)?.doubleValue ?: 0.0
            }
            if (delay < 0.02) delay = 0.1
            totalDuration += delay
        }
        if (frames.isEmpty()) return@usePinned null
        if (frames.size == 1) return@usePinned frames[0]
        UIImage.animatedImageWithImages(frames, duration = totalDuration)
    }
}

@Composable
actual fun SplashGifBackgroundImpl(bytes: ByteArray, modifier: Modifier) {
    var image by remember(bytes) { mutableStateOf<UIImage?>(null) }
    LaunchedEffect(bytes) {
        image = withContext(Dispatchers.Default) {
            decodeAnimatedGif(bytes)
        }
    }
    val img = image
    if (img == null) {
        Box(modifier.fillMaxSize().background(SplashIosDecodeFallback))
    } else {
        UIKitView(
            factory = {
                UIImageView().apply {
                    contentMode = UIViewContentMode.UIViewContentModeScaleAspectFill
                    clipsToBounds = true
                    // Evita fondo negro en GIF con transparencia.
                    opaque = false
                    backgroundColor = UIColor.clearColor
                    // Permite que el clickable del contenedor Compose reciba toques.
                    userInteractionEnabled = false
                }
            },
            update = { view ->
                view.image = img
            },
            modifier = modifier.fillMaxSize(),
            interactive = false,
        )
    }
}
