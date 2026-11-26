package it.ioon.bancamovilboro.all_rewards.reward_details.ui

import androidx.compose.foundation.background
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.icon_back
import it.ioon.bancamovilboro.all_rewards.model.RewardProduct
import it.ioon.bancamovilboro.auth.UserSessionCache
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.all_rewards.reward_details.components.ConfirmRedeemDialog
import it.ioon.bancamovilboro.all_rewards.reward_details.components.RewardHeroImageCard
import it.ioon.bancamovilboro.all_rewards.reward_details.components.RewardMainInfoCard
import it.ioon.bancamovilboro.all_rewards.reward_details.components.TermsAndConditionsCard
import it.ioon.bancamovilboro.all_rewards.reward_details.components.UserPointsStatusCard
import it.ioon.bancamovilboro.reusable_components.buttons.BoroPrimaryButton
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardDetailsScreen(
    product: RewardProduct,
    userPoints: Int = UserSessionCache.loyaltyPoints,
    onBack: () -> Unit,
    onCanjear: () -> Unit,
) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Detalle de Recompensa",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(Res.drawable.icon_back),
                                contentDescription = "Volver",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    },
                    actions = {
                        Spacer(modifier = Modifier.width(48.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                    ),
                )
            },
            bottomBar = {
                Surface(
                    color = boroSurfaceSheetColor(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        BoroPrimaryButton(
                            text = "Canjear Recompensa",
                            onClick = { showConfirmDialog = true },
                            enabled = product.isAvailable && userPoints >= product.points,
                            darkContainerColor = Color(0xFF1F2E54),
                        )
                    }
                }
            },
            containerColor = Color.Transparent,
        ) { paddingValues ->
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(
                            color = boroSurfaceSheetColor(),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        ),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    RewardHeroImageCard(product = product)
                    RewardMainInfoCard(product = product)
                    UserPointsStatusCard(
                        userAvailablePoints = userPoints,
                        requiredPoints = product.points,
                    )
                    TermsAndConditionsCard(terms = product.termsAndConditions)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showConfirmDialog) {
        ConfirmRedeemDialog(
            pointsToDeduct = product.points,
            onConfirm = {
                showConfirmDialog = false
                onCanjear()
            },
            onCancel = { showConfirmDialog = false },
            onDismissRequest = { showConfirmDialog = false },
        )
    }
}
