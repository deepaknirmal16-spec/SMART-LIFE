package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalSmartLifeColors
import com.example.ui.viewmodel.SmartLifeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    uiState: SmartLifeUiState,
    onNavigateBack: () -> Unit,
    onDeleteAccountAndData: (Context) -> Unit,
    onReauthenticateForDelete: (Context) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = uiState.strings
    val semantic = LocalSmartLifeColors.current
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = strings.privacyPolicyLabel) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("privacy_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_navigate_back)
                        )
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
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .testTag("privacy_policy_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    PolicySectionCard(
                        icon = Icons.Filled.Shield,
                        title = "Minimal Data Collection",
                        body = "SMART LIFE only stores your chosen display name, preferred language, learning level, favourite subjects, lesson progress, quiz scores, and earned certificates. We never ask for or store home addresses, phone numbers, birthdates, or passwords in Firestore."
                    )
                }

                item {
                    PolicySectionCard(
                        icon = Icons.Filled.ChildCare,
                        title = "Children & Parental Consent Protections",
                        body = "All educational tracks are ad-free, free of charge, and curated to be age-appropriate. Selecting the Children (Ages 6–12) learning stage requires explicit parent or guardian confirmation before saving a cloud profile."
                    )
                }

                item {
                    PolicySectionCard(
                        icon = Icons.Filled.Lock,
                        title = "Private Account Isolation (Zero-Trust Rules)",
                        body = "Your personal profile and learning history are isolated under your unique Firebase Auth user ID. Firestore security rules block cross-user reads/writes and block unauthenticated access. Guest Mode stores learning progress strictly on your device."
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = semantic.successContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = semantic.success)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "100% Free Education Promise",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = semantic.onSuccessContainer
                                )
                                Text(
                                    text = "No subscriptions, no hidden fees, and no selling of learner data.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantic.onSuccessContainer
                                )
                            }
                        }
                    }
                }

                if (uiState.requiresRecentLoginForDelete) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Recent sign-in required to delete your Firebase Auth account.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Button(onClick = { onReauthenticateForDelete(context) }) {
                                    Text("Re-verify with Google Sign-In")
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Account & Data Deletion",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (uiState.authUser != null) {
                                    "Permanently delete your cloud profile, synced lesson progress, certificates, and Firebase Authentication account, plus clear local data on this device."
                                } else {
                                    "Clear all locally saved guest progress, bookmarks, quiz scores, and profile preferences from this device."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { showDeleteConfirm = true },
                                enabled = !uiState.isAccountBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("privacy_delete_account_button")
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (uiState.authUser != null) {
                                        strings.deleteAccountLabel
                                    } else {
                                        "Delete Local Guest Data"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    if (uiState.authUser != null) "Delete Account & Cloud Data?" else "Delete Local Guest Data?"
                )
            },
            text = {
                Text(
                    if (uiState.authUser != null) {
                        "This permanently removes your SMART LIFE profile, cloud progress, certificates, and Firebase account. This action cannot be undone."
                    } else {
                        "This clears your local lessons, quizzes, certificates, and profile settings from this device."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccountAndData(context)
                    },
                    modifier = Modifier.testTag("privacy_confirm_delete_button")
                ) {
                    Text("Delete Permanently", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun PolicySectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
