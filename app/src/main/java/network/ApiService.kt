package com.example.myapplication.network

import retrofit2.http.Body
import retrofit2.http.POST

// Datos que enviaremos al servidor
data class UserData(
    val email: String?,
    val name: String?,
    val firebase_uid: String?,
    val phone: String? = null  // Opcional, por si necesitas el teléfono
)

// Respuesta del servidor
data class ApiResponse(
    val success: Boolean,
    val message: String,
    val user_id: Int? = null
)

interface ApiService {

    @POST("api/save_user.php")
    suspend fun saveUser(@Body user: UserData): ApiResponse

    @POST("api/login.php")
    suspend fun login(@Body user: UserData): ApiResponse

    // Para verificar si el usuario ya existe
    @POST("api/check_user.php")
    suspend fun checkUser(@Body user: UserData): ApiResponse
}