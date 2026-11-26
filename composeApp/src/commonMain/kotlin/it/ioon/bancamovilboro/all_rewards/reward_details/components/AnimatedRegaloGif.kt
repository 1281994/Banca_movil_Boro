package it.ioon.bancamovilboro.all_rewards.reward_details.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import bancamovilboro.composeapp.generated.resources.Res
import it.ioon.bancamovilboro.auth.ui.SplashGifBackgroundImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val REGALO_GIF_RESOURCE_PATH = "drawable/regalo_animado.gif"
private val RewardGifBadgeBg = Color(0xFF001B48)

@Composable
fun AnimatedRegaloGif(modifier: Modifier = Modifier) {
    var bytes by remember { mutableStateOf<ByteArray?>(null) }
    LaunchedEffect(Unit) {
        bytes =
            withContext(Dispatchers.Default) {
                Res.readBytes(REGALO_GIF_RESOURCE_PATH)
            }
    }
    val gifBytes = bytes
    if (gifBytes == null) {
        Box(modifier = modifier)
    } else {
        Box(modifier = modifier.background(RewardGifBadgeBg)) {
            SplashGifBackgroundImpl(
                bytes = gifBytes,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
