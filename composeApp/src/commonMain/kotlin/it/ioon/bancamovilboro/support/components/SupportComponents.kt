package it.ioon.bancamovilboro.support.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.adelante
import bancamovilboro.composeapp.generated.resources.hoja_morada
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import bancamovilboro.composeapp.generated.resources.pregunta
import bancamovilboro.composeapp.generated.resources.telefono_white
import it.ioon.bancamovilboro.support.model.AppUsageGuideSection
import it.ioon.bancamovilboro.support.model.ContactOption
import it.ioon.bancamovilboro.support.model.FAQCategory
import it.ioon.bancamovilboro.support.model.SupportContactType
import it.ioon.bancamovilboro.support.model.SupportFaqItem
import it.ioon.bancamovilboro.support.model.SupportSchedule
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

private val BoroGold = Color(0xFFD4A843)
private val BoroSlate = Color(0xFF94A3B8)
private val SupportScheduleGradientStart = Color(0xFF3B82F6)
private val SupportScheduleGradientEnd = Color(0xFF1D4ED8)

@Composable
private fun supportScheduleGradientBrush(): Brush =
    Brush.horizontalGradient(
        colors = listOf(SupportScheduleGradientStart, SupportScheduleGradientEnd),
    )
private val SupportDarkCardBg = Color(0xFF191D21)
private val SupportDarkCardBorder = Color(0xCC2660F3)
private val SupportLightCardBg = Color.White
private val ResourceCenterIconBgLight = Color(0xFFF5F3FF)
private val ResourceCenterIconBgDark = Color(0x15A851FD)

@Composable
private fun Modifier.supportThemedCard(shape: Shape): Modifier {
    val isDark = boroIsDarkTheme()
    return if (isDark) {
        border(width = 1.dp, color = SupportDarkCardBorder, shape = shape)
            .background(color = SupportDarkCardBg, shape = shape)
    } else {
        background(color = SupportLightCardBg, shape = shape)
    }
}

@Composable
private fun supportCardTitleColor(): Color =
    if (boroIsDarkTheme()) Color.White else boroOnSurfacePrimary()

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold),
)

@Composable
fun ContactMethodCard(
    option: ContactOption,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = boroIsDarkTheme()
    val (bgColor, tint) = when (option.type) {
        SupportContactType.WHATSAPP ->
            (if (isDark) Color(0x1510B981) else Color(0xFFF0FDF4)) to Color(0xFF10B981)
        SupportContactType.PHONE ->
            (if (isDark) Color(0x153B82F6) else Color(0xFFEFF6FF)) to Color(0xFF3B82F6)
        SupportContactType.EMAIL ->
            (if (isDark) Color(0x15F59E0B) else Color(0xFFFFF7ED)) to Color(0xFFF59E0B)
    }
    val iconBg =
        when (option.type) {
            SupportContactType.WHATSAPP -> Color(0x1510B981)
            else -> bgColor
        }

    val cardShape = RoundedCornerShape(20.dp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .supportThemedCard(cardShape),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(option.icon),
                    contentDescription = option.title,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 27.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(600),
                        color = supportCardTitleColor(),
                    )
                )
                Text(
                    text = option.subtitle,
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(400),
                        color = BoroSlate,
                    )
                )
            }

            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = bgColor,
                    contentColor = tint
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(
                    text = option.buttonText,
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(500),
                        color = tint,
                        textAlign = TextAlign.Center,
                    )
                )
            }
        }
    }
}

@Composable
fun ScheduleCard(
    schedule: SupportSchedule,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(16.dp)
    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .background(brush = supportScheduleGradientBrush(), shape = cardShape),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(Res.drawable.telefono_white),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Horario de Atención",
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 27.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(600),
                        color = Color(0xFFFFFFFF),
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            ScheduleRow(schedule.weekdayRange, schedule.weekdayHours)
            Spacer(modifier = Modifier.height(8.dp))
            ScheduleRow(schedule.saturdayRange, schedule.saturdayHours)
            Spacer(modifier = Modifier.height(8.dp))
            ScheduleRow(schedule.sundayRange, schedule.sundayStatus)
        }
    }
}

@Composable
private fun ScheduleRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontFamily = interFontFamily(),
                fontWeight = FontWeight(400),
                color = Color(0xCCFFFFFF),
            )
        )
        Text(
            text = value,
            style = TextStyle(
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontFamily = interFontFamily(),
                fontWeight = FontWeight(500),
                color = Color(0xFFFFFFFF),
            )
        )
    }
}

