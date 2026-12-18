package com.faisal.notes.data.auth

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.faisal.notes.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class GoogleAuthManager(private val context: Context) {
    private val appContext = context.applicationContext
    private val credentialManager by lazy { CredentialManager.create(appContext) }

    val webClientId: String
        get() = resolveWebClientId(appContext)

    val isFirebaseInitialized: Boolean
        get() = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)

    val isConfigured: Boolean
        get() = isFirebaseInitialized && webClientId.isNotBlank()

    private val auth: FirebaseAuth? by lazy {
        if (isFirebaseInitialized) {
            runCatching { FirebaseAuth.getInstance() }.getOrNull()
        } else {
            null
        }
    }

    private val _currentUser = MutableStateFlow<AuthUser?>(auth?.currentUser?.toAuthUser())
    val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _currentUser.value = firebaseAuth.currentUser?.toAuthUser()
    }

    init {
        auth?.addAuthStateListener(authListener)
    }

    fun getCurrentFirebaseUser(): FirebaseUser? = auth?.currentUser

    /**
     * Sign in with Google via Android Credential Manager and authenticate with Firebase Auth.
     * Falls back cleanly if `google-services.json` or Web Client ID has not been configured yet.
     */
    suspend fun signInWithGoogle(activity: Activity): SignInResult {
        val firebaseAuth = auth
            ?: return SignInResult.Error(
                "Cloud sync isn't configured yet. Add your Firebase google-services.json to enable Google Sign-In."
            )
        return authenticateWithGoogle(activity) { credential ->
            val result = firebaseAuth.signInWithCredential(credential).await()
            val user = result.user?.toAuthUser()
                ?: return@authenticateWithGoogle SignInResult.Error("Sign-in completed without a user profile.")
            _currentUser.value = user
            SignInResult.Success(user)
        }
    }

    suspend fun reauthenticateWithGoogle(activity: Activity): SignInResult {
        val firebaseUser = auth?.currentUser
            ?: return SignInResult.Error("Not signed in.")
        return authenticateWithGoogle(activity) { credential ->
            firebaseUser.reauthenticate(credential).await()
            SignInResult.Success(firebaseUser.toAuthUser())
        }
    }

    private suspend fun authenticateWithGoogle(
        activity: Activity,
        authenticate: suspend (AuthCredential) -> SignInResult
    ): SignInResult = withGoogleIdToken(
        clientId = webClientId,
        getCredential = { request ->
            credentialManager.getCredential(context = activity, request = request).credential
        }
    ) { idToken ->
        authenticate(GoogleAuthProvider.getCredential(idToken, null))
    }

    suspend fun signOut() {
        auth?.signOut()
        _currentUser.value = null
        runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
    }

    /**
     * Deletes the authenticated Firebase Auth user (required for Google Play Account Deletion policy).
     */
    suspend fun deleteAuthUser(): DeleteAccountResult {
        val user = auth?.currentUser ?: return DeleteAccountResult.Success
        return try {
            user.delete().await()
            _currentUser.value = null
            runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
            DeleteAccountResult.Success
        } catch (_: FirebaseAuthRecentLoginRequiredException) {
            DeleteAccountResult.RequiresRecentLogin
        } catch (e: Exception) {
            DeleteAccountResult.Error(e.message ?: "Could not delete account.")
        }
    }

    private fun FirebaseUser.toAuthUser() = AuthUser(
        uid = uid,
        email = email,
        displayName = displayName,
        photoUrl = photoUrl?.toString()
    )

    companion object {
        internal fun resolveWebClientId(context: Context): String {
            val fromBuildConfig = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
            if (fromBuildConfig.isNotBlank()) return fromBuildConfig
            val resId = context.resources.getIdentifier(
                "default_web_client_id",
                "string",
                context.packageName
            )
            return if (resId != 0) context.getString(resId).trim() else ""
        }

        @Volatile
        private var INSTANCE: GoogleAuthManager? = null

        fun getInstance(context: Context): GoogleAuthManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: GoogleAuthManager(context).also { INSTANCE = it }
            }
        }
    }
}
