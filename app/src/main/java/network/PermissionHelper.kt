package com.example.myapplication.network

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class PermissionHelper(private val context: Context) {

    companion object {
        const val PERMISSION_REQUEST_CODE = 1001
    }

    // Permisos que necesitamos
    private val requiredPermissions = mutableListOf(
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.READ_SMS
    ).apply {
        // Android 13+ (API 33) necesita permiso especial para notificaciones
        if (Build.VERSION.SDK_INT >= 33) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Verifica si ya tenemos todos los permisos
    fun hasAllPermissions(): Boolean {
        return requiredPermissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) ==
                    PackageManager.PERMISSION_GRANTED
        }
    }

    // Devuelve lista de permisos que faltan
    fun getMissingPermissions(): Array<String> {
        return requiredPermissions
            .filter { permission ->
                ContextCompat.checkSelfPermission(context, permission) !=
                        PackageManager.PERMISSION_GRANTED
            }
            .toTypedArray()
    }

    // Solicita los permisos faltantes
    fun requestPermissions(activity: Activity) {
        val missing = getMissingPermissions()
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                activity,
                missing,
                PERMISSION_REQUEST_CODE
            )
        }
    }

    // Verifica si el usuario denegó permanentemente (para mostrar mensaje especial)
    fun shouldShowRequestPermissionRationale(activity: Activity): Boolean {
        return requiredPermissions.any { permission ->
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        }
    }
}
