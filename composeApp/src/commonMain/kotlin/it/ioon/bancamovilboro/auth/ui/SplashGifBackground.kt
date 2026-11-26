package it.ioon.bancamovilboro.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.Container
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource

private val SplashLoadPlaceholder = Color(0xFF001B48)

private const val SPLASH_GIF_RESOURCE_PATH = "drawable/splash_fondo.gif"

/**
 * Fondo adaptativo por tema:
 * - Oscuro: GIF animado splash_fondo.gif
 * - Claro: imagen estática Container.png
 *
 * [alwaysGif] permite forzar GIF sin importar el tema (usado por SplashScreen).
 */
@Composable
fun SplashGifBackground(
    modifier: Modifier,
    alwaysGif: Boolean = false,
) {
    if (!alwaysGif && !boroIsDarkTheme()) {
        Image(
            painter = painterResource(Res.drawable.Container),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = modifier.fillMaxSize(),
        )
        return
    }

    var bytes by remember { mutableStateOf<ByteArray?>(null) }
    LaunchedEffect(Unit) {
        bytes = withContext(Dispatchers.Default) {
            Res.readBytes(SPLASH_GIF_RESOURCE_PATH)
        }
    }
    when (val b = bytes) {
        null -> Box(modifier.fillMaxSize().background(SplashLoadPlaceholder))
        else -> SplashGifBackgroundImpl(bytes = b, modifier = modifier)
    }
}

@Composable
expect fun SplashGifBackgroundImpl(bytes: ByteArray, modifier: Modifier)
