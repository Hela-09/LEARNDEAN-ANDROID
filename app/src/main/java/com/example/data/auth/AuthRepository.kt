package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

private const val AUTH_TAG = "Auth"

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun FirebaseUser.linkedProviderIds(): List<String> =
    providerData.mapNotNull { it.providerId.takeIf { id -> id != "firebase" } }.distinct()

fun FirebaseUser.requiresEmailVerification(): Boolean {
    val providers = linkedProviderIds()
    return providers.contains(EmailAuthProvider.PROVIDER_ID) &&
        !providers.contains(GoogleAuthProvider.PROVIDER_ID) &&
        !providers.contains(PhoneAuthProvider.PROVIDER_ID) &&
        !isEmailVerified
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found.")
        return
    }
    val activity = context as? Activity
    if (activity == null) {
        onAuthError("Unable to start Google Sign-In without an Activity context.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned by Google Sign-In.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(AuthValidators.mapAuthError(e))
        }
    }
}

fun signOutLearner(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

class LearnDeanAuthService(
    private val auth: FirebaseAuth = Firebase.auth
) {

    suspend fun registerWithEmail(
        fullName: String,
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: return Result.failure(IllegalStateException("Account creation failed."))
            runCatching {
                user.updateProfile(
                    userProfileChangeRequest {
                        displayName = fullName.trim().take(80)
                    }
                ).await()
            }
            runCatching {
                user.sendEmailVerification().await()
            }
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Registration failed", e)
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun signInWithEmail(
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: return Result.failure(IllegalStateException("Sign-in failed."))
            runCatching { user.reload().await() }
            Result.success(auth.currentUser ?: user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Email sign-in failed", e)
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Password reset failed", e)
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun resendVerificationEmail(): Result<Unit> {
        return try {
            val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
            user.reload().await()
            if (user.isEmailVerified) {
                return Result.success(Unit)
            }
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Resend verification failed", e)
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun reloadCurrentUser(): Result<FirebaseUser?> {
        return try {
            val user = auth.currentUser
            if (user != null) {
                user.reload().await()
            }
            Result.success(auth.currentUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    fun startPhoneVerification(
        activity: Activity,
        rawPhoneNumber: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit,
        onCodeSent: (String, PhoneAuthProvider.ForceResendingToken) -> Unit,
        onError: (String) -> Unit
    ) {
        val normalized = AuthValidators.normalizePhoneNumber(rawPhoneNumber)
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                onVerificationCompleted(credential)
            }

            override fun onVerificationFailed(exception: FirebaseException) {
                Log.e(AUTH_TAG, "Phone verification failed", exception)
                onError(AuthValidators.mapAuthError(exception))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId, token)
            }
        }
        val builder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(normalized)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    suspend fun signInWithPhoneOtp(verificationId: String, smsCode: String): Result<FirebaseUser> {
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, smsCode.trim())
            signInWithPhoneCredential(credential)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun signInWithPhoneCredential(credential: PhoneAuthCredential): Result<FirebaseUser> {
        return try {
            val res = auth.signInWithCredential(credential).await()
            val user = res.user ?: return Result.failure(IllegalStateException("Phone sign-in failed."))
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Phone sign-in failed", e)
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun getGoogleAuthCredential(
        activity: Activity,
        credentialManager: CredentialManager
    ): Result<AuthCredential> {
        return try {
            val clientId = activity.getString(R.string.default_web_client_id)
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Result.success(GoogleAuthProvider.getCredential(token, null))
            } else {
                Result.failure(IllegalStateException("Unexpected Google credential type."))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(CancellationException("Google verification cancelled.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun linkGoogleProvider(
        activity: Activity,
        credentialManager: CredentialManager
    ): Result<FirebaseUser> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        val credResult = getGoogleAuthCredential(activity, credentialManager)
        val credential = credResult.getOrElse { return Result.failure(it) }
        return try {
            val linked = user.linkWithCredential(credential).await()
            Result.success(linked.user ?: user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Linking Google provider failed", e)
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun linkEmailPasswordProvider(
        email: String,
        password: String
    ): Result<FirebaseUser> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        return try {
            val credential = EmailAuthProvider.getCredential(email.trim(), password)
            val linked = user.linkWithCredential(credential).await()
            val updated = linked.user ?: user
            if (!updated.isEmailVerified) {
                runCatching { updated.sendEmailVerification().await() }
            }
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Linking email/password failed", e)
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun linkPhoneProvider(verificationId: String, smsCode: String): Result<FirebaseUser> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, smsCode.trim())
            val linked = user.linkWithCredential(credential).await()
            Result.success(linked.user ?: user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Linking phone failed", e)
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun linkPhoneCredential(credential: PhoneAuthCredential): Result<FirebaseUser> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        return try {
            val linked = user.linkWithCredential(credential).await()
            Result.success(linked.user ?: user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun unlinkProvider(providerId: String): Result<FirebaseUser> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        val providers = user.linkedProviderIds()
        if (providers.size <= 1) {
            return Result.failure(
                IllegalStateException("You must keep at least one sign-in method linked to your account.")
            )
        }
        return try {
            val updated = user.unlink(providerId).await()
            Result.success(updated.user ?: user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun reauthenticateWithPassword(currentPassword: String): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        val email = user.email ?: return Result.failure(
            IllegalStateException("No email address associated with this account for password verification.")
        )
        return try {
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun reauthenticateWithGoogle(
        activity: Activity,
        credentialManager: CredentialManager
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        val cred = getGoogleAuthCredential(activity, credentialManager)
            .getOrElse { return Result.failure(it) }
        return try {
            user.reauthenticate(cred).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun reauthenticateWithPhoneOtp(verificationId: String, smsCode: String): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        return try {
            val cred = PhoneAuthProvider.getCredential(verificationId, smsCode.trim())
            user.reauthenticate(cred).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        val reauth = reauthenticateWithPassword(currentPassword)
        if (reauth.isFailure) return reauth
        return try {
            user.updatePassword(newPassword).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun changeEmailWithVerification(
        currentPassword: String?,
        activity: Activity?,
        credentialManager: CredentialManager?,
        newEmail: String
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        if (!currentPassword.isNullOrBlank()) {
            val reauth = reauthenticateWithPassword(currentPassword)
            if (reauth.isFailure) return reauth
        } else if (activity != null && credentialManager != null &&
            user.linkedProviderIds().contains(GoogleAuthProvider.PROVIDER_ID)
        ) {
            val reauth = reauthenticateWithGoogle(activity, credentialManager)
            if (reauth.isFailure) return reauth
        }
        return try {
            user.verifyBeforeUpdateEmail(newEmail.trim()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }

    suspend fun deleteFirebaseAuthUser(credentialManager: CredentialManager): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No signed-in user."))
        return try {
            user.delete().await()
            withContext(NonCancellable) {
                runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
                auth.signOut()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(AuthValidators.mapAuthError(e), e))
        }
    }
}
