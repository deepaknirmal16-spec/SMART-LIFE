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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cloud.CloudSyncStatus
import com.example.cloud.ProfileValidation
import com.example.data.catalog.LearningCatalog
import com.example.model.AudienceGroup
import com.example.model.SkillLevel
import com.example.model.ThemeMode
import com.example.ui.theme.LocalSmartLifeColors
import com.example.ui.viewmodel.SmartLifeUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uiState: SmartLifeUiState,
    onLearnerNameSave: (String) -> Unit,
    onOpenLanguageSelector: () -> Unit,
    onSelectPreferredLevel: (SkillLevel) -> Unit,
    onToggleFavouriteSubject: (String) -> Unit,
    onSelectAudience: (AudienceGroup) -> Unit,
    onToggleParentalConsent: (Boolean) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleLargeText: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onOpenAuthScreen: () -> Unit,
    onSignOut: (Context) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onDismissBanners: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = uiState.strings
    val semantic = LocalSmartLifeColors.current
    var draftName by remember(uiState.learnerName) { mutableStateOf(uiState.learnerName) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    val nameValidationError = ProfileValidation.validateDisplayName(draftName)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("profile_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = strings.navProfile,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            if (uiState.accountErrorMessage != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                text = uiState.accountErrorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissBanners) { Text("OK") }
                        }
                    }
                }
            }

            if (uiState.accountFeedbackMessage != null) {
                item {
                    Surface(
                        color = semantic.successContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = semantic.success)
                            Text(
                                text = uiState.accountFeedbackMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.onSuccessContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissBanners) { Text("OK") }
                        }
                    }
                }
            }

            // Account & Cloud Sync Card
            item {
                val user = uiState.authUser
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_account_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (user != null) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                    modifier = Modifier.size(30.dp)
                                )
                                Column {
                                    Text(
                                        text = if (user != null) {
                                            user.displayName ?: uiState.learnerName
                                        } else {
                                            "Guest Mode"
                                        },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = user?.email ?: "Sign in with Google to save progress across devices",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                color = if (user != null) semantic.successContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = when {
                                        user == null -> strings.guestModeBadge
                                        uiState.cloudSyncStatus == CloudSyncStatus.SYNCED -> "Cloud Synced"
                                        uiState.cloudSyncStatus == CloudSyncStatus.SYNCING -> "Syncing..."
                                        else -> strings.signedInBadge
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenAuthScreen,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_open_auth_button")
                            ) {
                                Text(if (user != null) "Manage Account" else "Account & Sign In")
                            }
                            if (user != null) {
                                OutlinedButton(
                                    onClick = { onSignOut(context) },
                                    modifier = Modifier.testTag("profile_sign_out_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.signOutLabel)
                                }
                            }
                        }
                    }
                }
            }

            // Learner Name Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Display Name", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = draftName,
                                onValueChange = { draftName = it },
                                singleLine = true,
                                isError = nameValidationError != null,
                                supportingText = {
                                    if (nameValidationError != null) {
                                        Text(nameValidationError)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_name_input"),
                                placeholder = { Text("Enter your name") }
                            )
                            Button(
                                onClick = { onLearnerNameSave(draftName) },
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .testTag("profile_save_name_button")
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            }

            // Preferred Language
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenLanguageSelector)
                        .testTag("profile_language_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(text = strings.chooseLanguage, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${uiState.language.nativeName} (${uiState.language.englishName})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }

            // Preferred Learning Level
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(text = strings.learningLevelLabel, style = MaterialTheme.typography.titleMedium)
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SkillLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = uiState.preferredLevel == level,
                                    onClick = { onSelectPreferredLevel(level) },
                                    label = { Text(strings.levelTitle(level)) },
                                    modifier = Modifier.testTag("profile_level_${level.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Favourite Subjects
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "${strings.favouriteSubjectsLabel} (${uiState.favouriteSubjects.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LearningCatalog.subjects.forEach { subject ->
                                FilterChip(
                                    selected = uiState.favouriteSubjects.contains(subject.id),
                                    onClick = { onToggleFavouriteSubject(subject.id) },
                                    label = { Text(strings.subjectTitle(subject.category)) },
                                    modifier = Modifier.testTag("profile_fav_subject_${subject.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Audience Age Stage + Parental Consent Guard
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = strings.audienceLabel, style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AudienceGroup.entries.forEach { audience ->
                                FilterChip(
                                    selected = uiState.audience == audience,
                                    onClick = { onSelectAudience(audience) },
                                    label = { Text("${strings.audienceTitle(audience)} (${audience.ageHint})") },
                                    modifier = Modifier.testTag("profile_audience_${audience.id}")
                                )
                            }
                        }
                        if (uiState.audience == AudienceGroup.CHILDREN) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleParentalConsent(!uiState.parentalConsentConfirmed) }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Checkbox(
                                        checked = uiState.parentalConsentConfirmed,
                                        onCheckedChange = onToggleParentalConsent,
                                        modifier = Modifier.testTag("profile_parental_consent_checkbox")
                                    )
                                    Text(
                                        text = strings.parentalConsentLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Theme & Accessibility Font Size
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(text = strings.themeLabel, style = MaterialTheme.typography.titleMedium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = uiState.themeMode == mode,
                                    onClick = { onSelectThemeMode(mode) },
                                    label = {
                                        Text(
                                            when (mode) {
                                                ThemeMode.SYSTEM -> "System"
                                                ThemeMode.LIGHT -> "Light"
                                                ThemeMode.DARK -> "Dark"
                                            }
                                        )
                                    },
                                    modifier = Modifier.testTag("theme_mode_${mode.id}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(text = strings.largeTextLabel, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Comfortable reading size for all ages",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.largeTextEnabled,
                                onCheckedChange = onToggleLargeText,
                                modifier = Modifier.testTag("large_text_switch")
                            )
                        }
                    }
                }
            }

            // Free Forever Mission Card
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
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = semantic.success
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.freeForeverTag,
                                style = MaterialTheme.typography.titleMedium,
                                color = semantic.onSuccessContainer
                            )
                            Text(
                                text = "SMART LIFE has no subscriptions, no paywalls, and no payment gateways. Progress is saved on this device and syncs privately with Cloud Firestore when signed in.",
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.onSuccessContainer
                            )
                        }
                    }
                }
            }

            // Privacy Policy & Account Deletion Button
            item {
                OutlinedButton(
                    onClick = onOpenPrivacyPolicy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_privacy_policy_button")
                ) {
                    Icon(Icons.Filled.PrivacyTip, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.privacyPolicyLabel} & Account Deletion")
                }
            }

            // Reset Local Progress
            item {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_progress_button")
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset Local Learning Progress")
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Local Progress?") },
            text = { Text("This clears completed lessons, quiz scores, and bookmarks saved on this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
