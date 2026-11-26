package it.ioon.bancamovilboro.perfil.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.*
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.cedula
import bancamovilboro.composeapp.generated.resources.calendario
import bancamovilboro.composeapp.generated.resources.camara
import bancamovilboro.composeapp.generated.resources.perfil
import bancamovilboro.composeapp.generated.resources.telefono
import bancamovilboro.composeapp.generated.resources.ubicacion
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.perfil.data.PerfilRepository
import it.ioon.bancamovilboro.theme.BoroDarkInputFill
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private val BoroNavy = Color(0xFF1A2744)
private val BoroGold = Color(0xFFD4A843)
private val BoroSlate = Color(0xFF94A3B8)
private val PerfilDarkBg = Color(0xFF191D21)
private val PerfilDarkBorder = Color(0xCC2660F3)
private val PerfilSheetTopShape =
    RoundedCornerShape(
        topStart = 32.dp,
        topEnd = 32.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp,
    )

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    org.jetbrains.compose.resources.Font(Res.font.inter_regular, weight = FontWeight.Normal),
    org.jetbrains.compose.resources.Font(Res.font.inter_medium, weight = FontWeight.Medium),
    org.jetbrains.compose.resources.Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    org.jetbrains.compose.resources.Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
fun PerfilScreen(
    repository: PerfilRepository,
    onBack: () -> Unit
) {
    val perfil = repository.perfil.collectAsState().value
    
    val initials = perfil.fullName.split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .map { it.first().uppercase() }
        .joinToString("")

    val isDark = boroIsDarkTheme()

    Box(Modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
        // Header (Row style like Support)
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
                text = "Mi Perfil",
                style = TextStyle(
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(500),
                    color = Color(0xFFFFFFFF),
                ),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        // Profile Info (Removed Glassmorphism Card as requested)
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.White, CircleShape)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (perfil.photoUrl != null) {
                    Image(
                        painter = painterResource(Res.drawable.camara),
                        contentDescription = "Foto de perfil",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = initials,
                        style = TextStyle(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = BoroNavy,
                            fontFamily = interFontFamily()
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = perfil.fullName,
                style = TextStyle(
                    fontSize = 22.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(600),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            )
            Text(
                text = "ID: ${perfil.id}",
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(400),
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxSize(),
            shape = PerfilSheetTopShape,
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) PerfilDarkBg else boroSurfaceSheetColor(),
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text(
                    text = "Información Personal",
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(600),
                        color = if (isDark) Color.White else boroOnSurfacePrimary(),
                    ),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                PerfilFieldCard(
                    label = "Nombre Completo",
                    value = perfil.fullName,
                    iconRes = Res.drawable.perfil,
                )
                PerfilFieldCard(
                    label = "Apellidos",
                    value = perfil.apellidos,
                    iconRes = Res.drawable.perfil,
                )
                PerfilFieldCard(
                    label = "Cédula",
                    value = perfil.cedula,
                    iconRes = Res.drawable.cedula,
                )
                PerfilFieldCard(
                    label = "Teléfono",
                    value = perfil.phone,
                    iconRes = Res.drawable.telefono,
                )
                PerfilFieldCard(
                    label = "Fecha de nacimiento",
                    value = perfil.birthDate,
                    iconRes = Res.drawable.calendario,
                )
                PerfilFieldCard(
                    label = "Dirección",
                    value = perfil.address,
                    iconRes = Res.drawable.ubicacion,
                )
                PerfilFieldCard(
                    label = "Barrio",
                    value = perfil.barrio,
                    iconRes = Res.drawable.ubicacion,
                )

                Spacer(modifier = Modifier.height(24.dp))

                /*
                // Oculto: edición de perfil no disponible por ahora
                Button(
                    onClick = onEditClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BoroNavy),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Actualizar Datos",
                        fontSize = 16.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                */

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        }
    }
}

@Composable
private fun PerfilFieldCard(
    label: String,
    value: String,
    iconRes: DrawableResource,
) {
    val isDark = boroIsDarkTheme()

    if (isDark) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .border(
                    width = 1.dp,
                    color = PerfilDarkBorder,
                    shape = RoundedCornerShape(16.dp),
                )
                .padding(16.dp),
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 13.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(500),
                    color = BoroSlate,
                ),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BoroDarkInputFill, RoundedCornerShape(50)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .size(18.dp),
                )

                Text(
                    text = value,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(500),
                        color = Color.White,
                    ),
                )
            }
        }
    } else {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(iconRes),
                        contentDescription = label,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = interFontFamily(),
                            fontWeight = FontWeight(500),
                            color = BoroSlate,
                        ),
                    )
                    Text(
                        text = value,
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontFamily = interFontFamily(),
                            fontWeight = FontWeight(600),
                            color = boroOnSurfacePrimary(),
                        ),
                    )
                }
            }
        }
    }
}
