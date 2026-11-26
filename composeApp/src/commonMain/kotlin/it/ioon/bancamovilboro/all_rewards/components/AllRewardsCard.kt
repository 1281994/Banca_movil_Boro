package it.ioon.bancamovilboro.all_rewards.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import bancamovilboro.composeapp.generated.resources.canasta_basica_de_alimentos
import bancamovilboro.composeapp.generated.resources.estrella_blanca
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceCardColor

private val BoroNavy = Color(0xFF1F2E54)
private val BoroGold = Color(0xFFD4A843)
private val BoroGray = Color(0xFF94A3B8)

@Composable
fun AllRewardsCard(
        imageUrl: String?,
        imageRes: DrawableResource?,
        categoryName: String,
        title: String,
        points: Int,
        onCanjearClick: () -> Unit,
        modifier: Modifier = Modifier,
) {
    val fallback = imageRes ?: Res.drawable.canasta_basica_de_alimentos
    Card(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // ── Imagen superior y etiqueta de precio
            Box(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                RewardProductImage(
                    imageUrl = imageUrl,
                    fallback = fallback,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                // Etiqueta de puntos con la estrella blanca en la equina superior derecha
                Row(
                        modifier =
                                Modifier.align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .background(
                                                color = BoroGold,
                                                shape = RoundedCornerShape(50)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Image(
                            painter = painterResource(Res.drawable.estrella_blanca),
                            contentDescription = "Puntos",
                            modifier = Modifier.size(12.dp),
                            contentScale = ContentScale.Fit
                    )
                    Text(
                            text = "$points",
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                    )
                }
            }

            // ── Contenido inferior
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                // Clasificación introducida
                Text(
                        text = categoryName,
                        fontSize = 14.sp,
                        color = BoroGray, // O el color exacto que desees para categorías
                        fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                        text = title,
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = boroOnSurfacePrimary(),
                        maxLines = 2,
                        modifier = Modifier.heightIn(min = 40.dp) // Mantener espacio para 2 lineas
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ── Botón especial solicitado
                Box(
                        modifier =
                                Modifier.width(164.17723.dp)
                                        .height(31.98132.dp)
                                        .background(
                                                color = BoroNavy,
                                                shape = RoundedCornerShape(size = 12.dp)
                                        )
                                        .clip(RoundedCornerShape(size = 12.dp))
                                        .clickable { onCanjearClick() }
                                        .padding(top = 7.99051.dp, bottom = 7.99081.dp),
                        contentAlignment = Alignment.Center
                ) {
                    Text(
                            text = "Canjear",
                            modifier = Modifier
                                    .width(52.dp)
                                    .height(20.dp),
                            style = androidx.compose.ui.text.TextStyle(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Medium, // 500
                                    color = Color(0xFFFFFFFF),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                    )
                }
            }
        }
    }
}