@Composable
fun SupportFaqCategoriesGrid(
    categories: List<FAQCategory>,
    onCategoryClick: (FAQCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        for (i in categories.indices step 2) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FAQCategoryCard(
                    category = categories[i],
                    onClick = { onCategoryClick(categories[i]) },
                    modifier = Modifier.weight(1f),
                )
                if (i + 1 < categories.size) {
                    FAQCategoryCard(
                        category = categories[i + 1],
                        onClick = { onCategoryClick(categories[i + 1]) },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun FAQCategoryCard(
    category: FAQCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = boroIsDarkTheme()
    val cardShape = RoundedCornerShape(16.dp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier.supportThemedCard(cardShape)
                } else {
                    Modifier
                        .shadow(
                            elevation = 4.dp,
                            shape = cardShape,
                            spotColor = Color.Black.copy(alpha = 0.08f),
                        )
                        .background(color = SupportLightCardBg, shape = cardShape)
                },
            ),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp).clickable { onClick() }
        ) {
            Image(
                painter = painterResource(category.icon),
                contentDescription = category.title,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = category.title,
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(600),
                    color = supportCardTitleColor(),
                )
            )
            Text(
                text = "${category.questionCount} preguntas",
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(400),
                    color = BoroSlate,
                )
            )
        }
    }
}

private val FaqCollapsedBorder = Color(0xFFE2E8F0)
private val FaqExpandedAnswerColor = Color(0xCCFFFFFF)

@Composable
fun SupportFaqAccordionList(
    items: List<SupportFaqItem>,
    modifier: Modifier = Modifier,
) {
    var expandedId by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.forEach { item ->
            SupportFaqAccordionItem(
                item = item,
                expanded = expandedId == item.id,
                onToggle = {
                    expandedId = if (expandedId == item.id) null else item.id
                },
            )
        }
    }
}

@Composable
fun SupportFaqAccordionItem(
    item: SupportFaqItem,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = boroIsDarkTheme()
    val cardShape = RoundedCornerShape(16.dp)
    val containerColor =
        when {
            expanded -> Color.Transparent
            isDark -> SupportDarkCardBg
            else -> Color.White
        }
    val questionColor =
        if (expanded) Color.White else supportCardTitleColor()
    val answerColor =
        if (expanded) FaqExpandedAnswerColor else if (isDark) Color(0xFFCBD5E1) else BoroSlate

    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    when {
                        expanded ->
                            Modifier.background(
                                brush = supportScheduleGradientBrush(),
                                shape = cardShape,
                            )
                        isDark -> Modifier.supportThemedCard(cardShape)
                        else -> Modifier.border(1.dp, FaqCollapsedBorder, cardShape)
                    },
                ),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.pregunta),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = "${item.number}. ${item.question}",
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(500),
                        color = questionColor,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Image(
                    painter = painterResource(Res.drawable.adelante),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = item.answer,
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(400),
                        color = answerColor,
                    ),
                    modifier = Modifier.padding(start = 36.dp),
                )
            }
        }
    }
}

@Composable
fun AppUsageGuideSectionCard(
    section: AppUsageGuideSection,
    modifier: Modifier = Modifier,
) {
    val isDark = boroIsDarkTheme()
    val iconBg = if (isDark) ResourceCenterIconBgDark else ResourceCenterIconBgLight
    val cardShape = RoundedCornerShape(16.dp)

    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .supportThemedCard(cardShape),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(section.icon),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = section.title,
                    style =
                        TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = interFontFamily(),
                            fontWeight = FontWeight(600),
                            color = supportCardTitleColor(),
                        ),
                )
            }
            Text(
                text = section.summary,
                style =
                    TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(400),
                        color = BoroSlate,
                    ),
            )
            section.highlights.forEach { highlight ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = "•",
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = interFontFamily(),
                                fontWeight = FontWeight(600),
                                color = Color(0xFFD29A21),
                            ),
                    )
                    Text(
                        text = highlight,
                        style =
                            TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontFamily = interFontFamily(),
                                fontWeight = FontWeight(400),
                                color = if (isDark) Color(0xFFCBD5E1) else BoroSlate,
                            ),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
fun ResourceCenterCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = boroIsDarkTheme()
    val iconBg = if (isDark) ResourceCenterIconBgDark else ResourceCenterIconBgLight
    val cardShape = RoundedCornerShape(16.dp)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .supportThemedCard(cardShape),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.hoja_morada),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Centro de Recursos",
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 27.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(600),
                        color = supportCardTitleColor(),
                    )
                )
                Text(
                    text = "Guías y tutoriales",
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(400),
                        color = BoroSlate,
                    )
                )
            }
            
            Image(
                painter = painterResource(Res.drawable.adelante),
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
