package it.ioon.bancamovilboro.support.ui

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.*
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.support.components.AppUsageGuideSectionCard
import it.ioon.bancamovilboro.support.data.SupportRepository
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

private val GuideIntroCardBgDark = Color(0xFF191D21)

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold),
)

@Composable
fun AppUsageGuideScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = boroIsDarkTheme()
    val introShape = RoundedCornerShape(16.dp)

    Box(modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.icon_back),
                    contentDescription = "Regresar",
                    tint = Color.White,
                    modifier =
                        Modifier
                            .size(24.dp)
                            .clickable { onBack() },
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Guía de uso",
                    style =
                        TextStyle(
                            fontSize = 20.sp,
                            lineHeight = 28.sp,
                            fontFamily = interFontFamily(),
                            fontWeight = FontWeight(500),
                            color = Color.White,
                        ),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.width(40.dp))
            }

            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                        .then(
                            if (isDark) {
                                Modifier.background(color = GuideIntroCardBgDark, shape = introShape)
                            } else {
                                Modifier
                            },
                        ),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            if (isDark) Color.Transparent else Color.White.copy(alpha = 0.15f),
                    ),
                shape = introShape,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Conoce la aplicación",
                        style =
                            TextStyle(
                                fontSize = 18.sp,
                                lineHeight = 26.sp,
                                fontFamily = interFontFamily(),
                                fontWeight = FontWeight(600),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                            ),
                    )
                    Text(
                        text =
                            "Resumen de las secciones y lo que podés hacer en B'ORO Móvil.",
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = interFontFamily(),
                                fontWeight = FontWeight(400),
                                color = Color(0xB2FFFFFF),
                                textAlign = TextAlign.Center,
                            ),
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = boroSurfaceSheetColor(),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                ) {
                    Text(
                        text = "Secciones de la app",
                        style =
                            TextStyle(
                                fontSize = 18.sp,
                                lineHeight = 28.sp,
                                fontFamily = interFontFamily(),
                                fontWeight = FontWeight(600),
                                color = boroOnSurfacePrimary(),
                            ),
                        modifier = Modifier.padding(bottom = 16.dp),
                    )

                    SupportRepository.appUsageGuideSections.forEach { section ->
                        AppUsageGuideSectionCard(
                            section = section,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
