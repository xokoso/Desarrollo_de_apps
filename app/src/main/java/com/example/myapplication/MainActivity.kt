package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

// Paleta de colores global usada en AuthScreens.kt, FormScreen.kt y Screens.kt
val PrimaryGreen = Color(0xFF1E5642)
val LightGreenBg = Color(0xFFEBF3EF)
val ScreenBackground = Color(0xFFF6F8F7)
val CardBackground = Color.White
val TextPrimary = Color(0xFF1A1A1A)
val TextSecondary = Color(0xFF666666)
val CriticalRed = Color(0xFFD9534F)
val CriticalRedBg = Color(0xFFFDF0ED)
val WarningAmber = Color(0xFFE67E22)
val WarningAmberBg = Color(0xFFFEF5ED)

// Modelo de alerta en memoria; se pasa a AlertsScreen en Screens.kt (línea 187)
data class AlertData(
    val id: Int,
    val title: String,
    val value: String,
    val level: String,
    val levelColor: Color,
    val levelBg: Color,
    val location: String,
    val time: String,
    val icon: ImageVector,
    var isReviewed: Boolean = false
)

// Catálogo de rutas/pantallas controladas por el estado `screen` en FrutisMonitorApp (línea 134)
enum class Screen(val label: String, val icon: ImageVector, val badgeCount: Int = 0) {
    Login("Login", Icons.Default.Lock),
    Register("Registro", Icons.Default.PersonAdd),
    Home("Inicio", Icons.Default.Home),
    Alerts("Alertas", Icons.Default.Notifications, badgeCount = 0),
    Quarters("Cuarteles", Icons.AutoMirrored.Filled.List),
    History("Historial", Icons.Default.History),
    Profile("Perfil", Icons.Default.Person),
    Detail("Detalle", Icons.Default.Info),
    SystemStatus("Sistema", Icons.Default.Settings),
    Form("Formulario", Icons.Default.Add)
}

// Filtra las pestañas visibles según el enum Rol definido en UserSession.kt (línea 9)
private fun allowedScreens(rol: Rol): List<Screen> = when (rol) {
    Rol.TECNICO -> listOf(
        Screen.Home,
        Screen.Alerts,
        Screen.Profile
    )
    else -> listOf(
        Screen.Home,
        Screen.Alerts,
        Screen.Quarters,
        Screen.History,
        Screen.Profile
    )
}

// Actividad principal: solicita permisos runtime y monta el árbol Compose
class MainActivity : ComponentActivity() {

    // Permisos usados en FormScreen.kt (líneas 28, 52, 108 y 115)
    private val initialPermissions = arrayOf(
        Manifest.permission.SEND_SMS,
        Manifest.permission.CALL_PHONE
    )

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verifica y pide permisos faltantes al iniciar la actividad
        val missingPermissions = initialPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missingPermissions.isNotEmpty()) {
            requestPermissionsLauncher.launch(missingPermissions.toTypedArray())
        }

        setContent {
            MaterialTheme {
                FrutisMonitorApp() // Conecta con el composable raíz en la línea 124
            }
        }
    }
}

