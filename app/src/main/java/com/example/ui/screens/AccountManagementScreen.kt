package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.auth.AuthValidators
import com.example.data.auth.LearnDeanAuthService
import com.example.ui.viewmodel.AccountSecurityState
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountManagementScreen(
    uid: String,
    securityState: AccountSecurityState,
    onBack: () -> Unit,
    onRefreshMetadata: () -> Unit,
    onResendVerification: () -> Unit,
    onChangePassword: (currentPassword: String, newPassword: String, confirmNewPassword: String) -> Unit,
    onRequestEmailChange: (newEmail: String, currentPassword: String?, activity: Activity?, cm: CredentialManager?) -> Unit,
    onLinkGoogle: (Activity, CredentialManager) -> Unit,
    onLinkEmailPassword: (email: String, password: String) -> Unit,
    onLinkPhoneOtp: (verificationId: String, smsCode: String) -> Unit,
    onLinkPhoneCredential: (PhoneAuthCredential) -> Unit,
    onUnlinkProvider: (providerId: String) -> Unit,
    onDeleteAccountWithReauth: (
        currentPassword: String?,
        phoneVerificationId: String?,
        phoneSmsCode: String?,
        activity: Activity?,
        cm: CredentialManager
    ) -> Unit,
    onClearMessages: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val activity = context as? Activity
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val authService = remember { LearnDeanAuthService() }

    LaunchedEffect(Unit) {
        onRefreshMetadata()
    }

    val hasPassword = securityState.linkedProviders.contains(EmailAuthProvider.PROVIDER_ID)
    val hasGoogle = securityState.linkedProviders.contains(GoogleAuthProvider.PROVIDER_ID)
    val hasPhone = securityState.linkedProviders.contains(PhoneAuthProvider.PROVIDER_ID)

    // Password change state
    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmNewPass by remember { mutableStateOf("") }
    var showChangePasswordFields by remember { mutableStateOf(false) }

    // Email change state
    var newEmailInput by remember { mutableStateOf("") }
    var emailChangeCurrentPass by remember { mutableStateOf("") }
    var showEmailChangePass by remember { mutableStateOf(false) }

    // Link email/password state
    var linkEmailInput by remember { mutableStateOf(securityState.email.orEmpty()) }
    var linkPasswordInput by remember { mutableStateOf("") }
    var showLinkPasswordFields by remember { mutableStateOf(false) }
    var showLinkPassPlain by remember { mutableStateOf(false) }

    // Link phone state
    var phoneInput by remember { mutableStateOf("") }
    var phoneVerId by remember { mutableStateOf<String?>(null) }
    var phoneCode by remember { mutableStateOf("") }
    var phoneLocalError by remember { mutableStateOf<String?>(null) }
    var phoneLocalInfo by remember { mutableStateOf<String?>(null) }

    // Account deletion confirmation state
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteReauthPassword by remember { mutableStateOf("") }
    var showDeleteReauthPass by remember { mutableStateOf(false) }
    var deletePhoneVerId by remember { mutableStateOf<String?>(null) }
    var deletePhoneCode by remember { mutableStateOf("") }
    var deletePhoneInfo by remember { mutableStateOf<String?>(null) }
    var deletePhoneError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account & Security") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Status / Feedback Banners
                if (securityState.errorMessage != null || securityState.successMessage != null) {
                    item {
                        val isError = securityState.errorMessage != null
                        Surface(
                            color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = securityState.errorMessage ?: securityState.successMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onClearMessages) { Text("Dismiss") }
                            }
                        }
                    }
                }

                // Account Identity & Email Verification
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("LearnDean Account Identity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Email: ${securityState.email ?: "Not set"}", style = MaterialTheme.typography.bodyMedium)
                            Text("Phone: ${securityState.phoneNumber ?: "Not linked"}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Firebase UID: ${uid.take(12)}… (shared across Web & Android)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AssistChip(
                                    onClick = onRefreshMetadata,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (securityState.emailVerified) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = {
                                        Text(if (securityState.emailVerified) "Email Verified" else "Email Unverified")
                                    }
                                )
                                if (!securityState.emailVerified && !securityState.email.isNullOrBlank()) {
                                    OutlinedButton(
                                        onClick = onResendVerification,
                                        enabled = !securityState.isBusy
                                    ) {
                                        Text("Resend Verification")
                                    }
                                }
                            }
                        }
                    }
                }

                // Linked Sign-In Providers (One UID, Multiple Methods)
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Linked Sign-In Methods", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Link multiple providers to your single LearnDean UID without creating separate accounts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Google Provider Row
                            ProviderRow(
                                label = "Google Account",
                                isLinked = hasGoogle,
                                canUnlink = hasGoogle && securityState.linkedProviders.size > 1,
                                isBusy = securityState.isBusy,
                                onLink = {
                                    if (activity != null) {
                                        onLinkGoogle(activity, credentialManager)
                                    }
                                },
                                onUnlink = { onUnlinkProvider(GoogleAuthProvider.PROVIDER_ID) }
                            )

                            // Email/Password Provider Row
                            ProviderRow(
                                label = "Email & Password",
                                isLinked = hasPassword,
                                canUnlink = hasPassword && securityState.linkedProviders.size > 1,
                                isBusy = securityState.isBusy,
                                onLink = { showLinkPasswordFields = !showLinkPasswordFields },
                                onUnlink = { onUnlinkProvider(EmailAuthProvider.PROVIDER_ID) }
                            )

                            if (!hasPassword && showLinkPasswordFields) {
                                OutlinedTextField(
                                    value = linkEmailInput,
                                    onValueChange = { linkEmailInput = it },
                                    label = { Text("Email for Password Sign-In") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = linkPasswordInput,
                                    onValueChange = { linkPasswordInput = it },
                                    label = { Text("Create Password (8+ chars, letters & numbers)") },
                                    trailingIcon = {
                                        IconButton(onClick = { showLinkPassPlain = !showLinkPassPlain }) {
                                            Icon(
                                                if (showLinkPassPlain) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (showLinkPassPlain) "Hide password" else "Show password"
                                            )
                                        }
                                    },
                                    visualTransformation = if (showLinkPassPlain) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { onLinkEmailPassword(linkEmailInput, linkPasswordInput) },
                                    enabled = !securityState.isBusy,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Link Email & Password")
                                }
                            }

                            // Phone OTP Provider Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Phone OTP", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = if (hasPhone) securityState.phoneNumber ?: "Linked" else "Not linked",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (hasPhone && securityState.linkedProviders.size > 1) {
                                    TextButton(
                                        onClick = { onUnlinkProvider(PhoneAuthProvider.PROVIDER_ID) },
                                        enabled = !securityState.isBusy
                                    ) {
                                        Text("Unlink")
                                    }
                                }
                            }

                            if (!hasPhone) {
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = {
                                        phoneInput = it
                                        phoneLocalError = null
                                    },
                                    label = { Text("Link Phone (+234... or 080...)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                phoneLocalError?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                }
                                phoneLocalInfo?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val err = AuthValidators.validatePhoneNumber(phoneInput)
                                        if (err != null) {
                                            phoneLocalError = err
                                        } else if (activity != null) {
                                            phoneLocalError = null
                                            authService.startPhoneVerification(
                                                activity = activity,
                                                rawPhoneNumber = phoneInput,
                                                onVerificationCompleted = { cred ->
                                                    phoneLocalInfo = "Phone verified automatically. Linking…"
                                                    onLinkPhoneCredential(cred)
                                                },
                                                onCodeSent = { verId, _ ->
                                                    phoneVerId = verId
                                                    phoneLocalInfo = "SMS verification code sent."
                                                },
                                                onError = { msg -> phoneLocalError = msg }
                                            )
                                        }
                                    },
                                    enabled = !securityState.isBusy && activity != null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Send OTP to Link Phone")
                                }
                                if (phoneVerId != null) {
                                    OutlinedTextField(
                                        value = phoneCode,
                                        onValueChange = { phoneCode = it },
                                        label = { Text("Enter SMS Code") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = { onLinkPhoneOtp(phoneVerId!!, phoneCode) },
                                        enabled = !securityState.isBusy && phoneCode.isNotBlank(),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Confirm & Link Phone")
                                    }
                                }
                            }
                        }
                    }
                }

                // Change Password (when password provider is linked)
                if (hasPassword) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Change Password", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = currentPass,
                                    onValueChange = { currentPass = it },
                                    label = { Text("Current Password") },
                                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                                    trailingIcon = {
                                        IconButton(onClick = { showChangePasswordFields = !showChangePasswordFields }) {
                                            Icon(
                                                if (showChangePasswordFields) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = "Toggle password visibility"
                                            )
                                        }
                                    },
                                    visualTransformation = if (showChangePasswordFields) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = newPass,
                                    onValueChange = { newPass = it },
                                    label = { Text("New Password") },
                                    visualTransformation = if (showChangePasswordFields) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = confirmNewPass,
                                    onValueChange = { confirmNewPass = it },
                                    label = { Text("Confirm New Password") },
                                    visualTransformation = if (showChangePasswordFields) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        onChangePassword(currentPass, newPass, confirmNewPass)
                                        currentPass = ""
                                        newPass = ""
                                        confirmNewPass = ""
                                    },
                                    enabled = !securityState.isBusy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("account_change_password_button")
                                ) {
                                    Text("Update Password")
                                }
                            }
                        }
                    }
                }

                // Change Email with Required Reauthentication
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Change Email Address", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Requires recent authentication. We'll send a verification link to your new email before switching.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = newEmailInput,
                                onValueChange = { newEmailInput = it },
                                label = { Text("New Email Address") },
                                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (hasPassword) {
                                OutlinedTextField(
                                    value = emailChangeCurrentPass,
                                    onValueChange = { emailChangeCurrentPass = it },
                                    label = { Text("Current Password (to reauthenticate)") },
                                    trailingIcon = {
                                        IconButton(onClick = { showEmailChangePass = !showEmailChangePass }) {
                                            Icon(
                                                if (showEmailChangePass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (showEmailChangePass) "Hide password" else "Show password"
                                            )
                                        }
                                    },
                                    visualTransformation = if (showEmailChangePass) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Button(
                                onClick = {
                                    onRequestEmailChange(
                                        newEmailInput,
                                        emailChangeCurrentPass.takeIf { it.isNotBlank() },
                                        activity,
                                        credentialManager
                                    )
                                },
                                enabled = !securityState.isBusy && newEmailInput.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("account_change_email_button")
                            ) {
                                Text("Verify & Update Email")
                            }
                        }
                    }
                }

                // Danger Zone: Account Deletion with Reauthentication & Data Purge
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Delete LearnDean Account",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "Permanently deletes your LearnDean profile, bookmarks, flashcards, practice history, classroom sessions, and uploaded notes. This cannot be undone.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(
                                onClick = { showDeleteDialog = true },
                                enabled = !securityState.isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("account_delete_button")
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Delete Account & Data")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirm Permanent Account Deletion") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when {
                            hasPassword -> "Enter your password to reauthenticate and permanently delete your LearnDean account and all personal study records."
                            hasGoogle -> "You will be prompted to confirm with your linked Google account before your profile and all study records are permanently deleted."
                            hasPhone -> "Verify a confirmation SMS OTP sent to ${securityState.phoneNumber ?: "your phone"} before deleting your account."
                            else -> "Reauthenticate to permanently delete your LearnDean account."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (hasPassword) {
                        OutlinedTextField(
                            value = deleteReauthPassword,
                            onValueChange = { deleteReauthPassword = it },
                            label = { Text("Current Password") },
                            trailingIcon = {
                                IconButton(onClick = { showDeleteReauthPass = !showDeleteReauthPass }) {
                                    Icon(
                                        if (showDeleteReauthPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showDeleteReauthPass) "Hide password" else "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (showDeleteReauthPass) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (!hasGoogle && hasPhone && !securityState.phoneNumber.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = {
                                if (activity != null) {
                                    deletePhoneError = null
                                    authService.startPhoneVerification(
                                        activity = activity,
                                        rawPhoneNumber = securityState.phoneNumber,
                                        onVerificationCompleted = { _ ->
                                            deletePhoneInfo = "Phone verified. Tap Permanently Delete if prompted or request SMS code."
                                        },
                                        onCodeSent = { verId, _ ->
                                            deletePhoneVerId = verId
                                            deletePhoneInfo = "Verification SMS sent to ${securityState.phoneNumber}."
                                        },
                                        onError = { err -> deletePhoneError = err }
                                    )
                                }
                            },
                            enabled = activity != null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (deletePhoneVerId == null) "Send Confirmation SMS Code" else "Resend SMS Code")
                        }
                        deletePhoneError?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        deletePhoneInfo?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        if (deletePhoneVerId != null) {
                            OutlinedTextField(
                                value = deletePhoneCode,
                                onValueChange = { deletePhoneCode = it },
                                label = { Text("6-Digit SMS Code") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAccountWithReauth(
                            deleteReauthPassword.takeIf { it.isNotBlank() },
                            deletePhoneVerId,
                            deletePhoneCode.takeIf { it.isNotBlank() },
                            activity,
                            credentialManager
                        )
                    },
                    enabled = when {
                        hasPassword -> deleteReauthPassword.isNotBlank()
                        hasGoogle -> true
                        hasPhone -> !deletePhoneVerId.isNullOrBlank() && deletePhoneCode.isNotBlank()
                        else -> false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Permanently Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProviderRow(
    label: String,
    isLinked: Boolean,
    canUnlink: Boolean,
    isBusy: Boolean,
    onLink: () -> Unit,
    onUnlink: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isLinked) Icons.Filled.CheckCircle else Icons.Filled.Link,
                contentDescription = null,
                tint = if (isLinked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (isLinked) "Linked to this account" else "Not linked",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (!isLinked) {
            OutlinedButton(onClick = onLink, enabled = !isBusy) {
                Text("Link")
            }
        } else if (canUnlink) {
            TextButton(onClick = onUnlink, enabled = !isBusy) {
                Text("Unlink")
            }
        }
    }
}
