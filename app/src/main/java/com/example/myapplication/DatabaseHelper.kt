package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class SensorData(val id: Int, val nombre: String, val cuartel: String, val valor: String, val unidad: String, val estado: String)
data class ActuatorData(val id: Int, val nombre: String, val activo: Boolean)

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "AgroAlerta.db"
        private const val DATABASE_VERSION = 2
        const val TABLE_ALERTS = "alertas"
        const val TABLE_USERS = "usuarios"
        const val TABLE_SENSORS = "sensores"
        const val TABLE_ACTUATORS = "actuadores"

        // Columnas Alertas
        const val COLUMN_ID = "id"
        const val COLUMN_QUARTER = "cuartel"
        const val COLUMN_TYPE = "tipo_evento"
        const val COLUMN_VALUE = "valor"
        const val COLUMN_DATE = "fecha"
        const val COLUMN_OBSERVATIONS = "observaciones"

        // Columnas Usuarios
        const val USER_COLUMN_ID = "id"
        const val USER_COLUMN_USERNAME = "username"
        const val USER_COLUMN_PASSWORD = "password"
        const val USER_COLUMN_NAME = "nombre_completo"
        const val USER_COLUMN_ROLE = "rol"
        const val USER_COLUMN_PHONE = "telefono"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableAlerts = ("CREATE TABLE $TABLE_ALERTS ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COLUMN_QUARTER TEXT,"
                + "$COLUMN_TYPE TEXT,"
                + "$COLUMN_VALUE TEXT,"
                + "$COLUMN_DATE TEXT,"
                + "$COLUMN_OBSERVATIONS TEXT)")

        val createTableUsers = ("CREATE TABLE $TABLE_USERS ("
                + "$USER_COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$USER_COLUMN_USERNAME TEXT UNIQUE,"
                + "$USER_COLUMN_PASSWORD TEXT,"
                + "$USER_COLUMN_NAME TEXT,"
                + "$USER_COLUMN_ROLE TEXT,"
                + "$USER_COLUMN_PHONE TEXT)")

        db.execSQL(createTableAlerts)
        db.execSQL(createTableUsers)
        createDataTables(db)
    }

    // Tablas de sensores y actuadores, con datos de ejemplo iniciales
    private fun createDataTables(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS $TABLE_SENSORS (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, cuartel TEXT, valor TEXT, unidad TEXT, estado TEXT)")
        db.execSQL("CREATE TABLE IF NOT EXISTS $TABLE_ACTUATORS (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, activo INTEGER)")

        val sensores = listOf(
            listOf("Humedad suelo", "Norte", "71", "%", "OK"),
            listOf("Humedad suelo", "Central", "68", "%", "OK"),
            listOf("Humedad suelo", "Sur", "64", "%", "OK"),
            listOf("Humedad suelo", "Poniente", "52", "%", "En mantención"),
            listOf("Temperatura", "Norte", "2,1", "°C", "OK"),
            listOf("Temperatura", "Central", "5,8", "°C", "OK"),
            listOf("Temperatura", "Sur", "6,2", "°C", "OK"),
            listOf("Temperatura", "Poniente", "5,4", "°C", "OK"),
            listOf("Humedad relativa", "Predio", "45", "%", "OK"),
            listOf("Radiación solar", "Predio", "182", " W/m²", "OK"),
            listOf("Nivel de estanque", "Estanque", "78", "%", "OK"),
            listOf("Caudal", "Principal", "12", " L/s", "OK"),
            listOf("Caudal", "Poniente", "0", " L/s", "Error")
        )
        sensores.forEach { (n, c, v, u, e) ->
            db.execSQL("INSERT INTO $TABLE_SENSORS (nombre, cuartel, valor, unidad, estado) VALUES (?,?,?,?,?)", arrayOf<Any>(n, c, v, u, e))
        }
        listOf("Bomba Principal" to 1, "Electroválvulas" to 1, "Anti-Heladas" to 0).forEach { (n, a) ->
            db.execSQL("INSERT INTO $TABLE_ACTUATORS (nombre, activo) VALUES (?,?)", arrayOf<Any>(n, a))
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // De la versión 1 a la 2: se conservan los usuarios y se agregan teléfono, sensores y actuadores
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE $TABLE_USERS ADD COLUMN $USER_COLUMN_PHONE TEXT")
            createDataTables(db)
        }
    }

    // --- MÉTODOS DE USUARIOS ---

    fun registerUser(username: String, passwordHash: String, name: String, role: String, phone: String = ""): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(USER_COLUMN_USERNAME, username)
            put(USER_COLUMN_PASSWORD, passwordHash)
            put(USER_COLUMN_NAME, name)
            put(USER_COLUMN_ROLE, role)
            put(USER_COLUMN_PHONE, phone)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun checkUser(username: String, passwordHash: String): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT $USER_COLUMN_ID FROM $TABLE_USERS WHERE $USER_COLUMN_USERNAME=? AND $USER_COLUMN_PASSWORD=?", arrayOf(username, passwordHash))

        var userId = -1
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0)
        }
        cursor.close()
        return userId
    }

    fun getUserDetails(userId: Int): Map<String, String>? {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS WHERE $USER_COLUMN_ID=?", arrayOf(userId.toString()))

        var userMap: Map<String, String>? = null
        if (cursor.moveToFirst()) {
            userMap = mutableMapOf(
                "username" to cursor.getString(cursor.getColumnIndexOrThrow(USER_COLUMN_USERNAME)),
                "nombre" to cursor.getString(cursor.getColumnIndexOrThrow(USER_COLUMN_NAME)),
                "rol" to cursor.getString(cursor.getColumnIndexOrThrow(USER_COLUMN_ROLE)),
                "telefono" to (cursor.getString(cursor.getColumnIndexOrThrow(USER_COLUMN_PHONE)) ?: "")
            )
        }
        cursor.close()
        return userMap
    }

    // Función para insertar un nuevo reporte
    fun insertAlert(quarter: String, type: String, value: String, date: String, obs: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_QUARTER, quarter)
            put(COLUMN_TYPE, type)
            put(COLUMN_VALUE, value)
            put(COLUMN_DATE, date)
            put(COLUMN_OBSERVATIONS, obs)
        }
        return db.insert(TABLE_ALERTS, null, values)
    }

    // Función para obtener todos los reportes guardados
    fun getAllAlerts(): List<Map<String, String>> {
        val list = mutableListOf<Map<String, String>>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ALERTS ORDER BY id DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val map = mutableMapOf<String, String>()
                map[COLUMN_ID] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID))
                map[COLUMN_QUARTER] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUARTER))
                map[COLUMN_TYPE] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE))
                map[COLUMN_VALUE] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VALUE))
                map[COLUMN_DATE] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                map[COLUMN_OBSERVATIONS] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBSERVATIONS))
                list.add(map)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // Función para eliminar un reporte
    fun deleteAlert(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_ALERTS, "$COLUMN_ID=?", arrayOf(id.toString()))
    }

    // --- SENSORES Y ACTUADORES ---

    fun getSensors(): List<SensorData> {
        val list = mutableListOf<SensorData>()
        val cursor = this.readableDatabase.rawQuery("SELECT id, nombre, cuartel, valor, unidad, estado FROM $TABLE_SENSORS ORDER BY id", null)
        while (cursor.moveToNext()) {
            list.add(SensorData(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4), cursor.getString(5)))
        }
        cursor.close()
        return list
    }

    fun setSensorState(id: Int, estado: String) {
        val values = ContentValues().apply { put("estado", estado) }
        this.writableDatabase.update(TABLE_SENSORS, values, "id=?", arrayOf(id.toString()))
    }

    fun getActuators(): List<ActuatorData> {
        val list = mutableListOf<ActuatorData>()
        val cursor = this.readableDatabase.rawQuery("SELECT id, nombre, activo FROM $TABLE_ACTUATORS ORDER BY id", null)
        while (cursor.moveToNext()) {
            list.add(ActuatorData(cursor.getInt(0), cursor.getString(1), cursor.getInt(2) == 1))
        }
        cursor.close()
        return list
    }

    fun setActuator(id: Int, activo: Boolean) {
        val values = ContentValues().apply { put("activo", if (activo) 1 else 0) }
        this.writableDatabase.update(TABLE_ACTUATORS, values, "id=?", arrayOf(id.toString()))
    }
}
