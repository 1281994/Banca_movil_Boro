package it.ioon.bancamovilboro.perfil.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bancamovilboro.composeapp.generated.resources.*
import bancamovilboro.composeapp.generated.resources.Res
import bancamovilboro.composeapp.generated.resources.calendario
import bancamovilboro.composeapp.generated.resources.camara
import bancamovilboro.composeapp.generated.resources.guardar
import bancamovilboro.composeapp.generated.resources.icon_back
import bancamovilboro.composeapp.generated.resources.perfil
import bancamovilboro.composeapp.generated.resources.telefono
import bancamovilboro.composeapp.generated.resources.ubicacion
import it.ioon.bancamovilboro.auth.ui.SplashGifBackground
import it.ioon.bancamovilboro.perfil.data.PerfilRepository
import it.ioon.bancamovilboro.theme.BoroDarkInputBorder
import it.ioon.bancamovilboro.theme.boroAuthTextFieldColors
import it.ioon.bancamovilboro.theme.boroIsDarkTheme
import it.ioon.bancamovilboro.theme.boroOnSurfacePrimary
import it.ioon.bancamovilboro.theme.boroSurfaceSheetColor
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private val BoroNavy = Color(0xFF1A2744)
private val BoroGold = Color(0xFFD4A843)
private val BoroSlate = Color(0xFF94A3B8)
private const val MILLIS_PER_DAY = 86_400_000L

@Composable
private fun interFontFamily(): FontFamily = FontFamily(
    org.jetbrains.compose.resources.Font(Res.font.inter_regular, weight = FontWeight.Normal),
    org.jetbrains.compose.resources.Font(Res.font.inter_medium, weight = FontWeight.Medium),
    org.jetbrains.compose.resources.Font(Res.font.inter_semiBold, weight = FontWeight.SemiBold),
    org.jetbrains.compose.resources.Font(Res.font.inter_bold, weight = FontWeight.Bold)
)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun EditarPerfilScreen(
    repository: PerfilRepository,
    onBack: () -> Unit
) {
    val currentPerfil = repository.perfil.collectAsState().value
    
    var fullName by remember { mutableStateOf(currentPerfil.fullName) }
    var apellidos by remember { mutableStateOf(currentPerfil.apellidos) }
    var phone by remember { mutableStateOf(currentPerfil.phone) }
    var birthDate by remember { mutableStateOf(currentPerfil.birthDate) }
    var occupation by remember { mutableStateOf(currentPerfil.occupation) }
    var address by remember { mutableStateOf(currentPerfil.address) }
    var barrio by remember { mutableStateOf(currentPerfil.barrio) }
    var showBirthDatePicker by remember { mutableStateOf(false) }

    val initials = fullName.split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .map { it.first().uppercase() }
        .joinToString("")

    Box(Modifier.fillMaxSize()) {
        SplashGifBackground(modifier = Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
        // Top Row (Custom AppBar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.icon_back),
                contentDescription = "Regresar",
                tint = Color.White,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Editar Perfil",
                style = TextStyle(
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(500),
                    color = Color(0xFFFFFFFF),
                ),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(40.dp))
        }

        // Header Section (Photo + Camera - Removed Glassmorphism Card)
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (currentPerfil.photoUrl != null) {
                        Image(
                            painter = painterResource(Res.drawable.camara),
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = initials,
                            style = TextStyle(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = BoroNavy,
                                fontFamily = interFontFamily()
                            )
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(BoroGold, CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { /* Camera Action */ },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.camara),
                        contentDescription = "Cambiar foto",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Toca para cambiar foto",
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(400),
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
            )
        }

        // Form (White Surface Sheet)
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = boroSurfaceSheetColor()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Información Personal",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontFamily = interFontFamily(),
                        fontWeight = FontWeight(600),
                        color = boroOnSurfacePrimary(),
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                FigmaEditField(
                    label = "Nombre Completo",
                    value = fullName,
                    iconRes = Res.drawable.perfil,
                    onValueChange = { fullName = it }
                )
                FigmaEditField(
                    label = "Apellidos",
                    value = apellidos,
                    iconRes = Res.drawable.perfil,
                    onValueChange = { apellidos = it }
                )
                FigmaEditField(
                    label = "Teléfono",
                    value = phone,
                    iconRes = Res.drawable.telefono,
                    onValueChange = { phone = it }
                )
                FigmaEditField(
                    label = "Fecha de Nacimiento",
                    value = birthDate,
                    iconRes = Res.drawable.calendario,
                    onValueChange = { birthDate = it },
                    readOnly = true,
                    onClickField = { showBirthDatePicker = true }
                )
                FigmaEditField(
                    label = "Ciudad",
                    value = occupation,
                    iconRes = Res.drawable.ubicacion,
                    onValueChange = { occupation = it }
                )
                FigmaEditField(
                    label = "Dirección Completa",
                    value = address,
                    iconRes = null,
                    hideIconContainer = true,
                    onValueChange = { address = it }
                )
                FigmaEditField(
                    label = "Barrio",
                    value = barrio,
                    iconRes = Res.drawable.ubicacion,
                    onValueChange = { barrio = it }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "Cancelar",
                            color = boroOnSurfacePrimary(),
                            fontSize = 16.sp,
                            fontFamily = interFontFamily(),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = {
                            repository.updatePerfil(
                                currentPerfil.copy(
                                    fullName = fullName,
                                    apellidos = apellidos,
                                    cedula = currentPerfil.cedula,
                                    phone = phone,
                                    birthDate = birthDate,
                                    occupation = occupation,
                                    address = address,
                                    barrio = barrio
                                )
                            )
                            onBack()
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BoroNavy),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(Res.drawable.guardar),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Guardar Cambios",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontFamily = interFontFamily(),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        if (showBirthDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = birthDate.toUtcMillisOrNull()
            )

            DatePickerDialog(
                onDismissRequest = { showBirthDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { selectedMillis ->
                                birthDate = formatDateFromUtcMillis(selectedMillis)
                            }
                            showBirthDatePicker = false
                        }
                    ) {
                        Text("Aceptar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBirthDatePicker = false }) {
                        Text("Cancelar")
                    }
                }
            ) {
                DatePicker(
                    state = datePickerState,
                    showModeToggle = false
                )
            }
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FigmaEditField(
    label: String,
    value: String,
    iconRes: DrawableResource?,
    hideIconContainer: Boolean = false,
    readOnly: Boolean = false,
    onClickField: (() -> Unit)? = null,
    onValueChange: (String) -> Unit
) {
    val isDark = boroIsDarkTheme()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 13.sp,
                fontFamily = interFontFamily(),
                fontWeight = FontWeight(500),
                color = Color(0xFF94A3B8),
            ),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = boroAuthTextFieldColors(),
                readOnly = readOnly,
                leadingIcon = if (!hideIconContainer) {
                    {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 12.dp)
                        ) {
                            if (iconRes != null) {
                                Image(
                                    painter = painterResource(iconRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            VerticalDivider(
                                modifier = Modifier.height(20.dp).width(1.dp),
                                color = if (isDark) BoroDarkInputBorder else Color(0xFFE2E8F0),
                            )
                        }
                    }
                } else null,
                textStyle = TextStyle(
                    fontSize = 15.sp,
                    fontFamily = interFontFamily(),
                    fontWeight = FontWeight(500),
                    color = boroOnSurfacePrimary()
                ),
                singleLine = true
            )

            if (onClickField != null) {
                // Capa de toque para evitar que el TextField consuma el click sin disparar el calendario.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onClickField()
                        }
                )
            }
        }
    }
}

