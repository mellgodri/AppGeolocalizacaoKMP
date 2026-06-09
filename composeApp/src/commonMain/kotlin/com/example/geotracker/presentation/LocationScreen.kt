package com.example.geotracker.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.geotracker.domain.repository.LocationRepository
import kotlin.math.round

private val ScreenBackground = Color(0xFFF3F4F6)
private val CardBackground = Color(0xFFFFFFFF)
private val PrimaryBlue = Color(0xFF1688E8)
private val StopRed = Color(0xFFB55B5B)
private val SoftGray = Color(0xFFF2F2F5)
private val TextGray = Color(0xFF7B7B85)
private val PermissionBox = Color(0xFFEAF4FF)

@Composable
fun LocationScreen(
    locationRepository: LocationRepository
) {
    val coordinates by locationRepository.coordinates.collectAsState()
    val hasPermission by locationRepository.hasPermission.collectAsState()
    val isTracking by locationRepository.isTracking.collectAsState()
    val errorMessage by locationRepository.errorMessage.collectAsState()

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            locationRepository.requestPermission()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ScreenBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            LocationPanel(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .widthIn(max = 390.dp),
                hasPermission = hasPermission,
                isTracking = isTracking,
                errorMessage = errorMessage,
                latitude = coordinates?.latitude?.formatCoordinate() ?: "Aguardando...",
                longitude = coordinates?.longitude?.formatCoordinate() ?: "Aguardando...",
                onStart = {
                    if (hasPermission) {
                        locationRepository.startTracking()
                    } else {
                        locationRepository.requestPermission()
                    }
                },
                onStop = locationRepository::stopTracking
            )

            BottomMenuPreview(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 390.dp)
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LocationPanel(
    modifier: Modifier = Modifier,
    hasPermission: Boolean,
    isTracking: Boolean,
    errorMessage: String?,
    latitude: String,
    longitude: String,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Acompanhamento\nde Localização",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Status: Permissão de Localização",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Text(
                    text = when {
                        hasPermission && isTracking -> "Status: Rastreamento ativo.\nO aplicativo está atualizando sua localização."
                        hasPermission -> "Status: Permissão concedida.\nClique em iniciar para atualizar sua localização."
                        else -> "Status: Permissão pendente.\nO aplicativo precisa da sua permissão para usar a localização."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )

                if (!hasPermission) {
                    PermissionRequestBox()
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = StopRed,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onStart,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text(if (hasPermission) "Iniciar" else "Permitir")
                }

                OutlinedButton(
                    onClick = onStop,
                    modifier = Modifier.weight(1f),
                    enabled = isTracking,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StopRed),
                ) {
                    Text("Parar")
                }
            }

            HorizontalDivider(color = Color(0xFFE8E8ED))

            Text(
                text = "Dados de Coordenadas",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            CoordinateBox(
                latitude = latitude,
                longitude = longitude
            )
        }
    }
}

@Composable
private fun PermissionRequestBox() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PermissionBox)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Permissão necessária",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            text = "Toque em Permitir para autorizar o uso da sua localização atual.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Black
        )
    }
}

@Composable
private fun CoordinateBox(
    latitude: String,
    longitude: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SoftGray)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CoordinateRow(label = "Latitude", value = latitude)
        HorizontalDivider(color = Color(0xFFD9D9E0))
        CoordinateRow(label = "Longitude", value = longitude)
    }
}

@Composable
private fun CoordinateRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextGray
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
    }
}

@Composable
private fun BottomMenuPreview(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 34.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "⌂",
            color = PrimaryBlue,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "◉",
            color = TextGray,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "⚙",
            color = TextGray,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

private fun Double.formatCoordinate(): String {
    val roundedValue = round(this * 1_000_000.0) / 1_000_000.0
    return roundedValue.toString()
}
