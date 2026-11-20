package com.example.cloud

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
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface AuthActionResult {
    data class Success(val user: AuthUserSummary) : AuthActionResult
    data object Cancelled : AuthActionResult
    data class Error(val message: String, val requiresRecentLogin: Boolean = false) : AuthActionResult
}

interface AuthGateway {
    val authStateFlow: Flow<AuthUserSummary?>
    fun currentUser(): AuthUserSummary?
    suspend fun attemptAutoSignIn(context: Context): AuthActionResult
    suspend fun signInWithGoogle(activityContext: Context): AuthActionResult
    suspend fun signOut(context: Context, onBeforeSignOut: suspend () -> Unit = {})
    suspend fun deleteAuthUser(
        context: Context,
        onBeforeDelete: suspend (String) -> Result<Unit>
    ): Result<Unit>
}

class FirebaseAuthManager(
    private val appContext: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AuthGateway {

    private fun getFirebaseAuth(): FirebaseAuth? {
        return try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }
            if (FirebaseApp.getApps(appContext).isEmpty()) null else FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseAuth unavailable in this runtime: ${e.message}")
            null
        }
    }

    private fun FirebaseUser.toSummary(): AuthUserSummary = AuthUserSummary(
        uid = uid,
        displayName = displayName?.takeIf { it.isNotBlank() },
        email = email?.takeIf { it.isNotBlank() },
        photoUrl = photoUrl?.toString()
    )

    override val authStateFlow: Flow<AuthUserSummary?> = callbackFlow {
        val auth = getFirebaseAuth()
        if (auth == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        trySend(auth.currentUser?.toSummary())
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toSummary())
        }
        auth.addAuthStateListener(listener)
        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }

    override fun currentUser(): AuthUserSummary? = getFirebaseAuth()?.currentUser?.toSummary()

    private fun resolveWebClientId(context: Context): String? {
        return try {
            context.getString(R.string.default_web_client_id).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun attemptAutoSignIn(context: Context): AuthActionResult {
        val auth = getFirebaseAuth()
            ?: return AuthActionResult.Error("Firebase Authentication is not configured in this build.")
        auth.currentUser?.let { return AuthActionResult.Success(it.toSummary()) }
        val webClientId = resolveWebClientId(context)
            ?: return AuthActionResult.Error("Missing default_web_client_id in google-services.json.")

        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return executeCredentialRequest(context, credentialManager, request, auth)
    }

    override suspend fun signInWithGoogle(activityContext: Context): AuthActionResult {
        val auth = getFirebaseAuth()
            ?: return AuthActionResult.Error("Firebase Authentication is not initialized. Check google-services.json.")
        val webClientId = resolveWebClientId(activityContext)
            ?: return AuthActionResult.Error("Missing Web Client ID (default_web_client_id). Check Firebase configuration.")

        val credentialManager = CredentialManager.create(activityContext)
        val signInOption = GetSignInWithGoogleOption.Builder(webClientId)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        return executeCredentialRequest(activityContext, credentialManager, request, auth)
    }

    private suspend fun executeCredentialRequest(
        context: Context,
        credentialManager: CredentialManager,
        request: GetCredentialRequest,
        auth: FirebaseAuth
    ): AuthActionResult {
        return try {
            val result = credentialManager.getCredential(
                context = context,
                request = request
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val authResult = withContext(ioDispatcher) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                    auth.signInWithCredential(firebaseCredential).await()
                }
                val user = authResult.user
                    ?: return AuthActionResult.Error("Google sign-in completed but no Firebase user was returned.")
                AuthActionResult.Success(user.toSummary())
            } else {
                AuthActionResult.Error("Unsupported credential type returned by Google Identity Services.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "User cancelled Google sign-in", e)
            AuthActionResult.Cancelled
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credentials available on device", e)
            AuthActionResult.Error(
                "No Google account is available on this device yet. Add a Google account in Android Settings to sign in, or continue exploring in Guest Mode."
            )
        } catch (e: GetCredentialException) {
            Log.e(TAG, "CredentialManager error during Google sign-in", e)
            AuthActionResult.Error(e.message ?: "Unable to sign in with Google right now.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase signInWithCredential failed", e)
            AuthActionResult.Error(e.message ?: "Authentication failed. Please try again.")
        }
    }

    override suspend fun signOut(context: Context, onBeforeSignOut: suspend () -> Unit) {
        withContext(NonCancellable) {
            try {
                onBeforeSignOut()
            } catch (e: Exception) {
                Log.w(TAG, "Error during pre-signOut cleanup", e)
            }
            withContext(ioDispatcher) {
                try {
                    CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w(TAG, "Error clearing credential state", e)
                }
                try {
                    getFirebaseAuth()?.signOut()
                } catch (e: Exception) {
                    Log.w(TAG, "Error signing out of FirebaseAuth", e)
                }
            }
        }
    }

    override suspend fun deleteAuthUser(
        context: Context,
        onBeforeDelete: suspend (String) -> Result<Unit>
    ): Result<Unit> {
        val auth = getFirebaseAuth()
            ?: return Result.failure(IllegalStateException("Firebase Authentication is not active."))
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("No signed-in user to delete."))

        return try {
            val cloudCleanup = onBeforeDelete(user.uid)
            if (cloudCleanup.isFailure) {
                return cloudCleanup
            }
            withContext(ioDispatcher) {
                user.delete().await()
            }
            withContext(NonCancellable + ioDispatcher) {
                try {
                    CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                } catch (_: Exception) {
                }
            }
            Result.success(Unit)
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Log.w(TAG, "Recent login required before account deletion", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Account deletion failed", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "Auth"
    }
}
