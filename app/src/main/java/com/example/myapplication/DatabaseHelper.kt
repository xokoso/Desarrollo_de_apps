package com.example.myapplication

import android.content.Context
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class SensorData(val id: Int, val nombre: String, val cuartel: String, val valor: String, val unidad: String, val estado: String)
data class ActuatorData(val id: Int, val nombre: String, val activo: Boolean)

private data class LoginReq(val username: String, val password: String)
private data class RegisterReq(val username: String, val password: String, val nombre: String, val rol: String, val telefono: String)
private data class AlertReq(val cuartel: String, val tipo: String, val valor: String, val fecha: String, val obs: String)
private data class EstadoReq(val estado: String)
private data class ActivoReq(val activo: Boolean)
private data class IdRes(val id: Long)
private data class AffectedRes(val affected: Int)

private interface Api {
    @POST("register") suspend fun register(@Body r: RegisterReq): IdRes
    @POST("login") suspend fun login(@Body r: LoginReq): IdRes
    @GET("usuarios/{id}") suspend fun user(@Path("id") id: Int): Map<String, String>

    @POST("alertas") suspend fun insertAlert(@Body r: AlertReq): IdRes
    @GET("alertas") suspend fun alerts(): List<Map<String, String>>
    @DELETE("alertas/{id}") suspend fun deleteAlert(@Path("id") id: Int): AffectedRes

    @GET("sensores") suspend fun sensors(): List<SensorData>
    @PUT("sensores/{id}") suspend fun setSensor(@Path("id") id: Int, @Body r: EstadoReq)
    @GET("actuadores") suspend fun actuators(): List<ActuatorData>
    @PUT("actuadores/{id}") suspend fun setActuator(@Path("id") id: Int, @Body r: ActivoReq)
}

@Suppress("UNUSED_PARAMETER")
class DatabaseHelper(context: Context) {

    companion object {
        // Emulador: 10.0.2.2 es tu PC. Celular real: pon la IP de tu PC, ej: http://192.168.1.50:3000/
        private const val BASE_URL = "http://localhost:3000/"

        private val api: Api by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(Api::class.java)
        }
    }

    // --- USUARIOS ---

    suspend fun registerUser(username: String, passwordHash: String, name: String, role: String, phone: String = ""): Long =
        try { api.register(RegisterReq(username, passwordHash, name, role, phone)).id } catch (e: Exception) { -1L }

    suspend fun checkUser(username: String, passwordHash: String): Int =
        try { api.login(LoginReq(username, passwordHash)).id.toInt() } catch (e: Exception) { -1 }

    suspend fun getUserDetails(userId: Int): Map<String, String>? =
        try { api.user(userId) } catch (e: Exception) { null }

    // --- ALERTAS ---

    suspend fun insertAlert(quarter: String, type: String, value: String, date: String, obs: String): Long =
        try { api.insertAlert(AlertReq(quarter, type, value, date, obs)).id } catch (e: Exception) { -1L }

    suspend fun getAllAlerts(): List<Map<String, String>> =
        try { api.alerts() } catch (e: Exception) { emptyList() }

    suspend fun deleteAlert(id: Int): Int =
        try { api.deleteAlert(id).affected } catch (e: Exception) { 0 }

    // --- SENSORES Y ACTUADORES ---

    suspend fun getSensors(): List<SensorData> =
        try { api.sensors() } catch (e: Exception) { emptyList() }

    suspend fun setSensorState(id: Int, estado: String) {
        try { api.setSensor(id, EstadoReq(estado)) } catch (e: Exception) { }
    }

    suspend fun getActuators(): List<ActuatorData> =
        try { api.actuators() } catch (e: Exception) { emptyList() }

    suspend fun setActuator(id: Int, activo: Boolean) {
        try { api.setActuator(id, ActivoReq(activo)) } catch (e: Exception) { }
    }
}