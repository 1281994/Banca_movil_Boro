package it.ioon.bancamovilboro.home.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.home
import bancamovilboro.composeapp.generated.resources.insignia
import bancamovilboro.composeapp.generated.resources.menu
import bancamovilboro.composeapp.generated.resources.notificacion
import it.ioon.bancamovilboro.all_rewards.ui.AllRewardsScreen
import it.ioon.bancamovilboro.all_rewards.ui.ProductCardWithState
import it.ioon.bancamovilboro.all_rewards.model.RewardProduct
import it.ioon.bancamovilboro.all_rewards.reward_details.ui.RewardDetailsScreen
import it.ioon.bancamovilboro.details_of_the_loyalty_process.model.LoyaltyTier
import it.ioon.bancamovilboro.details_of_the_loyalty_process.ui.LoyaltyProcessDetailsScreen
import it.ioon.bancamovilboro.home.ui.components.LoyaltyCardsCarousel
import it.ioon.bancamovilboro.home.ui.components.PaymentsSection
import it.ioon.bancamovilboro.notifications.ui.NotificationsScreen
import it.ioon.bancamovilboro.my_loans.apply_for_a_loan.ui.ApplyForLoanScreen
import it.ioon.bancamovilboro.my_loans.ui.MyLoansScreen
import it.ioon.bancamovilboro.payment_history.ui.PaymentHistoryScreen
import org.jetbrains.compose.resources.painterResource
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.auth.UserSessionCache
import it.ioon.bancamovilboro.auth.model.EstadoCuentaItemDto
import it.ioon.bancamovilboro.home.data.buildRecentHomePayments
import it.ioon.bancamovilboro.notifications.NotificationDeliveryCoordinator
import it.ioon.bancamovilboro.theme.BoroDarkSheetBackground
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroOnSurfaceSecondary
import it.ioon.bancamovilboro.theme.boroSurfaceCardColor
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
// ── Paleta de colores Boro
private val BoroNavy = Color(0xFF1A2744)
private val BoroGold = Color(0xFFD4A843)
private val BoroBg = Color(0xFFF0F2F8)
/** Velo del avatar: gris‑azulado semitransparente (ARGB) para que el patrón del fondo se note como en diseño. */
private val BoroAvatarCircleFill = Color(0x66505B6F)

/** Panel principal (Recompensas / pagos): solo esquinas superiores redondeadas (Figma). */
private val HomeMainSheetShape =
    RoundedCornerShape(
        topStart = 32.dp,
        topEnd = 32.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp,
    )

// ---------------------------------------------------------------------------
// Destinos de navegación de HomeScreen
// ---------------------------------------------------------------------------

enum class HomeDestination {
    HOME,
    ALL_REWARDS,
    NOTIFICATIONS,
    MY_LOANS,
    APPLY_FOR_LOAN,
    PAYMENT_HISTORY,
    SUPPORT,
    CONFIGURATION,
    PERFIL,
    EDITAR_PERFIL,
    REWARD_DETAILS,
}

/** Sub-navegación dentro del tab Inicio (mantiene visible la barra inferior). */
private sealed interface InicioSubScreen {
    data object Main : InicioSubScreen

    data class LoyaltyProcessDetails(val tier: LoyaltyTier) : InicioSubScreen
}

// ---------------------------------------------------------------------------
// HomeScreen — Punto de entrada con ViewModel
// ---------------------------------------------------------------------------

