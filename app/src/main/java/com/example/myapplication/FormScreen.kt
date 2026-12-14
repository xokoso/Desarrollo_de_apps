package com.example.myapplication

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.telephony.SmsManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun sendDirectSms(context: Context, phone: String, message: String) {
    if (phone.isBlank()) {
        Toast.makeText(context, "El usuario no tiene teléfono registrado", Toast.LENGTH_SHORT).show()
        return
    }

    try {
        val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }

        val parts = smsManager.divideMessage(message)
        smsManager.sendMultipartTextMessage(phone, null, parts, null, null)

        Toast.makeText(context, "SMS de alerta enviado a $phone", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Error al enviar SMS: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

private fun makeDirectCall(context: Context, phone: String) {
    if (phone.isBlank()) {
        Toast.makeText(context, "El usuario no tiene teléfono registrado", Toast.LENGTH_SHORT).show()
        return
    }

    try {
        context.startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$phone")))
    } catch (e: Exception) {
        Toast.makeText(context, "Error al iniciar llamada: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun FormScreen(
    onBack: () -> Unit,
    phone: String = ""
) {
    val context = LocalContext.current
    val db = remember { DatabaseHelper(context) }
    val scope = rememberCoroutineScope()

    // Estados para los campos del formulario
    var selectedQuarter by remember { mutableStateOf("") }
    var eventType by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var observations by remember { mutableStateOf("") }

    val alertText = """
        ALERTA - Nuevo reporte
        Cuartel: $selectedQuarter
        Evento: $eventType
        Valor medido: $value
        Observaciones: ${observations.ifBlank { "Sin observaciones" }}
    """.trimIndent()

    // Permiso para enviar SMS
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) sendDirectSms(context, phone, alertText)
        else Toast.makeText(context, "Permiso de SMS denegado", Toast.LENGTH_SHORT).show()
    }

    // Permiso para realizar llamadas
    val callPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) makeDirectCall(context, phone)
        else Toast.makeText(context, "Permiso de teléfono denegado", Toast.LENGTH_SHORT).show()
    }

    val quarters = listOf(
        "Cuartel Norte",
        "Cuartel Central",
        "Cuartel Sur",
        "Cuartel Poniente"
    )

    val eventTypes = listOf(
        "Riesgo de Helada",
        "Caudal Irregular",
        "Nivel de Estanque",
        "Fallo de Sensor",
        "Otro"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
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
                "Nuevo Reporte",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text(
                "Registro de Alerta",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = PrimaryGreen
            )

            Text(
                "Complete la información del evento detectado",
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Selección de Cuartel
            Text(
                "Cuartel",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quarters.forEach { quarter ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selectedQuarter == quarter) PrimaryGreen
                                else Color.White
                            )
                            .clickable { selectedQuarter = quarter }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            quarter.split(" ").last(),
                            fontSize = 11.sp,
                            color = if (selectedQuarter == quarter) Color.White
                            else TextPrimary,
                            fontWeight = if (selectedQuarter == quarter) FontWeight.Bold
                            else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tipo de Evento
            Text(
                "Tipo de Evento",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                eventTypes.forEach { type ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { eventType = type }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (eventType == type),
                            onClick = { eventType = type },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = PrimaryGreen
                            )
                        )

                        Text(
                            type,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Valor de la lectura
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text("Valor medido (ej: 2.1°C, 60%)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = PrimaryGreen,
                    focusedLabelColor = PrimaryGreen
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Observaciones
            OutlinedTextField(
                value = observations,
                onValueChange = { observations = it },
                label = { Text("Observaciones adicionales") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = PrimaryGreen,
                    focusedLabelColor = PrimaryGreen
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botones de SMS y llamada
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Enviar SMS")
                }

                OutlinedButton(
                    onClick = {
                        callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Llamar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón Guardar
            Button(
                onClick = {
                    if (selectedQuarter.isEmpty() || eventType.isEmpty() || value.isEmpty()) {
                        Toast.makeText(
                            context,
                            "Por favor complete los campos obligatorios",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        scope.launch {
                            val fecha = SimpleDateFormat(
                                "dd/MM/yyyy HH:mm",
                                Locale.getDefault()
                            ).format(Date())

                            val result = db.insertAlert(
                                selectedQuarter,
                                eventType,
                                value,
                                fecha,
                                observations
                            )

                            if (result != -1L) {
                                Toast.makeText(
                                    context,
                                    "Reporte guardado",
                                    Toast.LENGTH_SHORT
                                ).show()

                                onBack()
                            } else {
                                Toast.makeText(
                                    context,
                                    "No se pudo guardar. Revise la conexión con el servidor",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    "Guardar Reporte",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}