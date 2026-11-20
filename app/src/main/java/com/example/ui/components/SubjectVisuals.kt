package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.model.SubjectCategory
import com.example.ui.theme.LocalSmartLifeColors

fun iconForSubject(category: SubjectCategory): ImageVector = when (category) {
    SubjectCategory.PROGRAMMING -> Icons.Filled.Code
    SubjectCategory.AI -> Icons.Filled.AutoAwesome
    SubjectCategory.COMPUTERS -> Icons.Filled.Computer
    SubjectCategory.MATHEMATICS -> Icons.Filled.Calculate
    SubjectCategory.SCIENCE -> Icons.Filled.Science
    SubjectCategory.ENGLISH -> Icons.AutoMirrored.Filled.MenuBook
    SubjectCategory.INDIAN_LANGUAGES -> Icons.Filled.Translate
    SubjectCategory.HISTORY -> Icons.Filled.HistoryEdu
    SubjectCategory.GEOGRAPHY -> Icons.Filled.Public
    SubjectCategory.BUSINESS -> Icons.Filled.Storefront
    SubjectCategory.CAREER_DEVELOPMENT -> Icons.AutoMirrored.Filled.TrendingUp
    SubjectCategory.FINANCE_EDUCATION -> Icons.Filled.AccountBalance
    SubjectCategory.HEALTH_EDUCATION -> Icons.Filled.Favorite
    SubjectCategory.COOKING -> Icons.Filled.Restaurant
    SubjectCategory.CREATIVITY -> Icons.Filled.Brush
    SubjectCategory.EVERYDAY_LIFE_SKILLS -> Icons.Filled.Handyman
}

data class SubjectPalette(
    val container: Color,
    val content: Color
)

@Composable
fun paletteForSubject(accentIndex: Int): SubjectPalette {
    val scheme = MaterialTheme.colorScheme
    val semantic = LocalSmartLifeColors.current
    return when (accentIndex % 4) {
        0 -> SubjectPalette(scheme.primaryContainer, scheme.onPrimaryContainer)
        1 -> SubjectPalette(scheme.secondaryContainer, scheme.onSecondaryContainer)
        2 -> SubjectPalette(scheme.tertiaryContainer, scheme.onTertiaryContainer)
        else -> SubjectPalette(semantic.successContainer, semantic.onSuccessContainer)
    }
}
