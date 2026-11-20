package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.cloud.CloudSyncStatus
import com.example.cloud.ProfileValidation
import com.example.data.catalog.LearningCatalog
import com.example.model.AudienceGroup
import com.example.model.SkillLevel
import com.example.ui.theme.LocalSmartLifeColors
import com.example.ui.viewmodel.SmartLifeUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    uiState: SmartLifeUiState,
    onNavigateBack: () -> Unit,
    onSignInWithGoogle: (Context) -> Unit,
    onSignOut: (Context) -> Unit,
    onSyncNow: () -> Unit,
    onSaveProfile: (
        displayName: String,
        preferredLevel: SkillLevel,
        audience: AudienceGroup,
        favouriteSubjects: Set<String>,
        parentalConsentConfirmed: Boolean
    ) -> Boolean,
    onOpenLanguageSelector: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onDismissBanners: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = uiState.strings
    val semantic = LocalSmartLifeColors.current

    var draftName by remember(uiState.learnerName) { mutableStateOf(uiState.learnerName) }
    var draftLevel by remember(uiState.preferredLevel) { mutableStateOf(uiState.preferredLevel) }
    var draftAudience by remember(uiState.audience) { mutableStateOf(uiState.audience) }
    var draftFavSubjects by remember(uiState.favouriteSubjects) { mutableStateOf(uiState.favouriteSubjects) }
    var draftParentalConsent by remember(uiState.parentalConsentConfirmed) {
        mutableStateOf(uiState.parentalConsentConfirmed)
    }

    val liveNameError = ProfileValidation.validateDisplayName(draftName)
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.accountErrorMessage, uiState.accountFeedbackMessage) {
        if (uiState.accountErrorMessage != null || uiState.accountFeedbackMessage != null) {
            listState.scrollToItem(0)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = strings.accountTitle) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("auth_back_button")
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
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .testTag("auth_screen_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.accountErrorMessage != null) {
                    item(key = "auth_error_banner") {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_error_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = uiState.accountErrorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onDismissBanners) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }
                }

                if (uiState.accountFeedbackMessage != null) {
                    item(key = "auth_success_banner") {
                        Surface(
                            color = semantic.successContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_success_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = semantic.success
                                )
                                Text(
                                    text = uiState.accountFeedbackMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = semantic.onSuccessContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onDismissBanners) {
                                    Text("OK")
                                }
                            }
                        }
                    }
                }

                // 1. Account Status & Google Sign-In / Guest Mode Card
                item(key = "auth_status_card") {
                    val user = uiState.authUser
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = if (user != null) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (user != null) Icons.Filled.CloudDone else Icons.Filled.AccountCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Column {
                                        Text(
                                            text = if (user != null) {
                                                user.displayName ?: uiState.learnerName
                                            } else {
                                                "Guest Learner"
                                            },
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            text = user?.email ?: "Free courses & lessons saved locally on this device",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    color = if (user != null) semantic.successContainer else MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag(
                                        if (user != null) "auth_signed_in_badge" else "auth_guest_badge"
                                    )
                                ) {
                                    Text(
                                        text = if (user != null) strings.signedInBadge else strings.guestModeBadge,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            if (user != null) {
                                val syncLabel = when (uiState.cloudSyncStatus) {
                                    CloudSyncStatus.SYNCED -> "Cloud Sync active — progress, quizzes, & certificates saved privately."
                                    CloudSyncStatus.SYNCING -> "Syncing your learning progress with Cloud Firestore..."
                                    CloudSyncStatus.ERROR -> "Saved locally — tap Sync Now when online."
                                    CloudSyncStatus.GUEST_LOCAL_ONLY -> "Local mode"
                                }
                                Text(text = syncLabel, style = MaterialTheme.typography.bodyMedium)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onSyncNow,
                                        enabled = !uiState.isAccountBusy,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("auth_sync_now_button")
                                    ) {
                                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Sync Now")
                                    }
                                    Button(
                                        onClick = { onSignOut(context) },
                                        enabled = !uiState.isAccountBusy,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("auth_sign_out_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.signOutLabel)
                                    }
                                }
                            } else {
                                Text(
                                    text = "You can explore every free lesson, quiz, and Academy course in Guest Mode without signing up. Sign in with Google to save and sync your progress across devices.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { onSignInWithGoogle(context) },
                                    enabled = !uiState.isAccountBusy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_google_signin_button")
                                ) {
                                    if (uiState.isAccountBusy) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    } else {
                                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(strings.signInWithGoogleLabel)
                                }
                                OutlinedButton(
                                    onClick = onNavigateBack,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_continue_guest_button")
                                ) {
                                    Icon(Icons.Filled.CloudOff, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Continue in Guest Mode (100% Free)")
                                }
                            }
                        }
                    }
                }

                // 2. Profile Identity & Language Card
                item(key = "auth_profile_identity_card") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Personal Learning Profile",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Only learning preferences are stored — we never ask for home addresses, phone numbers, or passwords in Firestore.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = draftName,
                                onValueChange = { draftName = it },
                                label = { Text("Display Name") },
                                singleLine = true,
                                isError = liveNameError != null,
                                supportingText = {
                                    Text(
                                        text = liveNameError ?: "2–40 characters (used on your dashboard & certificates)"
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_display_name_input")
                            )

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenLanguageSelector)
                                    .testTag("auth_language_button"),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column {
                                            Text(strings.chooseLanguage, style = MaterialTheme.typography.labelLarge)
                                            Text(
                                                "${uiState.language.nativeName} (${uiState.language.englishName})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                                }
                            }
                        }
                    }
                }

                // 2b. Learning Level & Favourite Subjects Card
                item(key = "auth_profile_interests_card") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = strings.learningLevelLabel,
                                style = MaterialTheme.typography.titleSmall
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SkillLevel.entries.forEach { level ->
                                    FilterChip(
                                        selected = draftLevel == level,
                                        onClick = { draftLevel = level },
                                        label = { Text(strings.levelTitle(level)) },
                                        modifier = Modifier.testTag("auth_level_${level.id}")
                                    )
                                }
                            }

                            Text(
                                text = strings.favouriteSubjectsLabel,
                                style = MaterialTheme.typography.titleSmall
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LearningCatalog.subjects.forEach { subject ->
                                    val selected = draftFavSubjects.contains(subject.id)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            draftFavSubjects = if (selected) {
                                                draftFavSubjects - subject.id
                                            } else {
                                                (draftFavSubjects + subject.id).take(16).toSet()
                                            }
                                        },
                                        label = { Text(strings.subjectTitle(subject.category)) },
                                        modifier = Modifier.testTag("auth_fav_subject_${subject.id}")
                                    )
                                }
                            }
                        }
                    }
                }

                // 2c. Age Group, Child Safety & Save Profile Card
                item(key = "auth_profile_safety_save_card") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Text(
                                text = strings.audienceLabel,
                                style = MaterialTheme.typography.titleSmall
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AudienceGroup.entries.forEach { group ->
                                    FilterChip(
                                        selected = draftAudience == group,
                                        onClick = {
                                            draftAudience = group
                                            if (group != AudienceGroup.CHILDREN) {
                                                draftParentalConsent = false
                                            }
                                        },
                                        label = { Text("${strings.audienceTitle(group)} (${group.ageHint})") },
                                        modifier = Modifier.testTag("auth_audience_${group.id}")
                                    )
                                }
                            }

                            if (draftAudience == AudienceGroup.CHILDREN) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { draftParentalConsent = !draftParentalConsent }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Checkbox(
                                            checked = draftParentalConsent,
                                            onCheckedChange = { draftParentalConsent = it },
                                            modifier = Modifier.testTag("auth_parental_consent_checkbox")
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = strings.parentalConsentLabel,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            Text(
                                                text = "We never ask children for home addresses, phone numbers, or birthdates.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    onSaveProfile(
                                        draftName,
                                        draftLevel,
                                        draftAudience,
                                        draftFavSubjects,
                                        draftParentalConsent
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_save_profile_button")
                            ) {
                                Text("Save Profile & Preferences")
                            }
                        }
                    }
                }

                // 3. Firebase Email/Password & Password Reset Setup Notice (Honest Configuration Guide)
                item(key = "auth_email_setup_card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_setup_card"),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "Firebase Authentication Setup Guide",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = "• Provisioned in this project: Google Sign-In (Credential Manager) + Cloud Firestore + Gemini AI Logic.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• Email/Password Sign-Up & Password Reset: Not simulated locally. To enable email/password login and reset emails in production, open Firebase Console → Authentication → Sign-in method, enable Email/Password, and verify Authorized Domains and SHA-1 fingerprints.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 4. Privacy & Safety Policy Link
                item(key = "auth_privacy_policy_button") {
                    OutlinedButton(
                        onClick = onOpenPrivacyPolicy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_privacy_policy_button")
                    ) {
                        Icon(Icons.Filled.PrivacyTip, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.privacyPolicyLabel)
                    }
                }
            }
        }
    }
}
