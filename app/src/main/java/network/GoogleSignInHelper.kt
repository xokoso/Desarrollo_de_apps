package com.example.myapplication.network

import android.content.Context
import android.content.Intent
import com.example.myapplication.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class GoogleSignInHelper(private val context: Context) {

    private val googleSignInClient: GoogleSignInClient
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    //el web id lo saca de strings.xml que esa clave viene del google json
    init {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(context, gso)
    }

    // Lanza el intent de Google Sign-In
    fun getSignInIntent(): Intent = googleSignInClient.signInIntent

    // Procesa el resultado y devuelve el usuario de Firebase
    suspend fun handleSignInResult(data: Intent?): Result<FirebaseUserData> {
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val user = authResult.user

            Result.success(
                FirebaseUserData(
                    email = user?.email,
                    name = user?.displayName,
                    uid = user?.uid,
                    phone = user?.phoneNumber
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Cierra sesión
    fun signOut() {
        firebaseAuth.signOut()
        googleSignInClient.signOut()
    }

    data class FirebaseUserData(
        val email: String?,
        val name: String?,
        val uid: String?,
        val phone: String?
    )
}