private fun formatDateFromUtcMillis(utcMillis: Long): String {
    val epochDay = floorDiv(utcMillis, MILLIS_PER_DAY)
    val (year, month, day) = civilFromEpochDay(epochDay)
    val dayText = day.toString().padStart(2, '0')
    val monthText = month.toString().padStart(2, '0')
    return "$dayText/$monthText/$year"
}

private fun String.toUtcMillisOrNull(): Long? {
    val parts = split("/")
    if (parts.size != 3) return null

    val day = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val year = parts[2].toIntOrNull() ?: return null
    if (!isValidDate(year = year, month = month, day = day)) return null

    return epochDayFromCivil(year = year, month = month, day = day) * MILLIS_PER_DAY
}

private fun isValidDate(year: Int, month: Int, day: Int): Boolean {
    if (month !in 1..12 || day < 1) return false

    val daysInMonth = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> return false
    }

    return day <= daysInMonth
}

private fun isLeapYear(year: Int): Boolean {
    return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0
}

private fun civilFromEpochDay(epochDay: Long): Triple<Int, Int, Int> {
    var z = epochDay + 719_468
    val era = if (z >= 0) z / 146_097 else (z - 146_096) / 146_097
    val doe = z - era * 146_097
    val yoe = (doe - doe / 1_460 + doe / 36_524 - doe / 146_096) / 365
    var y = yoe + era * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = mp + if (mp < 10) 3 else -9
    if (m <= 2) y += 1

    return Triple(y.toInt(), m.toInt(), d.toInt())
}

private fun epochDayFromCivil(year: Int, month: Int, day: Int): Long {
    var y = year.toLong()
    val m = month.toLong()
    val d = day.toLong()

    y -= if (m <= 2L) 1 else 0
    val era = if (y >= 0) y / 400 else (y - 399) / 400
    val yoe = y - era * 400
    val doy = (153 * (m + if (m > 2L) -3 else 9) + 2) / 5 + d - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy

    return era * 146_097 + doe - 719_468
}

private fun floorDiv(a: Long, b: Long): Long {
    val quotient = a / b
    val remainder = a % b
    return if (remainder != 0L && (a xor b) < 0) quotient - 1 else quotient
}

