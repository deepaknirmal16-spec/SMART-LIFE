package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.certificate.CertificatePdfGenerator
import com.example.ui.components.SampledResourceImage
import com.example.ui.theme.LocalSmartLifeColors
import com.example.ui.viewmodel.SmartLifeUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateScreen(
    courseId: String,
    uiState: SmartLifeUiState,
    onClaimCertificate: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val summary = uiState.academyCoursesWithProgress.firstOrNull { it.course.id == courseId }
    val strings = uiState.strings
    val semantic = LocalSmartLifeColors.current
    val context = LocalContext.current
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(courseId, summary?.isEligibleForCertificate, summary?.certificateRecord) {
        if (summary != null && summary.isEligibleForCertificate && summary.certificateRecord == null) {
            onClaimCertificate(courseId)
        }
    }

    val record = summary?.certificateRecord
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null && record != null) {
            val saved = CertificatePdfGenerator.writeCertificatePdfToUri(context, uri, record)
            statusMessage = if (saved) {
                "PDF certificate saved cleanly to your chosen folder."
            } else {
                "Could not write the PDF file. Please try another location."
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = strings.certificateHeadline, maxLines = 1) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("certificate_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_navigate_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (summary == null) {
                Text(text = strings.noResultsFound, modifier = Modifier.padding(24.dp))
                return@Box
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("certificate_screen_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Always-visible Non-Accredited Distinction Notice
                item {
                    Surface(
                        color = semantic.highlightContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("certificate_non_accredited_notice")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = semantic.onHighlightContainer
                            )
                            Text(
                                text = strings.certificateDisclaimerFull,
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.onHighlightContainer
                            )
                        }
                    }
                }

                if (record == null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LockOpen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "Complete Course to Earn Certificate",
                                    style = MaterialTheme.typography.titleLarge,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "${summary.localizedTitle}: ${summary.completedLessons}/${summary.totalLessons} lessons done • ${summary.passedQuizzes}/${summary.totalLessons} quizzes passed (50%+).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (summary.isEligibleForCertificate) {
                                    Button(onClick = { onClaimCertificate(courseId) }) {
                                        Text(text = "Generate Certificate Now")
                                    }
                                } else {
                                    OutlinedButton(onClick = onNavigateBack) {
                                        Text(text = "Continue Course Lessons")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        val dateText = remember(record.issuedAt) {
                            SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(record.issuedAt))
                        }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("certificate_preview_card"),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SampledResourceImage(
                                    resId = R.drawable.img_academy_seal,
                                    contentDescription = stringResource(id = R.string.cd_academy_seal),
                                    targetWidthDp = 72.dp,
                                    targetHeightDp = 72.dp,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Text(
                                    text = "${strings.appTitle} • ${strings.academyTitle}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = strings.certificateHeadline,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    textAlign = TextAlign.Center
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Text(
                                    text = "Presented to",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = record.learnerName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "for completing self-paced study & assessments in",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = record.courseTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                                Surface(
                                    color = semantic.successContainer,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = semantic.success,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Quiz Avg: ${record.averageScorePercent}% • Issued: $dateText",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = semantic.onSuccessContainer
                                        )
                                    }
                                }
                                Text(
                                    text = "Record ID: ${record.certificateCode}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = strings.certificateDisclaimerShort,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    statusMessage?.let { msg ->
                        item {
                            Surface(
                                color = semantic.successContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("certificate_status_banner")
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = semantic.onSuccessContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    // Download PDF Action
                    item {
                        Button(
                            onClick = {
                                createDocumentLauncher.launch(
                                    CertificatePdfGenerator.suggestedFileName(record)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("certificate_download_button")
                        ) {
                            Icon(imageVector = Icons.Filled.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = strings.downloadCertificatePdf)
                        }
                    }

                    // Share PDF Action
                    item {
                        OutlinedButton(
                            onClick = {
                                val uri = CertificatePdfGenerator.createShareablePdfUri(context, record)
                                if (uri != null) {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        putExtra(Intent.EXTRA_SUBJECT, "${strings.certificateHeadline}: ${record.courseTitle}")
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "I completed ${record.courseTitle} on SMART LIFE (${strings.certificateDisclaimerShort})."
                                        )
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, strings.shareCertificateLabel)
                                    )
                                } else {
                                    statusMessage = "Unable to prepare PDF for sharing."
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("certificate_share_button")
                        ) {
                            Icon(imageVector = Icons.Filled.Share, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = strings.shareCertificateLabel)
                        }
                    }
                }
            }
        }
    }
}