@Composable
fun HomeScreen(
    fullName: String,
    loyaltyPoints: Int = 0,
    estadosCuenta: List<EstadoCuentaItemDto> = emptyList(),
    userId: String = "",
    direccion: String? = null,
    barrio: String? = null,
    fechaNacimiento: String? = null,
    celular: String? = null,
    apellidos: String = "",
    cedula: String = "",
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel = remember { HomeViewModel() }
    val uiState by viewModel.uiState.collectAsState()
    val activeTab by viewModel.selectedTab.collectAsState()
    
    var destination by remember { mutableStateOf(HomeDestination.HOME) }
    var selectedRewardProduct by remember { mutableStateOf<RewardProduct?>(null) }
    var inicioSubScreen by remember { mutableStateOf<InicioSubScreen>(InicioSubScreen.Main) }
    val perfilRepository =
        remember(fullName, apellidos, userId, cedula, direccion, barrio, fechaNacimiento, celular) {
            it.ioon.bancamovilboro.perfil.data.PerfilRepository(
                initialFullName = fullName,
                apellidos = apellidos,
                userId = userId,
                cedula = cedula,
                direccion = direccion,
                barrio = barrio,
                fechaNacimientoIso = fechaNacimiento,
                celular = celular
            )
        }

    val effectiveEstados = estadosCuenta.ifEmpty { UserSessionCache.estadosCuenta }
    val loyaltyPaymentsLazyListState = rememberLazyListState()
    var unreadNotificationsCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(effectiveEstados, destination) {
        if (destination == HomeDestination.HOME) {
            val inbox =
                NotificationDeliveryCoordinator.syncDeliverAndNotify(
                    estadosCuenta = effectiveEstados,
                )
            unreadNotificationsCount = inbox.count { !it.isRead }
        }
    }

    AnimatedContent(
        targetState = destination,
        transitionSpec = {
            if (initialState == HomeDestination.APPLY_FOR_LOAN && targetState == HomeDestination.MY_LOANS) {
                slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(300)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(300)
                )
            } else if (initialState == HomeDestination.MY_LOANS && targetState == HomeDestination.APPLY_FOR_LOAN) {
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = tween(300)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = tween(300)
                )
            } else if (initialState == HomeDestination.EDITAR_PERFIL && targetState == HomeDestination.PERFIL) {
                // Regresando de Edición a Perfil: entra desde izquierda
                slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(300)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(300)
                )
            } else if (targetState != HomeDestination.HOME) {
                 // Saliendo del Home: nueva pantalla entra desde derecha
                 slideInHorizontally(
                     initialOffsetX = { it },
                     animationSpec = tween(300)
                 ) togetherWith slideOutHorizontally(
                     targetOffsetX = { -it },
                     animationSpec = tween(300)
                 )
             } else {
                 // Volviendo al Home: entra desde izquierda, sale hacia derecha
                 slideInHorizontally(
                     initialOffsetX = { -it },
                     animationSpec = tween(300)
                 ) togetherWith slideOutHorizontally(
                     targetOffsetX = { it },
                     animationSpec = tween(300)
                 )
             }
         },
        label = "home_navigation"
    ) { dest ->
        when (dest) {
            HomeDestination.ALL_REWARDS -> AllRewardsScreen(
                onBack = { destination = HomeDestination.HOME },
                userPoints = loyaltyPoints,
            )
            HomeDestination.NOTIFICATIONS -> NotificationsScreen(
                onBack = { destination = HomeDestination.HOME }
            )
            HomeDestination.MY_LOANS -> MyLoansScreen(
                onBack = { destination = HomeDestination.HOME },
                estadosCuenta = effectiveEstados,
                onApplyClick = { destination = HomeDestination.APPLY_FOR_LOAN }
            )
            HomeDestination.APPLY_FOR_LOAN -> ApplyForLoanScreen(
                onBack = { destination = HomeDestination.MY_LOANS }
            )
            HomeDestination.PAYMENT_HISTORY -> PaymentHistoryScreen(
                onBack = { destination = HomeDestination.HOME },
                estadosCuenta = effectiveEstados
            )
            HomeDestination.SUPPORT -> it.ioon.bancamovilboro.support.ui.SupportScreen(
                onBack = { destination = HomeDestination.HOME }
            )
            HomeDestination.CONFIGURATION -> it.ioon.bancamovilboro.configuration.ui.ConfigurationScreen(
                onBack = { destination = HomeDestination.HOME }
            )
            HomeDestination.PERFIL -> it.ioon.bancamovilboro.perfil.ui.PerfilScreen(
                repository = perfilRepository,
                onBack = { destination = HomeDestination.HOME }
            )
            HomeDestination.EDITAR_PERFIL -> it.ioon.bancamovilboro.perfil.ui.EditarPerfilScreen(
                repository = perfilRepository,
                onBack = { destination = HomeDestination.PERFIL }
            )
            HomeDestination.REWARD_DETAILS -> selectedRewardProduct?.let { product ->
                RewardDetailsScreen(
                    product = product,
                    userPoints = loyaltyPoints,
                    onBack = {
                        selectedRewardProduct = null
                        destination = HomeDestination.HOME
                    },
                    onCanjear = {
                        // Lógica futura de canje desde el detalle
                    }
                )
            } ?: run {
                destination = HomeDestination.HOME
            }
            HomeDestination.HOME -> {
            Scaffold(
                    modifier = modifier.fillMaxSize(),
                    containerColor =
                        if (boroIsDarkTheme()) BoroDarkSheetBackground else BoroBg,
                    bottomBar = {
                        BoroBottomBar(
                            activeTab = activeTab,
                            onTabSelected = { tab ->
                                if (
                                    tab == HomeTab.INICIO &&
                                    activeTab == HomeTab.INICIO &&
                                    inicioSubScreen !is InicioSubScreen.Main
                                ) {
                                    inicioSubScreen = InicioSubScreen.Main
                                } else {
                                    viewModel.onTabSelected(tab)
                                    if (tab != HomeTab.INICIO) {
                                        inicioSubScreen = InicioSubScreen.Main
                                    }
                                }
                            },
                        )
                    }
            ) { innerPadding ->
        val bottomBarInset = innerPadding.calculateBottomPadding()
        AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith
                            fadeOut(animationSpec = tween(150))
                },
                label = "home_content",
                modifier = Modifier.fillMaxSize(),
        ) { state ->
            when (state) {
                is HomeUiState.Loading -> HomeLoadingState()
                is HomeUiState.Error ->
                        HomeErrorState(message = state.message, onRetry = viewModel::onRetry)
                is HomeUiState.Success -> {
                    Crossfade(targetState = activeTab, label = "tab_content_crossfade") { tab ->
                        Box(modifier = Modifier.fillMaxSize().padding(bottom = bottomBarInset)) {
                        when (tab) {
                            HomeTab.INICIO -> {
                                when (val sub = inicioSubScreen) {
                                    InicioSubScreen.Main ->
                                        HomeContent(
                                            fullName = fullName,
                                            loyaltyPoints = loyaltyPoints,
                                            rewardProducts = state.data.rewardProducts,
                                            estadosCuenta = effectiveEstados,
                                            unreadNotificationsCount = unreadNotificationsCount,
                                            onLogout = onLogout,
                                            onVerTodas = { destination = HomeDestination.ALL_REWARDS },
                                            onRewardClick = { product ->
                                                selectedRewardProduct = product
                                                destination = HomeDestination.REWARD_DETAILS
                                            },
                                            onNotificationsClick = {
                                                destination = HomeDestination.NOTIFICATIONS
                                            },
                                            onPaymentHistoryClick = {
                                                destination = HomeDestination.PAYMENT_HISTORY
                                            },
                                            onProfileClick = { destination = HomeDestination.PERFIL },
                                            onLoyaltyTierClick = { tier ->
                                                inicioSubScreen =
                                                    InicioSubScreen.LoyaltyProcessDetails(tier)
                                            },
                                        )

                                    is InicioSubScreen.LoyaltyProcessDetails ->
                                        LoyaltyProcessDetailsScreen(
                                            tier = sub.tier,
                                            fullName = fullName,
                                            loyaltyPoints = loyaltyPoints,
                                            estadosCuenta = effectiveEstados,
                                            onBack = { inicioSubScreen = InicioSubScreen.Main },
                                            onViewRewards = {
                                                destination = HomeDestination.ALL_REWARDS
                                            },
                                            onViewAllBenefits = {
                                                destination = HomeDestination.ALL_REWARDS
                                            },
                                            onNotificationsClick = {
                                                destination = HomeDestination.NOTIFICATIONS
                                            },
                                            onProfileClick = { destination = HomeDestination.PERFIL },
                                        )
                                }
                            }
                            HomeTab.MENU -> {
                                it.ioon.bancamovilboro.home.ui.components.MenuContent(
                                        fullName = fullName,
                                        codCliente = userId.ifBlank { "—" },
                                        onLogout = onLogout,
                                        onMyLoansClick = { destination = HomeDestination.MY_LOANS },
                                        onPaymentHistoryClick = { destination = HomeDestination.PAYMENT_HISTORY },
                                        onSupportClick = { destination = HomeDestination.SUPPORT },
                                        onConfigurationClick = { destination = HomeDestination.CONFIGURATION },
                                        onProfileClick = { destination = HomeDestination.PERFIL }
                                )
                            }
                            HomeTab.PUNTOS -> {
                                it.ioon.bancamovilboro.loyalty_points.ui.LoyaltyPointsScreen(
                                    loyaltyPoints = loyaltyPoints,
                                    estadosCuenta = effectiveEstados,
                                    paymentsLazyListState = loyaltyPaymentsLazyListState
                                )
                            }
                        }
                        }
                    }
                }
            }
        }   // cierra AnimatedContent interno (state)
    }       // cierra Scaffold innerPadding lambda
            }   // cierra HomeDestination.HOME -> bloque
        }   // cierra when(dest)
    }       // cierra AnimatedContent externo (dest)
}           // cierra HomeScreen

