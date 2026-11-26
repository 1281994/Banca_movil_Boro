package it.ioon.bancamovilboro.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.ioon.bancamovilboro.reusable_components.buttons.BoroPrimaryButton
import it.ioon.bancamovilboro.theme.boroSurfaceCardColor

@Composable
fun BiometricLoginScreen(
    error: String?,
    onBiometricLogin: () -> Unit,
    onUsePassword: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        onBiometricLogin()
    }

    Box(modifier = modifier.fillMaxSize()) {
        BoroAuthBackground()
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(96.dp))

            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                colors = CardDefaults.cardColors(containerColor = boroSurfaceCardColor()),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier =
                        Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Inicio biométrico",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Usa Face ID, huella o el método seguro de tu dispositivo para ingresar.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        textAlign = TextAlign.Center
                    )

                    if (!error.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    BoroPrimaryButton(text = "Continuar con biometría", onClick = onBiometricLogin)

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = onUsePassword) {
                        Text("Ingresar con usuario y contraseña")
                    }
                }
            }
        }
    }
}
