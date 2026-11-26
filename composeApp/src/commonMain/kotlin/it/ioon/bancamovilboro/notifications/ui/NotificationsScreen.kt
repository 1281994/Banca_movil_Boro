package it.ioon.bancamovilboro.notifications.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.icon_back
import bancamovilboro.composeapp.generated.resources.notificacion
import it.ioon.bancamovilboro.auth.UserSessionCache
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.notifications.NotificationDeliveryCoordinator
import it.ioon.bancamovilboro.notifications.components.NotificationCard
import it.ioon.bancamovilboro.notifications.data.NotificationsRepository
import it.ioon.bancamovilboro.notifications.model.AppNotification
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfaceSecondary
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import org.jetbrains.compose.resources.painterResource

private val BoroGold = Color(0xFFD4A843)
private val MarkAllReadDarkBg = Color(0x1510B981)
private val MarkAllReadDarkText = Color(0xFF10B981)

@Composable
fun NotificationsScreen(
    onBack: () -> Unit = {},
) {
    val estadosCuenta = UserSessionCache.estadosCuenta
    var notifications by remember { mutableStateOf<List<AppNotification>>(emptyList()) }
    val isDarkMode = boroIsDarkTheme()

    LaunchedEffect(estadosCuenta) {
        notifications =
            NotificationDeliveryCoordinator.syncDeliverAndNotify(
                estadosCuenta = estadosCuenta,
            )
    }

    val unreadCount = notifications.count { !it.isRead }
    val hasNotifications = notifications.isNotEmpty()
    val allMarkedAsRead = hasNotifications && unreadCount == 0

    fun markOneAsRead(notification: AppNotification) {
        if (notification.isRead) return
        NotificationsRepository.markAsRead(notification.dedupKey)
        notifications =
            notifications.map { item ->
                if (item.dedupKey == notification.dedupKey) item.copy(isRead = true) else item
            }
    }

    Box(Modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.icon_back),
                    contentDescription = "Volver",
                    tint = Color.White,
                    modifier =
                        Modifier
                            .size(24.dp)
                            .clickable { onBack() },
                )

                Text(
                    text = "Notificaciones",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(start = 16.dp),
                )

                val badgeText =
                    when {
                        unreadCount <= 0 -> null
                        unreadCount > 99 -> "99+"
                        else -> unreadCount.toString()
                    }

                BadgedBox(
                    badge = {
                        if (badgeText != null) {
                            Badge(
                                modifier = Modifier.offset(x = 8.dp, y = (-7).dp),
                                containerColor = BoroGold,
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
                ) {
                    Image(
                        painter = painterResource(Res.drawable.notificacion),
                        contentDescription = "Notificaciones",
                        modifier =
                            Modifier
                                .padding(1.dp)
                                .size(24.dp),
                    )
                }
            }

            if (unreadCount > 0) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp)
                            .background(Color(0x1AFFFFFF), RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text =
                            buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White)) { append("Tienes ") }
                                withStyle(SpanStyle(color = BoroGold, fontWeight = FontWeight.Bold)) {
                                    append(unreadCount.toString())
                                }
                                withStyle(SpanStyle(color = Color.White)) {
                                    append(" notificaciones sin leer")
                                }
                            },
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape =
                    RoundedCornerShape(
                        topStart = 32.dp,
                        topEnd = 32.dp,
                        bottomStart = 0.dp,
                        bottomEnd = 0.dp,
                    ),
                color = boroSurfaceSheetColor(),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) {
                if (!hasNotifications) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No hay notificaciones disponibles",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = boroOnSurfaceSecondary(),
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding =
                            PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 20.dp,
                                bottom = 32.dp,
                            ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (unreadCount > 0) {
                            item {
                                val markAllShape = RoundedCornerShape(16.dp)
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .then(
                                                if (isDarkMode) {
                                                    Modifier.background(MarkAllReadDarkBg, markAllShape)
                                                } else {
                                                    Modifier
                                                        .border(1.dp, Color(0xFFE2E8F0), markAllShape)
                                                        .background(Color.White, markAllShape)
                                                },
                                            )
                                            .clickable {
                                                NotificationsRepository.markAllAsRead()
                                                notifications =
                                                    notifications.map { it.copy(isRead = true) }
                                            }
                                            .padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Marcar todo como leído",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isDarkMode) MarkAllReadDarkText else Color(0xFF1F2E54),
                                    )
                                }
                            }
                        }

                        if (allMarkedAsRead) {
                            item {
                                val clearShape = RoundedCornerShape(16.dp)
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .then(
                                                if (isDarkMode) {
                                                    Modifier.background(
                                                        Color(0x15EF4444),
                                                        clearShape,
                                                    )
                                                } else {
                                                    Modifier
                                                        .border(1.dp, Color(0xFFFECACA), clearShape)
                                                        .background(Color(0xFFFFF5F5), clearShape)
                                                },
                                            )
                                            .clickable {
                                                notifications =
                                                    NotificationsRepository.clearReadNotifications()
                                            }
                                            .padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Limpiar bandeja",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isDarkMode) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
                                    )
                                }
                            }
                        }

                        items(notifications, key = { it.dedupKey }) { notification ->
                            NotificationCard(
                                notification = notification,
                                onClick = { markOneAsRead(notification) },
                            )
                        }
                    }
                }
            }
        }
    }
}
