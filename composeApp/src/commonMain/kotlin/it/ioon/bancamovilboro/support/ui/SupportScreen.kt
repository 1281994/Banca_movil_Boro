package it.ioon.bancamovilboro.support.ui

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.*
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.support.components.*
import it.ioon.bancamovilboro.support.data.SupportRepository
import it.ioon.bancamovilboro.support.data.openSupportContactOption
import it.ioon.bancamovilboro.support.model.FAQCategory
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import org.jetbrains.compose.resources.painterResource

private val SupportWelcomeCardBg = Color(0xFF191D21)

private sealed interface SupportSubScreen {
    data object Main : SupportSubScreen

    data object UsageGuide : SupportSubScreen

    data object FaqCategories : SupportSubScreen

    data class FaqCategoryDetail(
        val categoryId: String,
        val returnTo: SupportSubScreen,
    ) : SupportSubScreen
}

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    org.jetbrains.compose.resources.Font(Res.font.inter_regular, weight = FontWeight.Normal),
    org.jetbrains.compose.resources.Font(Res.font.inter_medium, weight = FontWeight.Medium),
    org.jetbrains.compose.resources.Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    org.jetbrains.compose.resources.Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
fun SupportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var subScreen by remember { mutableStateOf<SupportSubScreen>(SupportSubScreen.Main) }

    when (val screen = subScreen) {
        SupportSubScreen.UsageGuide ->
            AppUsageGuideScreen(onBack = { subScreen = SupportSubScreen.Main })
        SupportSubScreen.FaqCategories ->
            SupportFaqCategoriesScreen(
                onBack = { subScreen = SupportSubScreen.Main },
                onCategoryClick = { category ->
                    subScreen =
                        SupportSubScreen.FaqCategoryDetail(
                            categoryId = category.id,
                            returnTo = SupportSubScreen.FaqCategories,
                        )
                },
            )
        is SupportSubScreen.FaqCategoryDetail ->
            SupportFaqCategoryDetailScreen(
                categoryId = screen.categoryId,
                onBack = { subScreen = screen.returnTo },
            )
        SupportSubScreen.Main ->
            SupportScreenContent(
                onBack = onBack,
                onResourceCenterClick = { subScreen = SupportSubScreen.UsageGuide },
                onViewAllFaqClick = { subScreen = SupportSubScreen.FaqCategories },
                onFaqCategoryClick = { category ->
                    subScreen =
                        SupportSubScreen.FaqCategoryDetail(
                            categoryId = category.id,
                            returnTo = SupportSubScreen.Main,
                        )
                },
                modifier = modifier,
            )
    }
}

@Composable
private fun SupportScreenContent(
    onBack: () -> Unit,
    onResourceCenterClick: () -> Unit,
    onViewAllFaqClick: () -> Unit,
    onFaqCategoryClick: (FAQCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                text = "Ayuda y Soporte",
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
            Spacer(modifier = Modifier.width(40.dp)) // To center title
        }

        // Welcome Box (sobre fondo navy: glass en claro, oscura en dark)
        val isDark = boroIsDarkTheme()
        val welcomeShape = RoundedCornerShape(16.dp)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .then(
                    if (isDark) {
                        Modifier.background(color = SupportWelcomeCardBg, shape = welcomeShape)
                    } else {
                        Modifier
                    }
                ),
            colors = CardDefaults.cardColors(
                containerColor =
                    if (isDark) Color.Transparent else Color.White.copy(alpha = 0.15f),
            ),
            shape = welcomeShape,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "¿Cómo podemos ayudarte?",
                    style = TextStyle(
                        fontSize = 20.sp,
                        lineHeight = 28.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(600),
                        color = Color(0xFFFFFFFF),
                        textAlign = TextAlign.Center,
                    )
                )
                Text(
                    text = "Estamos aquí para resolver todas tus dudas",
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(400),
                        color = Color(0xB2FFFFFF),
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Main Content (White Sheet)
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = boroSurfaceSheetColor()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // Section: Contactanos
                Text(
                    text = "Contáctanos",
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(600),
                        color = boroOnSurfacePrimary(),
                    ),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                SupportRepository.contactOptions.forEach { option ->
                    ContactMethodCard(
                        option = option,
                        onClick = { openSupportContactOption(option.type, option.contactValue) },
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Section: Horario
                ScheduleCard(SupportRepository.schedule, modifier = Modifier.padding(bottom = 24.dp))

                // Section: Preguntas Frecuentes Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Preguntas Frecuentes",
                        style = TextStyle(
                            fontSize = 18.sp,
                            lineHeight = 28.sp,
                            fontFamily = interFontFamily(),
                            fontWeight = FontWeight(600),
                            color = boroOnSurfacePrimary(),
                        )
                    )
                    Text(
                        text = "Ver todas",
                        style = TextStyle(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = interFontFamily(),
                            fontWeight = FontWeight(500),
                            color = Color(0xFFD29A21),
                            textAlign = TextAlign.Center,
                        ),
                        modifier = Modifier.clickable { onViewAllFaqClick() },
                    )
                }

                SupportFaqCategoriesGrid(
                    categories = SupportRepository.faqCategories,
                    onCategoryClick = onFaqCategoryClick,
                    modifier = Modifier.padding(bottom = 24.dp),
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Section: Preguntas Populares
                Text(
                    text = "Preguntas Populares",
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(600),
                        color = boroOnSurfacePrimary(),
                    ),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                SupportFaqAccordionList(items = SupportRepository.loanFaqItems)

                Spacer(modifier = Modifier.height(12.dp))

                // Resource Center
                ResourceCenterCard(
                    onClick = onResourceCenterClick,
                )
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
        }
    }
}
