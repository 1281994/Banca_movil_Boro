package it.ioon.bancamovilboro.notifications.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.exitoso
import bancamovilboro.composeapp.generated.resources.linea_verde
import bancamovilboro.composeapp.generated.resources.regalo
import bancamovilboro.composeapp.generated.resources.signo_de_exclamacion
import it.ioon.bancamovilboro.notifications.model.AppNotification
import it.ioon.bancamovilboro.notifications.model.NotificationType
import org.jetbrains.compose.resources.painterResource

// drawable: exitoso.png, regalo.png, linea_verde.png, !.png
private val BoroGold = Color(0xFFD4A843)
private val ActiveNotificationBorder = Color(0xFFD29A21)
private val DarkNotificationCardBg = Color(0xFF191D21)
private val NotificationCardShape = RoundedCornerShape(16.dp)

@Composable
fun NotificationCard(
    notification: AppNotification,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val dark = boroIsDarkTheme()
    val cardShape = NotificationCardShape

    val cardModifier =
        when {
            dark && !notification.isRead ->
                modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .shadow(
                        elevation = 2.dp,
                        shape = cardShape,
                        spotColor = Color(0x1A000000),
                        ambientColor = Color(0x1A000000),
                    )
                    .shadow(
                        elevation = 3.dp,
                        shape = cardShape,
                        spotColor = Color(0x1A000000),
                        ambientColor = Color(0x1A000000),
                    )
                    .border(width = 1.855.dp, color = ActiveNotificationBorder, shape = cardShape)
                    .background(DarkNotificationCardBg, cardShape)
                    .padding(
                        start = 17.85.dp,
                        top = 17.85.dp,
                        end = 17.85.dp,
                        bottom = 1.855.dp,
                    )

            dark ->
                modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .background(DarkNotificationCardBg, cardShape)
                    .padding(16.dp)

            !notification.isRead ->
                modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .border(width = 1.5.dp, color = BoroGold, shape = cardShape)
                    .background(Color.White, cardShape)
                    .padding(16.dp)

            else ->
                modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .background(Color.White, cardShape)
                    .padding(16.dp)
        }

    val titleColor =
        if (dark) Color.White else Color(0xFF1F2E54)
    val descriptionColor =
        if (dark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val timeColor = Color(0xFF94A3B8)

    Row(
        modifier = cardModifier,
        verticalAlignment = Alignment.Top
    ) {
        NotificationIconBox(type = notification.type, isDarkMode = dark)

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notification.description,
                fontSize = 13.sp,
                color = descriptionColor,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = notification.timeAgo,
                fontSize = 12.sp,
                color = timeColor
            )
        }

        if (!notification.isRead) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(10.dp)
                    .background(ActiveNotificationBorder, CircleShape)
            )
        }
    }
}

@Composable
private fun NotificationIconBox(type: NotificationType, isDarkMode: Boolean = false) {
    val bgColor =
        if (isDarkMode) {
            when (type) {
                NotificationType.PAYMENT_SUCCESS -> Color(0x3322C55E)
                NotificationType.POINTS_EARNED -> Color(0x33F59E0B)
                NotificationType.LOAN_APPROVED -> Color(0x3322C55E)
                NotificationType.PAYMENT_REMINDER -> Color(0x33F59E0B)
                NotificationType.REWARD_AVAILABLE -> Color(0x33F59E0B)
            }
        } else {
            when (type) {
                NotificationType.PAYMENT_SUCCESS -> Color(0xFFDCFCE7)
                NotificationType.POINTS_EARNED -> Color(0xFFFEF3C7)
                NotificationType.LOAN_APPROVED -> Color(0xFFDCFCE7)
                NotificationType.PAYMENT_REMINDER -> Color(0xFFFEF9C3)
                NotificationType.REWARD_AVAILABLE -> Color(0xFFFEF3C7)
            }
        }

    val iconTint: ColorFilter? = when (type) {
        NotificationType.PAYMENT_SUCCESS  -> ColorFilter.tint(Color(0xFF22C55E))
        NotificationType.POINTS_EARNED    -> null // regalo usa sus colores originales
        NotificationType.PAYMENT_REMINDER -> ColorFilter.tint(Color(0xFFF59E0B))
        NotificationType.REWARD_AVAILABLE -> null // regalo usa sus colores originales
        else -> {null}
    }

    Box(
        modifier = Modifier
            .size(44.dp)
            .background(bgColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when (type) {
            NotificationType.PAYMENT_SUCCESS -> Image(
                painter = painterResource(Res.drawable.exitoso),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                contentScale = ContentScale.Fit,
                colorFilter = iconTint
            )
            NotificationType.POINTS_EARNED,
            NotificationType.REWARD_AVAILABLE -> Image(
                painter = painterResource(Res.drawable.regalo),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                contentScale = ContentScale.Fit
            )
            NotificationType.LOAN_APPROVED -> Image(
                painter = painterResource(Res.drawable.linea_verde),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                contentScale = ContentScale.Fit,
            )
            NotificationType.PAYMENT_REMINDER -> Image(
                painter = painterResource(Res.drawable.signo_de_exclamacion),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                contentScale = ContentScale.Fit,
                colorFilter = iconTint
            )
        }
    }
}
