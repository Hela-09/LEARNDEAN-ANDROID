package com.example.ui.viewmodel

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.auth.AuthValidators
import com.example.data.auth.LearnDeanAuthService
import com.example.data.auth.linkedProviderIds
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.repository.LearnDeanFirestoreRepository
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AuthScreenMode {
    SIGN_IN,
    REGISTER,
    FORGOT_PASSWORD,
    PHONE_SIGN_IN
}

data class AuthUiState(
    val mode: AuthScreenMode = AuthScreenMode.SIGN_IN,
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val acceptedTerms: Boolean = false,
    val phoneNumber: String = "",
    val smsCode: String = "",
    val verificationId: String? = null,
    val resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class AuthViewModel(
    private val authService: LearnDeanAuthService,
    private val firestoreRepo: LearnDeanFirestoreRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun switchMode(mode: AuthScreenMode) {
        _uiState.value = _uiState.value.copy(
            mode = mode,
            errorMessage = null,
            infoMessage = null
        )
    }

    fun updateFullName(value: String) {
        _uiState.value = _uiState.value.copy(fullName = value, errorMessage = null)
    }

    fun updateEmail(value: String) {
        _uiState.value = _uiState.value.copy(email = value, errorMessage = null)
    }

    fun updatePassword(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = null)
    }

    fun updateConfirmPassword(value: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = value, errorMessage = null)
    }

    fun updateAcceptedTerms(accepted: Boolean) {
        _uiState.value = _uiState.value.copy(acceptedTerms = accepted, errorMessage = null)
    }

    fun updatePhoneNumber(value: String) {
        _uiState.value = _uiState.value.copy(phoneNumber = value, errorMessage = null)
    }

    fun updateSmsCode(value: String) {
        _uiState.value = _uiState.value.copy(smsCode = value, errorMessage = null)
    }

    fun registerWithEmail(onSuccess: () -> Unit) {
        val current = _uiState.value
        if (current.isLoading) return

        val nameErr = AuthValidators.validateFullName(current.fullName)
        val emailErr = AuthValidators.validateEmail(current.email)
        val passErr = AuthValidators.validatePassword(current.password)
        val confirmErr = AuthValidators.validateConfirmPassword(current.password, current.confirmPassword)

        val validationError = when {
            nameErr != null -> nameErr
            emailErr != null -> emailErr
            passErr != null -> passErr
            confirmErr != null -> confirmErr
            !current.acceptedTerms -> "Please accept the LearnDean Terms of Service and Privacy Policy to continue."
            else -> null
        }

        if (validationError != null) {
            _uiState.value = current.copy(errorMessage = validationError)
            return
        }

        _uiState.value = current.copy(isLoading = true, errorMessage = null, infoMessage = null)
        viewModelScope.launch {
            val res = authService.registerWithEmail(
                fullName = current.fullName,
                email = current.email,
                password = current.password
            )
            res.onSuccess { user ->
                firestoreRepo.ensureUserProfile(
                    displayName = current.fullName.trim(),
                    email = user.email ?: current.email.trim(),
                    photoUrl = user.photoUrl?.toString(),
                    phoneNumber = user.phoneNumber,
                    authProviders = user.linkedProviderIds(),
                    acceptedTerms = true
                )
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    password = "",
                    confirmPassword = "",
                    infoMessage = "Account created! A verification email was sent to ${user.email ?: current.email}."
                )
                onSuccess()
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.localizedMessage ?: "Registration failed."
                )
            }
        }
    }

    fun signInWithEmail(onSuccess: () -> Unit) {
        val current = _uiState.value
        if (current.isLoading) return

        val emailErr = AuthValidators.validateEmail(current.email)
        if (emailErr != null) {
            _uiState.value = current.copy(errorMessage = emailErr)
            return
        }
        if (current.password.isBlank()) {
            _uiState.value = current.copy(errorMessage = "Please enter your password.")
            return
        }

        _uiState.value = current.copy(isLoading = true, errorMessage = null, infoMessage = null)
        viewModelScope.launch {
            val res = authService.signInWithEmail(current.email, current.password)
            res.onSuccess {
                _uiState.value = _uiState.value.copy(isLoading = false, password = "")
                onSuccess()
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.localizedMessage ?: "Sign in failed."
                )
            }
        }
    }

    fun signInWithGoogle(
        context: Context,
        credentialManager: CredentialManager,
        onSuccess: () -> Unit
    ) {
        if (_uiState.value.isLoading) return
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                _uiState.value = _uiState.value.copy(isLoading = false)
                onSuccess()
            },
            onAuthError = { msg ->
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = msg)
            },
            scope = viewModelScope,
            onAuthCancelled = {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        )
    }

    fun sendPasswordReset() {
        val current = _uiState.value
        if (current.isLoading) return
        val emailErr = AuthValidators.validateEmail(current.email)
        if (emailErr != null) {
            _uiState.value = current.copy(errorMessage = emailErr)
            return
        }
        _uiState.value = current.copy(isLoading = true, errorMessage = null, infoMessage = null)
        viewModelScope.launch {
            val res = authService.sendPasswordReset(current.email)
            res.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    infoMessage = "Password reset link sent to ${current.email.trim()}. Check your inbox and spam folder."
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.localizedMessage ?: "Unable to send reset email."
                )
            }
        }
    }

    fun sendPhoneOtp(activity: Activity) {
        val current = _uiState.value
        if (current.isLoading) return
        val phoneErr = AuthValidators.validatePhoneNumber(current.phoneNumber)
        if (phoneErr != null) {
            _uiState.value = current.copy(errorMessage = phoneErr)
            return
        }
        _uiState.value = current.copy(isLoading = true, errorMessage = null, infoMessage = null)
        authService.startPhoneVerification(
            activity = activity,
            rawPhoneNumber = current.phoneNumber,
            resendToken = current.resendToken,
            onVerificationCompleted = { cred ->
                viewModelScope.launch {
                    val res = authService.signInWithPhoneCredential(cred)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.exceptionOrNull()?.localizedMessage
                    )
                }
            },
            onCodeSent = { verId, token ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    verificationId = verId,
                    resendToken = token,
                    infoMessage = "Verification code sent to ${AuthValidators.normalizePhoneNumber(current.phoneNumber)}."
                )
            },
            onError = { msg ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = msg
                )
            }
        )
    }

    fun verifyPhoneOtp(onSuccess: () -> Unit) {
        val current = _uiState.value
        if (current.isLoading) return
        val verId = current.verificationId
        if (verId.isNullOrBlank()) {
            _uiState.value = current.copy(errorMessage = "Please request an SMS verification code first.")
            return
        }
        if (current.smsCode.trim().length < 4) {
            _uiState.value = current.copy(errorMessage = "Enter the SMS verification code you received.")
            return
        }
        _uiState.value = current.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            val res = authService.signInWithPhoneOtp(verId, current.smsCode)
            res.onSuccess {
                _uiState.value = _uiState.value.copy(isLoading = false, smsCode = "")
                onSuccess()
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.localizedMessage ?: "Verification failed."
                )
            }
        }
    }
}
