package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ==================== HOME SCREEN ====================
// Panel principal; invocado desde MainActivity.kt (línea 302)
@Composable
fun HomeScreen(
    openAlerts: () -> Unit,
    openQuarters: () -> Unit,
    openDetail: () -> Unit,
    openSystem: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground) // MainActivity.kt (línea 28)
            .padding(16.dp)
    ) {
        Text(
            "Panel Principal",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen
        )
        Text(
            "Resumen del sistema",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Fila superior de tarjetas KPI (HomeCard definido en la línea 117)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeCard(
                modifier = Modifier.weight(1f),
                title = "Alertas",
                value = "3",
                icon = Icons.Default.Notifications,
                color = CriticalRed,
                onClick = openAlerts // MainActivity.kt (línea 303)
            )
            HomeCard(
                modifier = Modifier.weight(1f),
                title = "Cuarteles",
                value = "4",
                icon = Icons.Default.Place,
                color = PrimaryGreen,
                onClick = openQuarters // MainActivity.kt (línea 306)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Fila inferior de tarjetas KPI
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeCard(
                modifier = Modifier.weight(1f),
                title = "Sensores",
                value = "12",
                icon = Icons.Default.Settings,
                color = WarningAmber,
                onClick = openDetail // MainActivity.kt (línea 309)
            )
            HomeCard(
                modifier = Modifier.weight(1f),
                title = "Sistema",
                value = "OK",
                icon = Icons.Default.CheckCircle,
                color = PrimaryGreen,
                onClick = openSystem // MainActivity.kt (línea 312)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Acceso rápido",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Elementos de acceso rápido (QuickAccessItem definido en la línea 150)
        QuickAccessItem(
            title = "Ver alertas activas",
            subtitle = "3 alertas sin revisar",
            icon = Icons.Default.Notifications,
            onClick = openAlerts
        )
        QuickAccessItem(
            title = "Estado de cuarteles",
            subtitle = "4 cuarteles monitoreados",
            icon = Icons.Default.Place,
            onClick = openQuarters
        )
        QuickAccessItem(
            title = "Historial de reportes",
            subtitle = "Ver registros anteriores",
            icon = Icons.Default.History,
            onClick = openDetail
        )
    }
}

// Tarjeta métrica reutilizable usada en HomeScreen (líneas 56, 65, 78 y 87)
@Composable
private fun HomeCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                title,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

// Fila de acceso rápido usada en HomeScreen (líneas 100, 106 y 112)
@Composable
private fun QuickAccessItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryGreen,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Medium, color = TextPrimary)
                Text(subtitle, fontSize = 12.sp, color = TextSecondary)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

// ==================== ALERTS SCREEN ====================
// Lista de AlertData (MainActivity.kt, línea 38); invocada desde MainActivity.kt (línea 317)
@Composable
fun AlertsScreen(
    alerts: List<AlertData>,
    onMarkReviewed: (Int) -> Unit,
    openDetail: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(16.dp)
    ) {
        Text(
            "Alertas",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen
        )
        Text(
            "${alerts.count { !it.isReviewed }} sin revisar",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Renderiza cada alerta usando AlertCard (línea 223)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(alerts) { alert ->
                AlertCard(
                    alert = alert,
                    onMarkReviewed = { onMarkReviewed(alert.id) }, // MainActivity.kt (línea 320)
                    onClick = openDetail // MainActivity.kt (línea 329)
                )
            }
        }
    }
}

