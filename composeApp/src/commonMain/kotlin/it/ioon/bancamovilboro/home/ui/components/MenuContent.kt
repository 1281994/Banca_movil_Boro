package it.ioon.bancamovilboro.home.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.adelante
import bancamovilboro.composeapp.generated.resources.configuracion
import bancamovilboro.composeapp.generated.resources.historial_pagos
import bancamovilboro.composeapp.generated.resources.icon_user
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import bancamovilboro.composeapp.generated.resources.mis_prestamos
import bancamovilboro.composeapp.generated.resources.soporte
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.theme.BoroDarkInputFill
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import it.ioon.bancamovilboro.reusable_components.LogoutCard
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

// ---------------------------------------------------------------------------
// Colores base a usar
// ---------------------------------------------------------------------------
private val BoroNavy = Color(0xFF1A2744)
private val MenuDarkBg = Color(0xFF191D21)
private val MenuDarkProfileButton = Color(0x33FFFFFF)
private val MenuDarkDivider = Color(0xFF2A3038)
private val MenuSheetTopShape =
    RoundedCornerShape(
        topStart = 32.dp,
        topEnd = 32.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp,
    )

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
fun MenuContent(
    fullName: String,
    codCliente: String,
    onLogout: () -> Unit,
    onMyLoansClick: () -> Unit = {},
    onPaymentHistoryClick: () -> Unit = {},
    onSupportClick: () -> Unit = {},
    onConfigurationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val initials = fullName.split(" ").take(2).mapNotNull {
        if (it.isNotEmpty()) it.substring(0, 1).uppercase() else null 
    }.joinToString("")

    val interFont = interFontFamily()
    val isDark = boroIsDarkTheme()
    val scrollState = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState),
        ) {
            if (isDark) {
                MenuContentDark(
                    initials = initials,
                    fullName = fullName,
                    codCliente = codCliente,
                    interFont = interFont,
                    onProfileClick = onProfileClick,
                    onMyLoansClick = onMyLoansClick,
                    onPaymentHistoryClick = onPaymentHistoryClick,
                    onSupportClick = onSupportClick,
                    onConfigurationClick = onConfigurationClick,
                    onLogout = onLogout,
                )
            } else {
                MenuContentLight(
                    initials = initials,
                    fullName = fullName,
                    codCliente = codCliente,
                    interFont = interFont,
                    onProfileClick = onProfileClick,
                    onMyLoansClick = onMyLoansClick,
                    onPaymentHistoryClick = onPaymentHistoryClick,
                    onSupportClick = onSupportClick,
                    onConfigurationClick = onConfigurationClick,
                    onLogout = onLogout,
                )
            }
        }
    }
}

