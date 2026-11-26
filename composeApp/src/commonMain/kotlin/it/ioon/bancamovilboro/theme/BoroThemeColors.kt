package it.ioon.bancamovilboro.theme

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/** Contenedores tipo tarjeta en modo oscuro (diseño Boro). */
val BoroDarkCardContainer = Color(0xFF191D21)

/** Fondo de panel/hoja bajo las tarjetas en modo oscuro. */
val BoroDarkSheetBackground = Color(0xFF121519)

val BoroDarkInputFill = Color(0xFF2A3038)
val BoroDarkInputBorder = Color(0xFF3D4550)
/** Borde de inputs de login/auth en modo oscuro (#F8FAFC). */
val BoroDarkAuthInputBorder = Color(0xFFF8FAFC)

val BoroNavyBrand = Color(0xFF1A2744)
val BoroGoldBrand = Color(0xFFD4A843)

/**
 * `true` cuando el usuario activó modo oscuro en Configuración (persistido).
 * Proporcionado en la raíz de [it.ioon.bancamovilboro.App].
 */
val LocalAppDarkMode = compositionLocalOf { false }

@Composable
fun boroIsDarkTheme(): Boolean = LocalAppDarkMode.current

@Composable
fun boroSurfaceSheetColor(): Color =
    if (boroIsDarkTheme()) BoroDarkSheetBackground else Color(0xFFF8FAFC)

@Composable
fun boroSurfaceCardColor(): Color =
    if (boroIsDarkTheme()) BoroDarkCardContainer else Color.White

@Composable
fun boroOnSurfacePrimary(): Color =
    if (boroIsDarkTheme()) Color.White else Color(0xFF1F2E54)

@Composable
fun boroOnSurfaceSecondary(): Color = Color(0xFF94A3B8)

@Composable
fun boroAuthPlaceholderColor(): Color =
    if (boroIsDarkTheme()) Color.White.copy(alpha = 0.45f) else Color(0x801F2E54)

private val BoroAuthValidationErrorBorder = Color(0xFFE53935)

@Composable
fun boroAuthTextFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = if (boroIsDarkTheme()) BoroDarkInputBorder else BoroNavyBrand,
        unfocusedBorderColor = if (boroIsDarkTheme()) BoroDarkInputBorder else Color(0xFFE0E0E0),
        errorBorderColor = BoroAuthValidationErrorBorder,
        focusedContainerColor = if (boroIsDarkTheme()) BoroDarkInputFill else Color(0xFFF5F7FA),
        unfocusedContainerColor = if (boroIsDarkTheme()) BoroDarkInputFill else Color(0xFFF5F7FA),
        focusedTextColor = if (boroIsDarkTheme()) Color.White else Color(0xFF1F2E54),
        unfocusedTextColor = if (boroIsDarkTheme()) Color.White else Color(0xFF1F2E54),
        focusedPlaceholderColor = boroAuthPlaceholderColor(),
        unfocusedPlaceholderColor = boroAuthPlaceholderColor(),
        cursorColor = if (boroIsDarkTheme()) Color.White else BoroNavyBrand,
    )

/** Login/contraseña: sin borde Material (el borde lo define [boroAuthFieldBorderColor]). */
@Composable
fun boroAuthLoginTextFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent,
        disabledBorderColor = Color.Transparent,
        errorBorderColor = Color.Transparent,
        focusedContainerColor = if (boroIsDarkTheme()) BoroDarkInputFill else Color(0xFFF5F7FA),
        unfocusedContainerColor = if (boroIsDarkTheme()) BoroDarkInputFill else Color(0xFFF5F7FA),
        focusedTextColor = if (boroIsDarkTheme()) Color.White else Color(0xFF1F2E54),
        unfocusedTextColor = if (boroIsDarkTheme()) Color.White else Color(0xFF1F2E54),
        focusedPlaceholderColor = boroAuthPlaceholderColor(),
        unfocusedPlaceholderColor = boroAuthPlaceholderColor(),
        cursorColor = if (boroIsDarkTheme()) Color.White else BoroNavyBrand,
    )

/**
 * Borde del input de auth (evita que Material use `primary` dorado del tema en modo oscuro).
 *
 * @param highlightEmptyValidation `true` si intentó continuar/login con el campo vacío (oscuro: #F8FAFC).
 */
@Composable
fun boroAuthFieldBorderColor(
    isFocused: Boolean,
    isError: Boolean,
    highlightEmptyValidation: Boolean,
): Color {
    if (isError) {
        return if (boroIsDarkTheme() && highlightEmptyValidation) {
            BoroDarkAuthInputBorder
        } else {
            BoroAuthValidationErrorBorder
        }
    }
    return when {
        boroIsDarkTheme() -> BoroDarkInputBorder
        isFocused -> BoroNavyBrand
        else -> Color(0xFFE0E0E0)
    }
}
