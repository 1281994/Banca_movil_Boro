package it.ioon.bancamovilboro.configuration.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.*
import it.ioon.bancamovilboro.auth.BiometricAuthenticator
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.auth.BiometricPreferences
import it.ioon.bancamovilboro.configuration.components.*
import it.ioon.bancamovilboro.configuration.data.ConfigurationRepository
import it.ioon.bancamovilboro.theme.AppThemeController
import it.ioon.bancamovilboro.theme.LocalAppDarkMode
import org.jetbrains.compose.resources.painterResource

private val ConfigurationDarkContainer = Color(0xFF191D21)
private val ConfigurationDarkSheet = Color(0xFF121519)
private val ConfigurationDarkDivider = Color(0xFF2A3038)
@Composable
fun ConfigurationScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkMode = LocalAppDarkMode.current
    val biometricAvailable = BiometricAuthenticator.isAvailable()

    val sheetColor =
        if (isDarkMode) ConfigurationDarkSheet else Color(0xFFF8FAFC)
    val cardContainerColor =
        if (isDarkMode) ConfigurationDarkContainer else Color.White

    Box(modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.icon_back),
                contentDescription = "Regresar",
                tint = Color.White,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Configuración",
                style = TextStyle(
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(500),
                    color = Color.White,
                ),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(40.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Panel principal (claro u oscuro)
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = sheetColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 24.dp)
            ) {
                // Preferencias
                SectionHeader("Preferencias", isDarkMode = isDarkMode)
                Card(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column {
                        val visiblePreferenceOptions =
                            ConfigurationRepository.preferenceOptions.filter { item ->
                                // Composable oculto temporalmente: SettingRow (item.id = "notifications", "Notificaciones")
                                item.id != "notifications"
                            }
                        visiblePreferenceOptions.forEachIndexed { index, item ->
                            val itemWithState =
                                if (item.id == "dark_mode") {
                                    item.copy(initialSwitchState = isDarkMode)
                                } else {
                                    item
                                }
                            SettingRow(
                                item = itemWithState,
                                isDarkMode = isDarkMode,
                                onSwitchChange = { checked ->
                                    if (item.id == "dark_mode") {
                                        AppThemeController.setDarkMode(checked)
                                    }
                                }
                            )
                            if (index < visiblePreferenceOptions.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color =
                                        if (isDarkMode) ConfigurationDarkDivider
                                        else Color(0xFFF1F5F9)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Seguridad
                SectionHeader("Seguridad", isDarkMode = isDarkMode)
                Card(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column {
                        val visibleSecurityOptions =
                            ConfigurationRepository.securityOptions.filter { item ->
                                // Composable oculto temporalmente: SettingRow (item.id = "change_password", "Cambiar Contraseña")
                                // Composable oculto temporalmente: SettingRow (item.id = "two_step", "Verificación en Dos Pasos")
                                // Composable oculto temporalmente: SettingRow (item.id = "privacy", "Privacidad")
                                item.id != "change_password" &&
                                    item.id != "two_step" &&
                                    item.id != "privacy"
                            }
                        visibleSecurityOptions.forEachIndexed { index, item ->
                            val itemWithState =
                                if (item.id == "biometric") {
                                    item.copy(
                                        initialSwitchState = BiometricPreferences.isEnabled(),
                                        subtitle =
                                            if (biometricAvailable) {
                                                "Disponible en este dispositivo"
                                            } else {
                                                "No disponible en este dispositivo"
                                            }
                                    )
                                } else {
                                    item
                                }
                            SettingRow(
                                item = itemWithState,
                                isDarkMode = isDarkMode,
                                onSwitchChange = { checked ->
                                    if (item.id == "biometric") {
                                        BiometricPreferences.setEnabled(checked)
                                    }
                                }
                            )
                            if (index < visibleSecurityOptions.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color =
                                        if (isDarkMode) ConfigurationDarkDivider
                                        else Color(0xFFF1F5F9)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // App Info
                Card(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "Información de la App",
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontFamily = interFontFamily(),
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) Color.White else Color(0xFF1F2E54)
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        InfoRow(
                            "Versión",
                            ConfigurationRepository.appInfo.version,
                            isDarkMode = isDarkMode
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        InfoRow(
                            "Última actualización",
                            ConfigurationRepository.appInfo.lastUpdate,
                            isDarkMode = isDarkMode
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Composable oculto temporalmente: Button de "Buscar actualizaciones"
//                        Button(
//                            onClick = { },
//                            modifier = Modifier.fillMaxWidth().height(52.dp),
//                            shape = RoundedCornerShape(14.dp),
//                            colors =
//                                ButtonDefaults.buttonColors(
//                                    containerColor =
//                                        if (isDarkMode) Color(0xFF1F2E54)
//                                        else Color(0xFFF8FAFC),
//                                    contentColor =
//                                        if (isDarkMode) Color.White
//                                        else Color(0xFF1F2E54)
//                                )
//                        ) {
//                            Text(
//                                "Buscar actualizaciones",
//                                style = TextStyle(
//                                    fontSize = 15.sp,
//                                    fontFamily = interFontFamily(),
//                                    fontWeight = FontWeight.Medium
//                                )
//                            )
//                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Footer List
                val visibleFooterOptions =
                    ConfigurationRepository.footerOptions.filter { option ->
                        // Composable oculto temporalmente: FooterNavigationItem (option.id = "terms", "Términos y Condiciones")
                        // Composable oculto temporalmente: FooterNavigationItem (option.id = "policy", "Política de Privacidad")
                        // Composable oculto temporalmente: FooterNavigationItem (option.id = "licenses", "Licencias")
                        option.id != "terms" &&
                            option.id != "policy" &&
                            option.id != "licenses"
                    }
                visibleFooterOptions.forEach { option ->
                    FooterNavigationItem(
                        title = option.title,
                        onClick = { },
                        isDarkMode = isDarkMode
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                // Build version tag
                Text(
                    text = "App v${ConfigurationRepository.appInfo.version} - Build ${ConfigurationRepository.appInfo.buildNumber}",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight.Normal,
                        color =
                            if (isDarkMode) Color(0xFF94A3B8)
                            else Color(0xFFCBD5E1)
                    )
                )
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, isDarkMode: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = interFontFamily(),
                fontWeight = FontWeight.Normal,
                color = Color(0xFF94A3B8)
            )
        )
        Text(
            text = value,
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = interFontFamily(),
                fontWeight = FontWeight.Medium,
                color = if (isDarkMode) Color.White else Color(0xFF1F2E54)
            )
        )
    }
}