// Tarjeta individual de alerta usada en AlertsScreen (línea 212)
@Composable
private fun AlertCard(
    alert: AlertData,
    onMarkReviewed: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(alert.levelBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = alert.icon,
                    contentDescription = null,
                    tint = alert.levelColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    alert.title,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    alert.location,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Text(
                    alert.time,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    alert.value,
                    fontWeight = FontWeight.Bold,
                    color = alert.levelColor
                )
                Text(
                    alert.level,
                    fontSize = 11.sp,
                    color = alert.levelColor
                )
                if (!alert.isReviewed) {
                    TextButton(onClick = onMarkReviewed) {
                        Text("Marcar", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// ==================== QUARTERS SCREEN ====================
// Lista de cuarteles; invocada desde MainActivity.kt (línea 333)
@Composable
fun QuartersScreen(
    onSelectQuarter: () -> Unit
) {
    val quarters = listOf(
        "Cuartel Norte" to "Temperatura: 2.1°C · Riesgo de helada",
        "Cuartel Central" to "Temperatura: 8.5°C · Normal",
        "Cuartel Sur" to "Humedad: 45% · Normal",
        "Cuartel Poniente" to "Caudal: -32% · Revisar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(16.dp)
    ) {
        Text(
            "Cuarteles",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen
        )
        Text(
            "Estado de los 4 cuarteles monitoreados",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(quarters) { (name, status) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectQuarter() }, // MainActivity.kt (línea 335)
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(status, fontSize = 12.sp, color = TextSecondary)
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

// ==================== QUARTER DETAIL SCREEN ====================
// Detalle del cuartel y sensores; invocado desde MainActivity.kt (línea 338)
@Composable
fun QuarterDetailScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        // Barra superior con retorno a Quarters en MainActivity.kt (línea 339)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBackground)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = PrimaryGreen
                )
            }
            Text(
                "Detalle del Cuartel",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                "Cuartel Norte",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen
            )
            Text(
                "Estación T-01",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Filas de métricas mediante DetailItem (línea 405)
            DetailItem("Temperatura", "2.1°C", CriticalRed)
            DetailItem("Humedad", "78%", PrimaryGreen)
            DetailItem("Caudal", "-32%", WarningAmber)
            DetailItem("Última actualización", "Hoy, 06:42", TextSecondary)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Sensores activos",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filas de sensores mediante SensorItem (línea 419)
            SensorItem("Sensor T-01", "Temperatura", true)
            SensorItem("Sensor H-01", "Humedad", true)
            SensorItem("Sensor C-01", "Caudal", false)
        }
    }
}

// Fila etiqueta/valor con divisor usada en QuarterDetailScreen (líneas 385-388)
@Composable
private fun DetailItem(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary)
        Text(value, fontWeight = FontWeight.Bold, color = color)
    }
    HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)
}

// Fila de estado de sensor usada en QuarterDetailScreen (líneas 398-400)
@Composable
private fun SensorItem(name: String, type: String, active: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (active) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = null,
            tint = if (active) PrimaryGreen else WarningAmber,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontWeight = FontWeight.Medium)
            Text(type, fontSize = 12.sp, color = TextSecondary)
        }
        Text(
            if (active) "Activo" else "Inactivo",
            fontSize = 12.sp,
            color = if (active) PrimaryGreen else WarningAmber
        )
    }
}

// ==================== HISTORY SCREEN ====================
// Historial de eventos; invocado desde MainActivity.kt (línea 342)
@Composable
fun HistoryScreen() {
    val history = listOf(
        "Reporte de helada" to "Hoy, 06:42 · Cuartel Norte",
        "Caudal irregular" to "Hoy, 06:26 · Cuartel 04",
        "Nivel estanque bajo" to "Ayer, 18:14 · Estanque principal",
        "Mantenimiento preventivo" to "Ayer, 10:30 · Cuartel Central"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(16.dp)
    ) {
        Text(
            "Historial",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen
        )
        Text(
            "Registros anteriores",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(history) { (title, subtitle) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(title, fontWeight = FontWeight.Medium)
                            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

// ==================== PROFILE SCREEN ====================
// Perfil de usuario y cierre de sesión; invocado desde MainActivity.kt (línea 343)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // Avatar circular
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(PrimaryGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(50.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lee datos guardados en UserSession.kt (líneas 56, 61, 52 y 59-60)
        Text(
            UserSession.getFullName(context) ?: "Usuario",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            UserSession.getUsername(context) ?: "",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Rol: ${UserSession.getUserRole(context).label}",
            fontSize = 14.sp,
            color = PrimaryGreen,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Tarjeta con teléfono e ID mediante ProfileInfoItem (línea 562)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileInfoItem("Teléfono", UserSession.getPhone(context).ifEmpty { "No registrado" })
                ProfileInfoItem("ID de usuario", UserSession.getUserId(context).toString())
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Dispara logout en MainActivity.kt (línea 344)
        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CriticalRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cerrar Sesión", fontWeight = FontWeight.Bold)
        }
    }
}

// Fila etiqueta/valor usada en ProfileScreen (líneas 541-542)
@Composable
private fun ProfileInfoItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

// ==================== SYSTEM STATUS SCREEN ====================
// Estado general del sistema; invocado desde MainActivity.kt (línea 351)
@Composable
fun SystemStatusScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        // Barra superior con retorno a Home en MainActivity.kt (línea 352)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBackground)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = PrimaryGreen
                )
            }
            Text(
                "Estado del Sistema",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Banner de estado operativo
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = LightGreenBg)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            "Sistema Operativo",
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                        Text(
                            "Todos los servicios funcionando correctamente",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Detalles de red, sensores, sincronización y versión mediante StatusItem (línea 635)
            StatusItem("Conexión a servidor", "Activa", PrimaryGreen)
            StatusItem("Sensores en línea", "11 de 12", WarningAmber)
            StatusItem("Última sincronización", "Hoy, 06:45", TextSecondary)
            StatusItem("Versión de la app", "1.0.0", TextSecondary)
        }
    }
}

// Fila de estado con divisor usada en SystemStatusScreen (líneas 623-626)
@Composable
private fun StatusItem(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextPrimary)
        Text(value, fontWeight = FontWeight.Bold, color = color)
    }
    HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)
}