package com.example.myapplication

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.network.GoogleSignInHelper
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.network.UserData
import kotlinx.coroutines.launch

// Pantalla de inicio de sesión; llamada desde MainActivity.kt (línea 285)
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onNavigateToRegister: () -> Unit) {
    val context = LocalContext.current
    val db = remember { DatabaseHelper(context) } // Conecta con DatabaseHelper.kt (línea 44)
    val scope = rememberCoroutineScope()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val googleHelper = remember { GoogleSignInHelper(context) }
    // Recibe el resultado del intent de Google Sign-In, guarda el usuario y abre la sesión
    val googleSignInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            scope.launch {
                googleHelper.handleSignInResult(result.data)
                    .onSuccess { userData ->
                        val emailOrUser = userData.email ?: "google_user"
                        val fullName = userData.name ?: "Usuario Google"
                        val phone = userData.phone ?: ""

                        guardarUsuarioEnMySQL(userData)

                        // Si el usuario ya existe en la BD/API, intenta obtener su rol real; si no, usa "Técnico"
                        val existingId = db.checkUser(emailOrUser, "")
                        val resolvedId = if (existingId != -1) existingId else userData.uid.hashCode()
                        val details = if (existingId != -1) db.getUserDetails(existingId) else null
                        val role = details?.get("rol") ?: "Técnico"

                        UserSession.login(
                            context = context,
                            userId = resolvedId,
                            username = emailOrUser,
                            role = role,
                            fullName = details?.get("nombre") ?: fullName,
                            phone = details?.get("telefono") ?: phone
                        )
                        onLoginSuccess() //te lleva al main
                    }
                    .onFailure { error ->
                        Log.e("GoogleSignIn", "Error al procesar resultado de Google", error)
                        Toast.makeText(
                            context,
                            "Error Google Sign-In: ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
        } else {
            Log.w("GoogleSignIn", "Login cancelado o resultCode=${result.resultCode}")
            Toast.makeText(
                context,
                "No se completó el inicio de sesión con Google",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    //selector de cuentas de google
    fun signInWithGoogle() {
        try {
            googleSignInLauncher.launch(googleHelper.getSignInIntent())
        } catch (e: Exception) {
            Log.e("GoogleSignIn", "No se pudo abrir el selector de Google", e)
            Toast.makeText(
                context,
                "Error al abrir Google Sign-In: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
    //ui de logueo con google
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
// Valida credenciales en backend vía DatabaseHelper.kt (líneas 63 y 65) y hashea con UserSession.kt (línea 27)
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
// Botón de acceso con Google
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
// Navega a RegisterScreen vía callback de MainActivity.kt (línea 290)
        TextButton(onClick = onNavigateToRegister) {
            Text("¿No tienes cuenta? Regístrate aquí", color = PrimaryGreen, fontWeight = FontWeight.Medium)
        }
    }
}
// Pantalla de registro de usuario; llamada desde MainActivity.kt (línea 294)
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
// Selector de rol para el nuevo usuario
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
// Envía el registro con contraseña hasheada (UserSession.kt, línea 27) vía DatabaseHelper.kt (línea 60)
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
// Sincroniza datos de usuario Google con el backend mediante RetrofitClient (retro facilita conexion a la api)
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
        Log.e("GoogleSignIn", "Error al guardar usuario en MySQL", e)
    }
}