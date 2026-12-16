package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences

import java.security.MessageDigest

// Roles usados en MainActivity.kt (línea 67), AuthScreens.kt (línea 192) y Screens.kt (línea 526)
enum class Rol(val label: String) {
    GERENTE("Gerente"), SUPERVISOR("Supervisor"), TECNICO("Técnico")
}
// Singleton que persiste la sesión del usuario en SharedPreferences ("user_session")

object UserSession {
    private const val PREF_NAME = "user_session"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USERNAME = "username"
    private const val KEY_USER_ROLE = "user_role"
    private const val KEY_USER_NAME = "user_full_name"
    private const val KEY_PHONE = "user_phone"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }
    // Genera hash SHA-256 en hexadecimal; usado en AuthScreens.kt (líneas 144 y 282)
    fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
    // Guarda datos de sesión; invocado en AuthScreens.kt (líneas 68 y 151)
    fun login(context: Context, userId: Int, username: String, role: String, fullName: String, phone: String = "") {
        getPrefs(context).edit().apply {
            putInt(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putString(KEY_USER_ROLE, role)
            putString(KEY_USER_NAME, fullName)
            putString(KEY_PHONE, phone)
            apply()
        }
    }
    // Limpia SharedPreferences; invocado en MainActivity.kt (línea 344)
    fun logout(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
    // Usado en isLoggedIn (línea 62) y en Screens.kt (línea 542)
    fun getUserId(context: Context): Int = getPrefs(context).getInt(KEY_USER_ID, -1)

    // Convierte el rol guardado al enum Rol; usado en MainActivity.kt (línea 130) y Screens.kt (línea 526)
    fun getUserRole(context: Context): Rol {
        val roleStr = getPrefs(context).getString(KEY_USER_ROLE, "TECNICO") ?: "TECNICO"
        // "ADMINISTRADOR" se mantiene para las cuentas creadas antes del cambio a "Gerente"
        return when (roleStr.uppercase()) {
            "GERENTE", "ADMINISTRADOR" -> Rol.GERENTE
            "SUPERVISOR" -> Rol.SUPERVISOR
            else -> Rol.TECNICO
        }
    }

    fun getFullName(context: Context): String? = getPrefs(context).getString(KEY_USER_NAME, null)
    fun getPhone(context: Context): String = getPrefs(context).getString(KEY_PHONE, "") ?: ""
    fun getUsername(context: Context): String? = getPrefs(context).getString(KEY_USERNAME, null)
    fun isLoggedIn(context: Context): Boolean = getUserId(context) != -1
}
