package it.ioon.bancamovilboro.all_rewards.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.buscar
import bancamovilboro.composeapp.generated.resources.icon_back
import bancamovilboro.composeapp.generated.resources.lock
import it.ioon.bancamovilboro.all_rewards.components.AllRewardsCard
import it.ioon.bancamovilboro.all_rewards.model.RewardProduct
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import org.jetbrains.compose.resources.painterResource

private val BoroNavy = Color(0xFF1F2E54) // Fondo superior

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllRewardsScreen(
    onBack: () -> Unit,
    userPoints: Int,
) {
    val viewModel = remember { AllRewardsViewModel() }
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategorySlug by viewModel.selectedCategorySlug.collectAsState()

    var selectedProduct by remember { mutableStateOf<RewardProduct?>(null) }

    AnimatedContent(
        targetState = selectedProduct,
        transitionSpec = {
            if (targetState != null) {
                // Entrando a RewardDetailsScreen: entra desde la derecha, sale hacia la izquierda
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = tween(300)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = tween(300)
                )
            } else {
                // Volviendo a AllRewardsScreen: entra desde la izquierda, sale hacia la derecha
                slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(300)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(300)
                )
            }
        },
        label = "RewardDetailsTransition"
    ) { product ->
        if (product != null) {
            it.ioon.bancamovilboro.all_rewards.reward_details.ui.RewardDetailsScreen(
                product = product,
                userPoints = userPoints,
                onBack = { selectedProduct = null },
                onCanjear = { /* Lógica de canje futuro */ }
            )
        } else {
            Box(Modifier.fillMaxSize()) {
                SplashGifBackground(modifier = Modifier.fillMaxSize())
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                // --- 1. TopBar con botón atrás y Título ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.icon_back),
                contentDescription = "Volver",
                tint = Color.White,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Text(
                text = "Todas las Recompensas",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        // --- 2. Barra de Búsqueda ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = viewModel::onSearchQueryChanged,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .height(52.dp),
            placeholder = { 
                Text("Buscar recompensas...", color = Color(0xFF94A3B8), fontSize = 15.sp) 
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(Res.drawable.buscar),
                    contentDescription = "Buscar",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(20.dp)
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0x1AFFFFFF), // Blanco translúcido para fondear en azul
                unfocusedContainerColor = Color(0x1AFFFFFF),
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = Color.White,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- 3. Contenedor Blanco y Listados ---
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = boroSurfaceSheetColor()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // --- 4. Chips de Categorías ---
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 16.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listOf("todas"), key = { it }) {
                        CategoryChip(
                            title = "Todas",
                            isSelected = selectedCategorySlug == null,
                            onClick = { viewModel.onCategorySelected(null) },
                        )
                    }
                    items(categories, key = { it.slug }) { category ->
                        CategoryChip(
                            title = category.name,
                            isSelected = category.slug == selectedCategorySlug,
                            onClick = { viewModel.onCategorySelected(category.slug) },
                        )
                    }
                }

                // --- 5. Resultados de Grid ---
                when (val state = uiState) {
                    is AllRewardsUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    is AllRewardsUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = state.message, color = Color.Red)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(onClick = { viewModel.onRetry() }) {
                                    Text("Reintentar")
                                }
                            }
                        }
                    }
                    is AllRewardsUiState.Success -> {
                        if (state.products.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(text = "No se encontraron recompensas", color = Color.Gray)
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(state.products) { product ->
                                    ProductCardWithState(
                                        product = product,
                                        userPoints = userPoints,
                                        onProductClick = { selectedProduct = it }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
                }
            }
        }
    }
}

@Composable
fun CategoryChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                color = if (isSelected) BoroNavy else Color.White,
                shape = RoundedCornerShape(20.dp)
            )
            .border(
                width = if (isSelected) 0.dp else 1.dp,
                color = if (isSelected) Color.Transparent else Color(0xFFE2E8F0),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (isSelected) Color.White else Color(0xFF64748B),
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}


@Composable
fun ProductCardWithState(
    product: RewardProduct,
    userPoints: Int,
    onProductClick: (RewardProduct) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLockedByPoints = product.points > userPoints
    val isLocked = isLockedByPoints || !product.isAvailable

    Box {
        AllRewardsCard(
            imageUrl = product.imageUrl,
            imageRes = product.imageRes,
            categoryName = product.categoryName,
            title = product.title,
            points = product.points,
            onCanjearClick = if (isLocked) ({}) else ({ onProductClick(product) }),
            modifier = modifier.fillMaxWidth(),
        )

        if (isLocked) {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xCC0B1220)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Image(
                        painter = painterResource(Res.drawable.lock),
                        contentDescription = "Producto bloqueado",
                        modifier = Modifier.size(70.dp),
                    )
                    Text(
                        text = "Obtén más puntos para desbloquear\neste producto y poder canjearlo",
                        color = Color(0xFFFFAE00),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}
