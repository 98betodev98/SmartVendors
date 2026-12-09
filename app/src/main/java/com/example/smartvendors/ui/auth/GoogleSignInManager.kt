package com.example.smartvendors.ui.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.smartvendors.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption

class GoogleSignInManager(
    private val context: Context
) {

    private val credentialManager =
        CredentialManager.create(context)

    suspend fun getGoogleIdToken(): String {
        try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(
                    context.getString(R.string.default_web_client_id)
                )
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = result.credential

            val googleIdTokenCredential =
                com.google.android.libraries.identity.googleid
                    .GoogleIdTokenCredential
                    .createFrom(credential.data)

            return googleIdTokenCredential.idToken

        } catch (e: androidx.credentials.exceptions.NoCredentialException) {
            throw Exception(
                "Credential Manager no encontró cuentas disponibles: ${e.message}",
                e
            )
        } catch (e: androidx.credentials.exceptions.GetCredentialException) {
            throw Exception(
                "Error de Credential Manager: ${e.type}: ${e.message}",
                e
            )
        }
    }
}