// Contenedor principal de sesión, navegación y estado de alertas
@Composable
private fun FrutisMonitorApp() {
    val context = LocalContext.current

    // Lee estado de sesión desde UserSession.kt (líneas 62 y 48)
    var isLoggedIn by remember {
        mutableStateOf(UserSession.isLoggedIn(context))
    }

    var userRole by remember {
        mutableStateOf(UserSession.getUserRole(context))
    }

    var screen by remember {
        mutableStateOf(
            if (isLoggedIn) Screen.Home else Screen.Login
        )
    }

    fun refreshSession() {
        isLoggedIn = UserSession.isLoggedIn(context)
        userRole = UserSession.getUserRole(context)
    }

    val allowed = allowedScreens(userRole) + listOf(
        Screen.Detail,
        Screen.SystemStatus,
        Screen.Form
    )

    // Fuerza Login/Register si no hay sesión activa; si el rol no permite la vista, vuelve a Home
    val current = when {
        !isLoggedIn -> if (screen == Screen.Register) {
            Screen.Register
        } else {
            Screen.Login
        }
        screen in allowed -> screen
        else -> Screen.Home
    }

    // Mantiene resaltada la pestaña Inicio cuando se abre una subvista sin tab propia
    val selectedNavigation =
        if (
            current == Screen.Detail ||
            current == Screen.SystemStatus ||
            current == Screen.Form
        ) {
            Screen.Home
        } else {
            current
        }

    // Lista inicial de alertas de ejemplo en memoria
    var alerts by remember {
        mutableStateOf(
            listOf(
                AlertData(
                    1,
                    "Riesgo de helada",
                    "2,1 °C",
                    "Crítica",
                    CriticalRed,
                    CriticalRedBg,
                    "Cuartel Norte · Estación T-01",
                    "Hoy, 06:42",
                    Icons.Default.AcUnit
                ),
                AlertData(
                    2,
                    "Caudal irregular",
                    "-32%",
                    "Media",
                    WarningAmber,
                    WarningAmberBg,
                    "Cuartel 04 · Línea secundaria",
                    "Hoy, 06:26",
                    Icons.Default.WaterDrop
                ),
                AlertData(
                    3,
                    "Nivel estanque bajo",
                    "19%",
                    "Media",
                    WarningAmber,
                    WarningAmberBg,
                    "Estanque principal",
                    "Ayer, 18:14",
                    Icons.Default.FormatColorFill
                )
            )
        )
    }

    Scaffold(
        containerColor = ScreenBackground,
        // Barra inferior oculta en Login, Register y Form
        bottomBar = {
            if (
                current != Screen.Login &&
                current != Screen.Register &&
                current != Screen.Form
            ) {
                NavigationBar(containerColor = Color.White) {
                    allowedScreens(userRole).forEach { destination ->
                        NavigationBarItem(
                            selected = selectedNavigation == destination,
                            onClick = {
                                screen = destination
                            },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        val activeCount = alerts.count { !it.isReviewed }
                                        if (
                                            destination == Screen.Alerts &&
                                            activeCount > 0
                                        ) {
                                            Badge(
                                                containerColor = CriticalRed,
                                                contentColor = Color.White
                                            ) {
                                                Text("$activeCount")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = destination.label,
                                        tint = if (selectedNavigation == destination) {
                                            PrimaryGreen
                                        } else {
                                            Color.Gray
                                        }
                                    )
                                }
                            },
                            label = {
                                Text(
                                    destination.label,
                                    color = if (selectedNavigation == destination) {
                                        PrimaryGreen
                                    } else {
                                        Color.Gray
                                    },
                                    fontSize = 11.sp
                                )
                            }
                        )
                    }
                }
            }
        },
        // Botón flotante en Home que abre FormScreen.kt (línea 79)
        floatingActionButton = {
            if (current == Screen.Home) {
                FloatingActionButton(
                    onClick = {
                        screen = Screen.Form
                    },
                    containerColor = PrimaryGreen,
                    contentColor = Color.White
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Nuevo Reporte"
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Router de pantallas que conecta cada Screen con su composable correspondiente
            when (current) {
                Screen.Login -> LoginScreen( // Conecta con AuthScreens.kt (línea 34)
                    onLoginSuccess = {
                        refreshSession()
                        screen = Screen.Home
                    },
                    onNavigateToRegister = {
                        screen = Screen.Register
                    }
                )
                Screen.Register -> RegisterScreen( // Conecta con AuthScreens.kt (línea 183)
                    onRegisterSuccess = {
                        screen = Screen.Login
                    },
                    onBackToLogin = {
                        screen = Screen.Login
                    }
                )
                Screen.Home -> HomeScreen( // Conecta con Screens.kt (línea 24)
                    openAlerts = {
                        screen = Screen.Alerts
                    },
                    openQuarters = {
                        screen = Screen.Quarters
                    },
                    openDetail = {
                        screen = Screen.Detail
                    },
                    openSystem = {
                        screen = Screen.SystemStatus
                    }
                )
                Screen.Alerts -> AlertsScreen( // Conecta con Screens.kt (línea 187)
                    alerts = alerts,
                    onMarkReviewed = { id ->
                        alerts = alerts.map {
                            if (it.id == id) {
                                it.copy(isReviewed = true)
                            } else {
                                it
                            }
                        }
                    },
                    openDetail = {
                        screen = Screen.Detail
                    }
                )
                Screen.Quarters -> QuartersScreen( // Conecta con Screens.kt (línea 285)
                    onSelectQuarter = {
                        screen = Screen.Detail
                    }
                )
                Screen.Detail -> QuarterDetailScreen( // Conecta con Screens.kt (línea 341)
                    onBack = {
                        screen = Screen.Quarters
                    }
                )
                Screen.History -> HistoryScreen() // Conecta con Screens.kt (línea 444)
                Screen.Profile -> ProfileScreen( // Conecta con Screens.kt (línea 492)
                    onLogout = {
                        UserSession.logout(context) // Conecta con UserSession.kt (línea 44)
                        refreshSession()
                        screen = Screen.Login
                    }
                )
                Screen.SystemStatus -> SystemStatusScreen( // Conecta con Screens.kt (línea 575)
                    onBack = {
                        screen = Screen.Home
                    }
                )
                Screen.Form -> FormScreen( // Conecta con FormScreen.kt (línea 79)
                    onBack = {
                        screen = Screen.Home
                    },
                    phone = UserSession.getPhone(context) // Conecta con UserSession.kt (línea 60)
                )
            }
        }
    }
}