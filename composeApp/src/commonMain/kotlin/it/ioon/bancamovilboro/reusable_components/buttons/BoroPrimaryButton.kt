package it.ioon.bancamovilboro.reusable_components.buttons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.inter_bold
import bancamovilboro.composeapp.generated.resources.inter_medium
import bancamovilboro.composeapp.generated.resources.inter_regular
import bancamovilboro.composeapp.generated.resources.inter_semiBold
import org.jetbrains.compose.resources.Font
import it.ioon.bancamovilboro.theme.boroIsDarkTheme

// ─────────────────────────────────────────────────────────────────────────────
// BoroPrimaryButton
//
// Botón primario de la app Boro, fiel al diseño de Figma:
//   • Doble sombra: elevation 4dp y 6dp  (spotColor/ambientColor = 0x1A000000)
//   • Fondo: Color(0xFF1F2E54) con esquinas redondeadas de 16dp
//   • Altura: 52dp   (Figma: 51.98173dp)
//   • Ancho:  fillMaxWidth por defecto  (Figma: 392dp en pantalla de 440dp)
//   • Padding vertical interno: top ≈ 13dp, bottom ≈ 15dp
//   • Texto: blanco, 16sp, FontWeight.Medium
//
// Uso:
//   BoroPrimaryButton(text = "Continuar", onClick = { ... })
//   BoroPrimaryButton(text = "Iniciar Sesión", onClick = { ... }, enabled = !isLoading)
// ─────────────────────────────────────────────────────────────────────────────

private val BoroButtonColor = Color(0xFF1F2E54)
private val BoroButtonShape = RoundedCornerShape(size = 16.dp)
private val BoroShadowColor = Color(0x1A000000)   // rgba(0,0,0, 0.10)

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, weight = FontWeight.Normal),
    Font(Res.font.inter_medium, weight = FontWeight.Medium),
    Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
fun BoroPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** En modo oscuro, usa este color de fondo en lugar del dorado por defecto. */
    darkContainerColor: Color? = null,
) {
    val isDark = boroIsDarkTheme()
    val containerColor =
        when {
            isDark && darkContainerColor != null -> darkContainerColor
            isDark -> Color(0xFFD4A843)
            else -> BoroButtonColor
        }
    val contentColor =
        when {
            isDark && darkContainerColor != null -> Color.White
            isDark -> Color(0xFF1A2744)
            else -> Color.White
        }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = BoroButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.5f),
        ),
        // Padding interno según Figma: top ≈ 12.8dp, bottom ≈ 15.1dp
        contentPadding = PaddingValues(top = 13.dp, bottom = 15.dp, start = 0.dp, end = 0.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation  = 0.dp,   // sombra manejada con .shadow manual
            pressedElevation  = 0.dp,
            disabledElevation = 0.dp,
        ),
        modifier = modifier
            // Figma: dos capas de sombra
            .shadow(elevation = 4.dp, shape = BoroButtonShape,
                spotColor = BoroShadowColor, ambientColor = BoroShadowColor)
            .shadow(elevation = 6.dp, shape = BoroButtonShape,
                spotColor = BoroShadowColor, ambientColor = BoroShadowColor)
            .fillMaxWidth()
            .height(52.dp)    // Figma: 51.98173dp ≈ 52dp
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            Text(
                text          = text,
                fontFamily    = interFontFamily(),
                fontSize      = 16.sp,
                fontWeight    = FontWeight.Medium,
                letterSpacing = 0.sp,
            )
        }
    }
}
