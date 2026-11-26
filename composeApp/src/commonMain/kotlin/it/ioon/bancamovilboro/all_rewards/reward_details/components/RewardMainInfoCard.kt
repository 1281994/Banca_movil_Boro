package it.ioon.bancamovilboro.all_rewards.reward_details.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import bancamovilboro.composeapp.generated.resources.canasta_basica_de_alimentos
import it.ioon.bancamovilboro.all_rewards.components.RewardProductImage
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.estrella_blanca
import bancamovilboro.composeapp.generated.resources.exitoso
import it.ioon.bancamovilboro.all_rewards.model.RewardProduct
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import org.jetbrains.compose.resources.painterResource

private val BoroNavy = Color(0xFF1F2E54)
private val BoroGold = Color(0xFFD4A843)
private val BoroGray = Color(0xFF94A3B8)
private val BoroGreen = Color(0xFF10B981)
private val RewardCardShape = RoundedCornerShape(16.dp)

/** Card solo con la imagen del producto y la etiqueta de puntos. */
@Composable
fun RewardHeroImageCard(
    product: RewardProduct,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RewardCardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RewardCardShape),
        ) {
            RewardProductImage(
                imageUrl = product.imageUrl,
                fallback = product.imageRes ?: Res.drawable.canasta_basica_de_alimentos,
                contentDescription = product.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            Row(
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(color = BoroGold, shape = RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.estrella_blanca),
                    contentDescription = "Puntos",
                    modifier = Modifier.size(14.dp),
                    contentScale = ContentScale.Fit,
                )
                Text(
                    text = "${product.points}",
                    fontSize = 15.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** Card con categoría, título, descripción y stock (sin imagen). */
@Composable
fun RewardMainInfoCard(
    product: RewardProduct,
    modifier: Modifier = Modifier,
) {
    val dark = boroIsDarkTheme()

    val categoryColor = if (dark) BoroGray else BoroGray
    val titleColor = if (dark) Color.White else BoroNavy
    val descriptionColor = if (dark) Color(0xFF94A3B8) else Color(0xFF64748B)

    if (dark) {
        Column(
            modifier =
                modifier
                    .fillMaxWidth()
                    .rewardDetailDarkCard()
                    .padding(RewardDetailDarkCardPadding),
        ) {
            RewardMainInfoContent(
                product = product,
                categoryColor = categoryColor,
                titleColor = titleColor,
                descriptionColor = descriptionColor,
            )
        }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RewardCardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
            ) {
                RewardMainInfoContent(
                    product = product,
                    categoryColor = categoryColor,
                    titleColor = titleColor,
                    descriptionColor = descriptionColor,
                )
            }
        }
    }
}

@Composable
private fun RewardMainInfoContent(
    product: RewardProduct,
    categoryColor: Color,
    titleColor: Color,
    descriptionColor: Color,
) {
    Text(
        text = product.categoryName,
        fontSize = 14.sp,
        color = categoryColor,
        fontWeight = FontWeight.Normal,
    )

    Spacer(modifier = Modifier.height(4.dp))

    Text(
        text = product.title,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        color = titleColor,
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = product.description,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = descriptionColor,
    )

    Spacer(modifier = Modifier.height(20.dp))

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Image(
            painter = painterResource(Res.drawable.exitoso),
            contentDescription = "Stock",
            modifier = Modifier.size(16.dp),
            contentScale = ContentScale.Fit,
        )
        Text(
            text = "${product.stockUnits} unidades disponibles",
            color = BoroGreen,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