@Composable
private fun MenuHeaderSection(
    initials: String,
    fullName: String,
    codCliente: String,
    interFont: FontFamily,
    onProfileClick: () -> Unit,
    profileCardColor: Color,
    profileButtonColor: Color,
    profileIdColor: Color,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Menú de Usuario",
            style = TextStyle(
                fontFamily = interFont,
                fontSize = 20.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            ),
            modifier = Modifier.padding(horizontal = 24.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .background(color = profileCardColor, shape = RoundedCornerShape(16.dp))
                .padding(20.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(color = Color.White, shape = CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initials,
                            style = TextStyle(
                                fontFamily = interFont,
                                fontSize = 20.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.Medium,
                                color = BoroNavy,
                            ),
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = fullName,
                            style = TextStyle(
                                fontFamily = interFont,
                                fontSize = 18.sp,
                                lineHeight = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            ),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ID: $codCliente",
                            style = TextStyle(
                                fontFamily = interFont,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Normal,
                                color = profileIdColor,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onProfileClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = profileButtonColor,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = null,
                ) {
                    Text(
                        text = "Perfil",
                        style = TextStyle(
                            fontFamily = interFont,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun MenuContentDark(
    initials: String,
    fullName: String,
    codCliente: String,
    interFont: FontFamily,
    onProfileClick: () -> Unit,
    onMyLoansClick: () -> Unit,
    onPaymentHistoryClick: () -> Unit,
    onSupportClick: () -> Unit,
    onConfigurationClick: () -> Unit,
    onLogout: () -> Unit,
) {
    MenuHeaderSection(
        initials = initials,
        fullName = fullName,
        codCliente = codCliente,
        interFont = interFont,
        onProfileClick = onProfileClick,
        profileCardColor = MenuDarkBg,
        profileButtonColor = MenuDarkProfileButton,
        profileIdColor = Color(0xFF94A3B8),
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MenuSheetTopShape,
        colors = CardDefaults.cardColors(containerColor = MenuDarkBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        MenuSheetBody(
            interFont = interFont,
            isDarkMode = true,
            onProfileClick = onProfileClick,
            onMyLoansClick = onMyLoansClick,
            onPaymentHistoryClick = onPaymentHistoryClick,
            onSupportClick = onSupportClick,
            onConfigurationClick = onConfigurationClick,
            onLogout = onLogout,
        )
    }
}

@Composable
private fun MenuSheetBody(
    interFont: FontFamily,
    isDarkMode: Boolean,
    onProfileClick: () -> Unit,
    onMyLoansClick: () -> Unit,
    onPaymentHistoryClick: () -> Unit,
    onSupportClick: () -> Unit,
    onConfigurationClick: () -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, top = 24.dp, end = 24.dp),
    ) {
        Text(
            text = "Opciones de Cuenta & Configuración:",
            style = TextStyle(
                fontFamily = interFont,
                fontSize = 18.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDarkMode) Color.White else boroOnSurfacePrimary(),
            ),
            modifier = Modifier.padding(bottom = 20.dp),
        )

        if (isDarkMode) {
            Column(modifier = Modifier.fillMaxWidth()) {
                MenuOptionItem(
                    title = "Editar Perfil",
                    iconRes = Res.drawable.icon_user,
                    onClick = onProfileClick,
                    isDarkMode = true,
                )
                MenuOptionDivider(isDarkMode = true)

                MenuOptionItem(
                    title = "Mis Préstamos",
                    iconRes = Res.drawable.mis_prestamos,
                    onClick = onMyLoansClick,
                    isDarkMode = true,
                )
                MenuOptionDivider(isDarkMode = true)

                MenuOptionItem(
                    title = "Historial de Pagos",
                    iconRes = Res.drawable.historial_pagos,
                    onClick = onPaymentHistoryClick,
                    isDarkMode = true,
                )
                MenuOptionDivider(isDarkMode = true)

                MenuOptionItem(
                    title = "Ayuda y Soporte",
                    iconRes = Res.drawable.soporte,
                    onClick = onSupportClick,
                    isDarkMode = true,
                )
                MenuOptionDivider(isDarkMode = true)

                MenuOptionItem(
                    title = "Configuración",
                    iconRes = Res.drawable.configuracion,
                    onClick = onConfigurationClick,
                    isDarkMode = true,
                )
            }
        } else {
            MenuOptionsLightCard(
                onProfileClick = onProfileClick,
                onMyLoansClick = onMyLoansClick,
                onPaymentHistoryClick = onPaymentHistoryClick,
                onSupportClick = onSupportClick,
                onConfigurationClick = onConfigurationClick,
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        LogoutCard(onLogout = onLogout, lightBarInDarkMode = isDarkMode)

        MenuFooter(interFont)
    }
}

@Composable
private fun MenuOptionsLightCard(
    onProfileClick: () -> Unit,
    onMyLoansClick: () -> Unit,
    onPaymentHistoryClick: () -> Unit,
    onSupportClick: () -> Unit,
    onConfigurationClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .background(
                    color = Color(0x12000000),
                    shape = RoundedCornerShape(16.dp),
                ),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 4.dp,
                    spotColor = Color(0x1A000000),
                    ambientColor = Color(0x1A000000),
                    shape = RoundedCornerShape(16.dp),
                )
                .shadow(
                    elevation = 6.dp,
                    spotColor = Color(0x1A000000),
                    ambientColor = Color(0x1A000000),
                    shape = RoundedCornerShape(16.dp),
                )
                .background(color = Color.White, shape = RoundedCornerShape(16.dp)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
            ) {
                MenuOptionItem(
                    title = "Perfil",
                    iconRes = Res.drawable.icon_user,
                    onClick = onProfileClick,
                )
                MenuOptionDivider()

                MenuOptionItem(
                    title = "Mis Préstamos",
                    iconRes = Res.drawable.mis_prestamos,
                    onClick = onMyLoansClick,
                )
                MenuOptionDivider()

                MenuOptionItem(
                    title = "Historial de Pagos",
                    iconRes = Res.drawable.historial_pagos,
                    onClick = onPaymentHistoryClick,
                )
                MenuOptionDivider()

                MenuOptionItem(
                    title = "Ayuda y Soporte",
                    iconRes = Res.drawable.soporte,
                    onClick = onSupportClick,
                )
                MenuOptionDivider()

                MenuOptionItem(
                    title = "Configuración",
                    iconRes = Res.drawable.configuracion,
                    onClick = onConfigurationClick,
                )
            }
        }
    }
}

@Composable
private fun MenuContentLight(
    initials: String,
    fullName: String,
    codCliente: String,
    interFont: FontFamily,
    onProfileClick: () -> Unit,
    onMyLoansClick: () -> Unit,
    onPaymentHistoryClick: () -> Unit,
    onSupportClick: () -> Unit,
    onConfigurationClick: () -> Unit,
    onLogout: () -> Unit,
) {
    MenuHeaderSection(
        initials = initials,
        fullName = fullName,
        codCliente = codCliente,
        interFont = interFont,
        onProfileClick = onProfileClick,
        profileCardColor = Color.White.copy(alpha = 0.15f),
        profileButtonColor = Color.White.copy(alpha = 0.2f),
        profileIdColor = Color.White.copy(alpha = 0.7f),
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MenuSheetTopShape,
        colors = CardDefaults.cardColors(containerColor = boroSurfaceSheetColor()),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        MenuSheetBody(
            interFont = interFont,
            isDarkMode = false,
            onProfileClick = onProfileClick,
            onMyLoansClick = onMyLoansClick,
            onPaymentHistoryClick = onPaymentHistoryClick,
            onSupportClick = onSupportClick,
            onConfigurationClick = onConfigurationClick,
            onLogout = onLogout,
        )
    }
}

@Composable
private fun MenuFooter(interFont: FontFamily) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "App v1.0.0",
            style = TextStyle(
                fontFamily = interFont,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF94A3B8),
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )

        Text(
            text = "© 2026 Todos los derechos reservados",
            style = TextStyle(
                fontFamily = interFont,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF94A3B8),
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MenuOptionItem(
    title: String,
    iconRes: DrawableResource,
    colorOverride: Color? = null,
    isDarkMode: Boolean = false,
    darkIconWellColor: Color? = null,
    onClick: () -> Unit,
) {
    val iconWellColor =
        when {
            isDarkMode && darkIconWellColor != null -> darkIconWellColor
            isDarkMode -> BoroDarkInputFill
            else -> Color(0xFFF3F4F6)
        }
    val labelColor = colorOverride ?: if (isDarkMode) Color.White else BoroNavy
    val iconTint = colorOverride ?: if (isDarkMode) Color.White else BoroNavy

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color = iconWellColor, shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            style = TextStyle(
                fontFamily = interFontFamily(),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
                color = labelColor,
            ),
            modifier = Modifier.weight(1f),
        )

        Image(
            painter = painterResource(Res.drawable.adelante),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun MenuOptionDivider(isDarkMode: Boolean = false) {
    HorizontalDivider(
        modifier = Modifier.padding(start = 56.dp),
        thickness = 1.dp,
        color = if (isDarkMode) MenuDarkDivider else Color(0xFFF3F4F6),
    )
}

