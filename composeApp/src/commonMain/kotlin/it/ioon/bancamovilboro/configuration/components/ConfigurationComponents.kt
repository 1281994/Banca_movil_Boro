package it.ioon.bancamovilboro.configuration.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.*
import it.ioon.bancamovilboro.configuration.model.SettingItem
import org.jetbrains.compose.resources.painterResource

private val BoroNavyText = Color(0xFF1F2E54)
private val BoroSlate = Color(0xFF94A3B8)
private val SwitchTrackOn = Color(0xFF1F2E54)

// Fondos circulares de iconos (Figma — misma apariencia en claro y oscuro)
private val IconBgNotificaciones = Color(0x15F59E0B)
private val IconBgModoOscuro = Color(0x156366F1)
private val IconBgContrasena = Color(0x151F2E54)
private val IconBgBiometrica = Color(0x1510B981)
private val IconBgDosPasos = Color(0x158B5CF6)
private val IconBgPrivacidad = Color(0x15EC4899)

@Composable
fun interFontFamily(): FontFamily = FontFamily(
    org.jetbrains.compose.resources.Font(Res.font.inter_regular, weight = FontWeight.Normal),
    org.jetbrains.compose.resources.Font(Res.font.inter_medium, weight = FontWeight.Medium),
    org.jetbrains.compose.resources.Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    org.jetbrains.compose.resources.Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
fun SettingRow(
    item: SettingItem,
    isDarkMode: Boolean = false,
    onClick: () -> Unit = {},
    onSwitchChange: (Boolean) -> Unit = {}
) {
    var switchState by remember(item.id) { mutableStateOf(item.initialSwitchState) }

    val checked =
        if (item.id == "dark_mode") isDarkMode
        else switchState

    val iconBackgroundColor =
        when {
            item.title.contains("Notificaciones") -> IconBgNotificaciones
            item.title.contains("Modo Oscuro") -> IconBgModoOscuro
            item.title.contains("Contraseña") -> IconBgContrasena
            item.title.contains("Biométrica") -> IconBgBiometrica
            item.title.contains("Dos Pasos") -> IconBgDosPasos
            item.title.contains("Privacidad") -> IconBgPrivacidad
            else -> IconBgContrasena
        }

    val titleColor = if (isDarkMode) Color.White else BoroNavyText
    val subtitleColor = if (isDarkMode) Color(0xFF94A3B8) else BoroSlate

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !item.hasSwitch) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Contenedor circular del icono (Figma)
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconBackgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(item.icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                colorFilter =
                    if (isDarkMode && item.id == "change_password") {
                        ColorFilter.tint(Color.White)
                    } else {
                        null
                    },
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(500),
                    color = titleColor
                )
            )
            if (item.subtitle != null) {
                Text(
                    text = item.subtitle,
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(400),
                        color = subtitleColor
                    )
                )
            }
        }

        if (item.hasSwitch) {
            Switch(
                checked = checked,
                onCheckedChange = {
                    if (item.id == "dark_mode") {
                        onSwitchChange(it)
                    } else {
                        switchState = it
                        onSwitchChange(it)
                    }
                },
                colors =
                    SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = SwitchTrackOn,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor =
                            if (isDarkMode) Color(0xFF3D4550) else Color(0xFFE2E8F0),
                        uncheckedBorderColor = Color.Transparent
                    )
            )
        } else {
            Image(
                painter = painterResource(Res.drawable.adelante),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, isDarkMode: Boolean = false) {
    Text(
        text = title,
        style = TextStyle(
            fontSize = 14.sp,
            fontFamily = interFontFamily(),
            fontWeight = FontWeight(500),
            color = if (isDarkMode) Color(0xFFCBD5E1) else BoroSlate
        ),
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
    )
}

@Composable
fun FooterNavigationItem(
    title: String,
    onClick: () -> Unit,
    isDarkMode: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = if (isDarkMode) BoroNavyText else Color.White
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(500),
                    color = if (isDarkMode) Color.White else BoroNavyText
                )
            )
            Image(
                painter = painterResource(Res.drawable.adelante),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                colorFilter =
                    if (isDarkMode) ColorFilter.tint(Color.White) else null,
            )
        }
    }
}
