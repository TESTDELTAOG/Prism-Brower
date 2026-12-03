package com.example.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.model.AuthProviderType
import com.example.model.UserSessionInfo
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "AuthHelper"

sealed interface AuthResult {
    data class Success(val session: UserSessionInfo) : AuthResult
    data object Cancelled : AuthResult
    data class Error(val message: String) : AuthResult
}

object AuthHelper {

    fun authStateFlow(): Flow<UserSessionInfo?> = callbackFlow {
        val auth = FirebaseAuth.getInstance()
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            trySend(user?.toSessionInfo())
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    fun currentSessionOrNull(): UserSessionInfo? {
        return FirebaseAuth.getInstance().currentUser?.toSessionInfo()
    }

    suspend fun signInWithGoogle(context: Context, interactiveButtonClick: Boolean = true): AuthResult {
        val credentialManager = CredentialManager.create(context)
        val webClientId = context.getString(R.string.default_web_client_id)

        return try {
            val request = if (interactiveButtonClick) {
                val googleIdOption = GetSignInWithGoogleOption.Builder(webClientId)
                    .build()
                GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
            } else {
                val autoOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(true)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(true)
                    .build()
                GetCredentialRequest.Builder()
                    .addCredentialOption(autoOption)
                    .build()
            }

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val authResult = FirebaseAuth.getInstance()
                    .signInWithCredential(firebaseCred)
                    .await()
                val user = authResult.user
                    ?: return AuthResult.Error("Google sign-in completed without a user profile.")
                AuthResult.Success(user.toSessionInfo(AuthProviderType.GOOGLE))
            } else {
                AuthResult.Error("Unexpected credential type received from Google Identity.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: GetCredentialCancellationException) {
            AuthResult.Cancelled
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credential found on device", e)
            AuthResult.Error("No Google account found on this device. Add a Google account in Android Settings or switch to Guest Mode.")
        } catch (e: GetCredentialException) {
            Log.e(TAG, "CredentialManager Google sign-in failed", e)
            AuthResult.Error(e.errorMessage?.toString() ?: "Google sign-in failed. Ensure Play Services & SHA-1 match Firebase.")
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Google sign-in failed", e)
            AuthResult.Error(e.localizedMessage ?: "Failed to authenticate with Google.")
        }
    }

    suspend fun signInWithApple(activity: Activity?): AuthResult {
        if (activity == null) {
            return AuthResult.Error("Apple Sign-In requires an active screen context.")
        }
        return try {
            val auth = FirebaseAuth.getInstance()
            val pending = auth.pendingAuthResult
            val result = if (pending != null) {
                pending.await()
            } else {
                val provider = OAuthProvider.newBuilder("apple.com")
                    .setScopes(listOf("email", "name"))
                    .build()
                auth.startActivityForSignInWithProvider(activity, provider).await()
            }
            val user = result.user
                ?: return AuthResult.Error("Apple sign-in completed without a user profile.")
            AuthResult.Success(user.toSessionInfo(AuthProviderType.APPLE))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: ""
            Log.w(TAG, "Apple Sign-In error: $msg", e)
            if (msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ||
                msg.contains("operation is not allowed", ignoreCase = true) ||
                msg.contains("INVALID_IDP", ignoreCase = true)
            ) {
                AuthResult.Error(
                    "Apple Sign-In is not enabled in Firebase Console yet. Enable Apple under Authentication → Sign-in method with your Services ID, or continue with Google or Guest Mode."
                )
            } else if (msg.contains("canceled", ignoreCase = true)) {
                AuthResult.Cancelled
            } else {
                AuthResult.Error(msg.ifBlank { "Apple Sign-In could not be completed." })
            }
        }
    }

    suspend fun signOut(context: Context, onDetachListeners: suspend () -> Unit) {
        withContext(NonCancellable) {
            try {
                onDetachListeners()
            } catch (e: Exception) {
                Log.w(TAG, "Listener teardown warning during sign-out", e)
            }
            try {
                FirebaseAuth.getInstance().signOut()
            } catch (e: Exception) {
                Log.w(TAG, "Firebase signOut warning", e)
            }
            try {
                CredentialManager.create(context).clearCredentialState(
                    ClearCredentialStateRequest()
                )
            } catch (e: Exception) {
                Log.w(TAG, "CredentialManager clear state warning", e)
            }
        }
    }

    private fun FirebaseUser.toSessionInfo(overrideProvider: AuthProviderType? = null): UserSessionInfo {
        val detectedProvider = overrideProvider ?: when {
            providerData.any { it.providerId == "apple.com" } -> AuthProviderType.APPLE
            else -> AuthProviderType.GOOGLE
        }
        return UserSessionInfo(
            uid = uid,
            displayName = displayName?.takeIf { it.isNotBlank() }
                ?: email?.substringBefore("@")
                ?: "Prism Member",
            email = email,
            provider = detectedProvider
        )
    }
}
