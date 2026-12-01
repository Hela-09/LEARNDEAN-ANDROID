package com.example.data.auth

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

object AuthValidators {

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val e164PhoneRegex = Regex("^\\+[1-9]\\d{7,14}$")

    fun validateFullName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Please enter your full name."
            trimmed.length < 2 -> "Full name must be at least 2 characters."
            trimmed.length > 80 -> "Full name must be 80 characters or fewer."
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Please enter your email address."
            trimmed.length > 160 -> "Email address is too long."
            !emailRegex.matches(trimmed) -> "Please enter a valid email address."
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Please enter a password."
            password.length < 8 -> "Password must be at least 8 characters."
            !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
                "Password must include at least one letter and one number."
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Please confirm your password."
            password != confirmPassword -> "Passwords do not match."
            else -> null
        }
    }

    /**
     * Normalizes common Nigerian 11-digit local numbers (e.g. 08012345678 -> +2348012345678)
     * while preserving explicit E.164 international numbers (+...).
     */
    fun normalizePhoneNumber(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[\\s\\-()]"), "")
        return when {
            cleaned.startsWith("+") -> cleaned
            cleaned.startsWith("0") && cleaned.length == 11 && cleaned.all { it.isDigit() } ->
                "+234${cleaned.drop(1)}"
            else -> cleaned
        }
    }

    fun validatePhoneNumber(raw: String): String? {
        val normalized = normalizePhoneNumber(raw)
        return when {
            normalized.isEmpty() -> "Please enter your phone number."
            !e164PhoneRegex.matches(normalized) ->
                "Enter a valid phone number with country code (e.g. +2348012345678 or 08012345678)."
            else -> null
        }
    }

    fun mapAuthError(throwable: Throwable): String {
        return when (throwable) {
            is FirebaseNetworkException ->
                "Network error. Please check your internet connection and try again."
            is FirebaseTooManyRequestsException ->
                "Too many attempts in a short time. Please wait a bit before trying again."
            is FirebaseAuthRecentLoginRequiredException ->
                "For your security, please reauthenticate before completing this action."
            is FirebaseAuthWeakPasswordException ->
                throwable.reason ?: "Password is too weak. Use at least 8 characters with letters and numbers."
            is FirebaseAuthUserCollisionException ->
                "An account with these credentials already exists. Sign in with your existing method and link accounts inside Account Settings."
            is FirebaseAuthInvalidUserException -> {
                when (throwable.errorCode) {
                    "ERROR_USER_DISABLED" ->
                        "This LearnDean account has been disabled. Contact support if you need assistance."
                    "ERROR_USER_NOT_FOUND" ->
                        "No LearnDean account matches this email address."
                    else ->
                        "Your account session is no longer valid. Please sign in again."
                }
            }
            is FirebaseAuthInvalidCredentialsException -> {
                when (throwable.errorCode) {
                    "ERROR_INVALID_EMAIL" -> "Please enter a valid email address."
                    "ERROR_INVALID_VERIFICATION_CODE" -> "Invalid verification code. Please check the SMS code and try again."
                    "ERROR_SESSION_EXPIRED" -> "The verification code has expired. Request a new code."
                    else -> "Incorrect email or password. Check your details and try again."
                }
            }
            is FirebaseAuthException -> {
                when (throwable.errorCode) {
                    "ERROR_OPERATION_NOT_ALLOWED" ->
                        "This sign-in provider is not yet enabled in Firebase Authentication for this project."
                    "ERROR_EMAIL_ALREADY_IN_USE" ->
                        "This email address is already registered. Try signing in or resetting your password."
                    "ERROR_CREDENTIAL_ALREADY_IN_USE" ->
                        "This sign-in method is already linked to a different LearnDean account."
                    "ERROR_USER_DISABLED" ->
                        "This LearnDean account has been disabled."
                    else ->
                        throwable.localizedMessage ?: "Authentication failed. Please try again."
                }
            }
            else -> throwable.localizedMessage ?: "Authentication failed. Please try again."
        }
    }
}
