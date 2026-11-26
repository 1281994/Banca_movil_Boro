package it.ioon.bancamovilboro.all_rewards.reward_details.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Container
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.exitoso
import org.jetbrains.compose.resources.painterResource

private val BoroGreen = Color(0xFF10B981)
private val PointsCardShape = RoundedCornerShape(16.dp)
private fun formatWithThousandsSeparator(value: Int): String {
    val sign = if (value < 0) "-" else ""
    val digits = kotlin.math.abs(value).toString().reversed().chunked(3).joinToString(",").reversed()
    return sign + digits
}

@Composable
fun UserPointsStatusCard(
    userAvailablePoints: Int,
    requiredPoints: Int,
    modifier: Modifier = Modifier,
) {
    val hasEnoughPoints = userAvailablePoints >= requiredPoints

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = PointsCardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(PointsCardShape),
        ) {
            Image(
                painter = painterResource(Res.drawable.Container),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )

            UserPointsStatusCardContent(
                userAvailablePoints = userAvailablePoints,
                hasEnoughPoints = hasEnoughPoints,
            )
        }
    }
}

@Composable
private fun UserPointsStatusCardContent(
    userAvailablePoints: Int,
    hasEnoughPoints: Boolean,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Tus puntos disponibles",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formatWithThousandsSeparator(userAvailablePoints),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (hasEnoughPoints) {
                    Image(
                        painter = painterResource(Res.drawable.exitoso),
                        contentDescription = "Status",
                        modifier = Modifier.size(14.dp),
                    )
                } else {
                    Text(
                        text = "✕",
                        color = Color(0xFFEF4444),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text =
                        if (hasEnoughPoints) {
                            "¡Tienes suficientes puntos!"
                        } else {
                            "Puntos insuficientes"
                        },
                    color = if (hasEnoughPoints) BoroGreen else Color(0xFFEF4444),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        AnimatedRegaloGif(modifier = Modifier.size(48.dp))
    }
}
