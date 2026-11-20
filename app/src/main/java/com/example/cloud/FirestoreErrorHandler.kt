package com.example.cloud

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

object FirestoreErrorHandler {
    private const val TAG = "FirestoreError"

    fun handleFirestoreError(
        error: Exception,
        operationType: OperationType,
        path: String?,
        auth: FirebaseAuth? = null
    ) {
        val currentUser = try {
            auth?.currentUser
        } catch (_: Exception) {
            null
        }
        val payload = JSONObject().apply {
            put("error", error.message ?: error.javaClass.simpleName)
            put("operationType", operationType.name.lowercase())
            put("path", path ?: JSONObject.NULL)
            put(
                "authInfo",
                JSONObject().apply {
                    put("userId", currentUser?.uid ?: JSONObject.NULL)
                    put("email", currentUser?.email ?: JSONObject.NULL)
                    put("emailVerified", currentUser?.isEmailVerified ?: false)
                    put("isAnonymous", currentUser?.isAnonymous ?: false)
                    val providers = currentUser?.providerData?.map { info ->
                        JSONObject().apply {
                            put("providerId", info.providerId)
                            put("displayName", info.displayName ?: JSONObject.NULL)
                            put("email", info.email ?: JSONObject.NULL)
                        }
                    }.orEmpty()
                    put("providerInfo", org.json.JSONArray(providers))
                }
            )
        }
        Log.e(TAG, "Firestore Error: $payload", error)
    }

    fun formatUserFriendlyMessage(error: Throwable?, actionDescription: String): String {
        val firestoreEx = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return when (firestoreEx?.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Firestore permission denied while $actionDescription. Ensure you are signed in to your account and the SMART LIFE Firestore rules are published."
            FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                "Your sign-in session expired while $actionDescription. Please sign in with Google again."
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                "Cloud Firestore is currently unavailable while $actionDescription. Progress remains saved on this device."
            else -> {
                val msg = error?.message?.takeIf { it.isNotBlank() } ?: "Unexpected cloud error"
                "Unable to $actionDescription: $msg"
            }
        }
    }
}
