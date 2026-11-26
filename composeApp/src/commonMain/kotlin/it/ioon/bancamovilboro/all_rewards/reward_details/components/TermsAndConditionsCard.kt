package it.ioon.bancamovilboro.all_rewards.reward_details.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.ioon.bancamovilboro.theme.boroIsDarkTheme

private val BoroNavy = Color(0xFF1F2E54)
private val BoroGold = Color(0xFFD4A843)
private val BoroGray = Color(0xFF64748B)
private val TermsCardShape = RoundedCornerShape(16.dp)

@Composable
fun TermsAndConditionsCard(
    terms: List<String>,
    modifier: Modifier = Modifier,
) {
    if (terms.isEmpty()) return

    val dark = boroIsDarkTheme()
    val titleColor = if (dark) Color.White else BoroNavy
    val termColor = if (dark) Color(0xFF94A3B8) else BoroGray

    if (dark) {
        Column(
            modifier =
                modifier
                    .fillMaxWidth()
                    .rewardDetailDarkCard()
                    .padding(RewardDetailDarkCardPadding),
        ) {
            TermsAndConditionsContent(
                terms = terms,
                titleColor = titleColor,
                termColor = termColor,
            )
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = TermsCardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                TermsAndConditionsContent(
                    terms = terms,
                    titleColor = titleColor,
                    termColor = termColor,
                )
            }
        }
    }
}

@Composable
private fun TermsAndConditionsContent(
    terms: List<String>,
    titleColor: Color,
    termColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 16.dp),
    ) {
        Text(
            text = "ⓘ",
            color = titleColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = "Términos y Condiciones",
            color = titleColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        terms.forEach { term ->
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier =
                        Modifier
                            .padding(top = 8.dp, end = 12.dp)
                            .size(6.dp)
                            .background(BoroGold, CircleShape),
                )
                Text(
                    text = term,
                    color = termColor,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                )
            }
        }
    }
}