// ---------------------------------------------------------------------------
// Contenido principal (estado Success)
// ---------------------------------------------------------------------------

@Composable
private fun HomeContent(
        fullName: String,
        loyaltyPoints: Int,
        rewardProducts: List<RewardProduct>,
        estadosCuenta: List<EstadoCuentaItemDto>,
        unreadNotificationsCount: Int,
        onLogout: () -> Unit,
        onVerTodas: () -> Unit,
        onRewardClick: (RewardProduct) -> Unit,
        onNotificationsClick: () -> Unit,
        onPaymentHistoryClick: () -> Unit,
        onProfileClick: () -> Unit,
        onLoyaltyTierClick: (LoyaltyTier) -> Unit = {},
) {
    val homeRewardPreview = remember(rewardProducts) { rewardProducts.take(8) }
    val recentPayments = remember(estadosCuenta) { buildRecentHomePayments(estadosCuenta, limit = 5) }
    val loyaltyTier = remember(estadosCuenta) { resolveLoyaltyTier(estadosCuenta) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth()) {
            SplashGifBackground(modifier = Modifier.matchParentSize())
            Column(modifier = Modifier.fillMaxWidth()) {
                BoroTopBar(
                    fullName = fullName,
                    unreadNotificationsCount = unreadNotificationsCount,
                    onNotificationsClick = onNotificationsClick,
                    onProfileClick = onProfileClick
                )

                LoyaltyCardsCarousel(
                    points = loyaltyPoints,
                    tier = loyaltyTier,
                    onTierClick = onLoyaltyTierClick,
                )

                // Panel sobre fondo navy para que se vean las esquinas superiores redondeadas
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = HomeMainSheetShape,
                        colors =
                            CardDefaults.cardColors(
                                containerColor = boroSurfaceSheetColor()
                            ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Column(
                            modifier =
                                    Modifier.fillMaxWidth()
                                            .padding(top = 24.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                // ════════════════════════════════════════════════════
                // RECOMPENSAS (catálogo TapTap vía API)
                // ════════════════════════════════════════════════════
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                            modifier =
                                    Modifier.fillMaxWidth()
                                            .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                                text = "Recompensas disponibles",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = boroOnSurfacePrimary(),
                        )
                        TextButton(onClick = onVerTodas) {
                            Text(
                                    text = "Ver todos",
                                    fontSize = 13.sp,
                                    color = BoroGold,
                                    fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (homeRewardPreview.isEmpty()) {
                        Text(
                            text = "No hay productos disponibles en este momento.",
                            modifier = Modifier.padding(horizontal = 24.dp),
                            fontSize = 14.sp,
                            color = Color(0xFF64748B),
                        )
                    } else {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            items(homeRewardPreview, key = { it.id }) { product ->
                                ProductCardWithState(
                                    product = product,
                                    userPoints = loyaltyPoints,
                                    onProductClick = onRewardClick,
                                    modifier = Modifier.width(180.dp),
                                )
                            }
                        }
                    }
                }

                // ════════════════════════════════════════════════════
                // ÚLTIMOS PAGOS
                // ════════════════════════════════════════════════════
                Card(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .padding(
                                                horizontal = 24.dp
                                        ), // Padding horizontal 24dp aplicado a los últimos pagos
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    PaymentsSection(
                        payments = recentPayments,
                        onVerHistorial = onPaymentHistoryClick
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                    }
                }
            }
        }
    }
}

private fun resolveLoyaltyTier(estadosCuenta: List<EstadoCuentaItemDto>): LoyaltyTier {
    val loanCount =
        estadosCuenta
            .mapNotNull { it.iddesembolso?.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .size

    return when {
        loanCount >= 4 -> LoyaltyTier.BLACK
        loanCount >= 2 -> LoyaltyTier.GOLD
        else -> LoyaltyTier.CLASSIC
    }
}

// ---------------------------------------------------------------------------
// Estados de carga y error
// ---------------------------------------------------------------------------

@Composable
private fun HomeLoadingState() {
    Box(
        modifier =
            Modifier.fillMaxSize()
                .background(if (boroIsDarkTheme()) BoroDarkSheetBackground else BoroBg),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                    color = BoroGold,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                    text = "Cargando tu información...",
                    color = boroOnSurfacePrimary().copy(alpha = 0.6f),
                    fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun HomeErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier =
            Modifier.fillMaxSize()
                .background(if (boroIsDarkTheme()) BoroDarkSheetBackground else BoroBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
        ) {
            Text(text = "😕", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                    text = "Algo salió mal",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = boroOnSurfacePrimary()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                    text = message,
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                    onClick = onRetry,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                if (boroIsDarkTheme()) BoroGold else BoroNavy
                        )
            ) { Text("Reintentar", color = if (boroIsDarkTheme()) Color(0xFF1A2744) else Color.White) }
        }
    }
}

// ---------------------------------------------------------------------------
// TopBar y BottomBar
// ---------------------------------------------------------------------------

@Composable
fun BoroTopBar(
    fullName: String,
    unreadNotificationsCount: Int = 0,
    onNotificationsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val initials =
            fullName.split(" ")
                    .mapNotNull { it.firstOrNull()?.toString() }
                    .take(2)
                    .joinToString("")
                    .uppercase()

    Box(
            modifier =
                    Modifier.fillMaxWidth()
                            .padding(top = 48.dp, bottom = 12.dp, start = 20.dp, end = 20.dp)
    ) {
        Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                    modifier = Modifier.weight(1f).padding(end = 4.dp)
            ) {
                Text(
                        text = "¡Hola, $fullName!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                )
                Text(
                        text = "¿Qué haremos hoy?",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Campana notificaciones con badge (contador)
                val badgeText =
                    when {
                        unreadNotificationsCount <= 0 -> null
                        unreadNotificationsCount > 99 -> "99+"
                        else -> unreadNotificationsCount.toString()
                    }

                BadgedBox(
                        badge = {
                            if (badgeText != null) {
                                Badge(
                                    modifier = Modifier.offset(x = 8.dp, y = (-7).dp),
                                    containerColor = Color(0xFFD29A21),
                                    contentColor = Color.White,
                                ) {
                                    Text(
                                        text = badgeText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .clickable { onNotificationsClick() }
                ) {
                    Image(
                            painter = painterResource(Res.drawable.notificacion),
                            contentDescription = "Notificaciones",
                            modifier =
                                    Modifier.padding(1.dp).width(23.99078.dp).height(23.99078.dp),
                            contentScale = ContentScale.Fit
                    )
                }

                // Avatar circular: iniciales en una sola línea; el saludo largo ya no comprime este bloque
                // Fondo con shape explícita: mejor mezcla del alpha con Container detrás
                Box(
                        modifier =
                                Modifier.size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                                color = BoroAvatarCircleFill,
                                                shape = CircleShape
                                        )
                                        .clickable { onProfileClick() },
                        contentAlignment = Alignment.Center
                ) {
                    Text(
                            text = initials.ifBlank { "?" },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Bottom Navigation Bar que contiene los iconos de navegación home, menu y puntos
// ---------------------------------------------------------------------------

internal val BoroBottomBarHeight = 85.dp
internal val BoroBottomBarTabHighlightHeight = 60.dp

@Composable
private fun BoroBottomBarIcon(
    painter: Painter,
    contentDescription: String,
    selected: Boolean,
    dark: Boolean,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter =
            if (dark) {
                ColorFilter.tint(
                    if (selected) Color.White else Color.White.copy(alpha = 0.45f),
                )
            } else {
                null
            },
        alpha = if (dark) 1f else if (selected) 1f else 0.45f,
    )
}

@Composable
private fun BoroBottomBarTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    width: Dp,
    selectedBackground: Color,
    selectedLabelColor: Color,
    inactiveLabelColor: Color,
    dark: Boolean,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .width(width)
                .height(BoroBottomBarTabHighlightHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(if (selected) selectedBackground else Color.Transparent)
                .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        icon()
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) selectedLabelColor else inactiveLabelColor,
        )
    }
}

@Composable
fun BoroBottomBar(activeTab: HomeTab, onTabSelected: (HomeTab) -> Unit) {
    val dark = boroIsDarkTheme()
    val selectedTabBg =
        if (dark) Color.White.copy(alpha = 0.12f) else Color(0xFF1F2E54).copy(alpha = 0.1f)
    val selectedHomeMenuLabel = if (dark) Color.White else BoroNavy
    val inactiveLabelColor =
        if (dark) Color.White.copy(alpha = 0.45f) else Color(0xFF9CA3AF)
    val puntosSelectedBg =
        if (dark) Color.White.copy(alpha = 0.12f) else Color(0xFFD29A21).copy(alpha = 0.1f)
    val puntosSelectedLabel = if (dark) Color.White else Color(0xFFD29A21)
    Surface(
        modifier = Modifier.fillMaxWidth().height(BoroBottomBarHeight),
        color = boroSurfaceSheetColor(),
        shadowElevation = 8.dp,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BoroBottomBarTab(
                label = "Inicio",
                selected = activeTab == HomeTab.INICIO,
                onClick = { onTabSelected(HomeTab.INICIO) },
                width = 81.dp,
                selectedBackground = selectedTabBg,
                selectedLabelColor = selectedHomeMenuLabel,
                inactiveLabelColor = inactiveLabelColor,
                dark = dark,
            ) {
                BoroBottomBarIcon(
                    painter = painterResource(Res.drawable.home),
                    contentDescription = "Inicio",
                    selected = activeTab == HomeTab.INICIO,
                    dark = dark,
                    modifier = Modifier.size(26.dp),
                )
            }

            BoroBottomBarTab(
                label = "Puntos",
                selected = activeTab == HomeTab.PUNTOS,
                onClick = { onTabSelected(HomeTab.PUNTOS) },
                width = 88.dp,
                selectedBackground = puntosSelectedBg,
                selectedLabelColor = puntosSelectedLabel,
                inactiveLabelColor = inactiveLabelColor,
                dark = dark,
            ) {
                BoroBottomBarIcon(
                    painter = painterResource(Res.drawable.insignia),
                    contentDescription = "Puntos",
                    selected = activeTab == HomeTab.PUNTOS,
                    dark = dark,
                    modifier = Modifier.size(24.dp),
                )
            }

            BoroBottomBarTab(
                label = "Menú",
                selected = activeTab == HomeTab.MENU,
                onClick = { onTabSelected(HomeTab.MENU) },
                width = 81.dp,
                selectedBackground = selectedTabBg,
                selectedLabelColor = selectedHomeMenuLabel,
                inactiveLabelColor = inactiveLabelColor,
                dark = dark,
            ) {
                BoroBottomBarIcon(
                    painter = painterResource(Res.drawable.menu),
                    contentDescription = "Menú",
                    selected = activeTab == HomeTab.MENU,
                    dark = dark,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
