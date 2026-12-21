package com.cfdevelopment.RabEat.data

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.cfdevelopment.RabEat.BuildConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import java.util.concurrent.CancellationException

class GoogleAuthUiClient(
    private val context: Context
) {
    private val auth = FirebaseAuth.getInstance()
    private val credentialManager = CredentialManager.create(context)
    private val TAG = "GoogleAuth"

    suspend fun signIn(activityContext: Context): SignInResult {
        val serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (serverClientId.isBlank()) {
            return SignInResult(data = null, errorMessage = "Google Web Client ID no configurado.")
        }

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val result = credentialManager.getCredential(
                context = activityContext,
                request = request
            )

            val credential = result.credential
            if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val googleCredentials = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                val user = auth.signInWithCredential(googleCredentials).await().user

                // AQUÍ ESTÁ EL CAMBIO CRÍTICO: Agregamos 'email'
                val userData = user?.let {
                    UserData(
                        userId = it.uid,
                        userName = it.displayName,
                        email = it.email, // <--- ¡VINCULACIÓN CON LA WEB!
                        profilePictureUrl = it.photoUrl?.toString()
                    )
                }
                SignInResult(data = userData, errorMessage = null)
            } else {
                SignInResult(data = null, errorMessage = "Error: Tipo de credencial inesperado")
            }
        } catch (e: NoCredentialException) {
            Log.e(TAG, "No se encontraron credenciales: ${e.message}")
            SignInResult(data = null, errorMessage = "No se encontraron cuentas de Google.")
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Error de CredentialManager: ${e.message}")
            SignInResult(data = null, errorMessage = "Error de conexión con Google: ${e.message}")
        } catch (e: Exception) {
            e.printStackTrace()
            if (e is CancellationException) throw e
            SignInResult(data = null, errorMessage = e.message)
        }
    }

    suspend fun signOut() {
        try {
            auth.signOut()
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getSignedInUser(): UserData? {
        val currentUser = auth.currentUser
        // AQUÍ TAMBIÉN AGREGAMOS 'email'
        return currentUser?.let {
            UserData(
                userId = it.uid,
                userName = it.displayName,
                email = it.email, // <--- ¡VINCULACIÓN CON LA WEB!
                profilePictureUrl = it.photoUrl?.toString()
            )
        }
    }
}

data class SignInResult(
    val data: UserData?,
    val errorMessage: String?
)