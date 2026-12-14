package com.example.myapplication

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.myapplication.network.GoogleSignInHelper
import com.example.myapplication.network.PermissionHelper
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.network.UserData
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onNavigateToRegister: () -> Unit) {
    val context = LocalContext.current
    val db = remember { DatabaseHelper(context) }
    val scope = rememberCoroutineScope()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Configurar Google Sign-In
    val googleHelper = remember { GoogleSignInHelper(context) }
    val permissionHelper = remember { PermissionHelper(context) }

    // Launcher para el resultado de Google
    val googleSignInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            scope.launch {
                googleHelper.handleSignInResult(result.data)
                    .onSuccess { userData ->
                        // Guardar en MySQL vía API (si falla, se continúa con el login local)
                        guardarUsuarioEnMySQL(userData)

                        // Guardar sesión local
                        UserSession.login(
                            context,
                            userData.uid.hashCode(), // ID temporal
                            userData.email ?: "google_user",
                            "Técnico", // Rol por defecto para usuarios Google
                            userData.name ?: "Usuario Google",
                            userData.phone ?: ""
                        )
                        onLoginSuccess()
                    }
                    .onFailure { error ->
                        Toast.makeText(
                            context,
                            "Error: ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
        }
    }

    fun signInWithGoogle() {
        // Verificar permisos primero
        if (permissionHelper.hasAllPermissions()) {
            googleSignInLauncher.launch(googleHelper.getSignInIntent())
        } else {
            permissionHelper.requestPermissions(context as Activity)
            // Nota: el usuario deberá hacer clic de nuevo después de aceptar los permisos
            Toast.makeText(
                context,
                "Por favor acepta los permisos y vuelve a intentar",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("FRUTIS MONITOR", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
        Text("Bienvenido de nuevo", fontSize = 16.sp, color = TextSecondary)

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Usuario") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryGreen) },
                    singleLine = true
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryGreen) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )

                Button(
                    onClick = {
                        if (username.isEmpty() || password.isEmpty()) {
                            Toast.makeText(context, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                        } else {
                            scope.launch {
                                val userId = db.checkUser(username, UserSession.hashPassword(password))
                                if (userId != -1) {
                                    val details = db.getUserDetails(userId)
                                    val role = details?.get("rol") ?: "Técnico"
                                    val fullName = details?.get("nombre") ?: "Usuario"
                                    val phone = details?.get("telefono") ?: ""
                                    UserSession.login(context, userId, username, role, fullName, phone)
                                    onLoginSuccess()
                                } else {
                                    Toast.makeText(context, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Iniciar Sesión", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { signInWithGoogle() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LightGreenBg,
                        contentColor = PrimaryGreen
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Continuar con Google", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateToRegister) {
            Text("¿No tienes cuenta? Regístrate aquí", color = PrimaryGreen, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onBackToLogin: () -> Unit) {
    val context = LocalContext.current
    val db = remember { DatabaseHelper(context) }
    val scope = rememberCoroutineScope()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Supervisor") }

    val roles = listOf("Supervisor", "Técnico", "Gerente")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Crear Cuenta", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
        Text("Únete a Frutis Monitor", fontSize = 16.sp, color = TextSecondary)

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nombre Completo") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryGreen) },
                    singleLine = true
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Usuario") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PrimaryGreen) },
                    singleLine = true
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryGreen) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Teléfono (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = PrimaryGreen) },
                    singleLine = true
                )

                Text("Rol de Usuario", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = TextPrimary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    roles.forEach { r ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (role == r) PrimaryGreen else Color.White)
                                .clickable { role = r }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(r, fontSize = 11.sp, color = if (role == r) Color.White else TextPrimary)
                        }
                    }
                }

                Button(
                    onClick = {
                        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
                            Toast.makeText(context, "Complete los campos obligatorios", Toast.LENGTH_SHORT).show()
                        } else {
                            scope.launch {
                                val hashedPassword = UserSession.hashPassword(password)
                                val result = db.registerUser(username, hashedPassword, fullName, role, phone)
                                if (result != -1L) {
                                    Toast.makeText(context, "Cuenta creada exitosamente", Toast.LENGTH_SHORT).show()
                                    onBackToLogin()
                                } else {
                                    Toast.makeText(
                                        context,
                                        "El usuario ya existe o no hay conexión con el servidor",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Registrarme", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onBackToLogin) {
            Text("Ya tengo cuenta. Iniciar sesión", color = PrimaryGreen, fontWeight = FontWeight.Medium)
        }
    }
}

// Función auxiliar para guardar usuario en MySQL
private suspend fun guardarUsuarioEnMySQL(userData: GoogleSignInHelper.FirebaseUserData) {
    try {
        RetrofitClient.instance.saveUser(
            UserData(
                email = userData.email,
                name = userData.name,
                firebase_uid = userData.uid,
                phone = userData.phone
            )
        )
    } catch (e: Exception) {
        // Si falla el servidor, igual permitimos el login local
        println("Error al guardar en servidor: ${e.message}")
    }
}