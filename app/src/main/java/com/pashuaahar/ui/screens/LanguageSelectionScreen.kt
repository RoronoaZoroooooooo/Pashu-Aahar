package com.pashuaahar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pashuaahar.R
import com.pashuaahar.utils.LocaleUtils

@Composable
fun LanguageSelectionScreen(
    selectedLanguageCode: String?,
    onLanguageSelected: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(R.string.choose_language),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                stringResource(R.string.choose_language_subtitle),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 22.dp)) {
                LanguageButton(
                    title = stringResource(R.string.english),
                    subtitle = stringResource(R.string.language_native_english),
                    selected = selectedLanguageCode == LocaleUtils.ENGLISH,
                    onClick = { onLanguageSelected(LocaleUtils.ENGLISH) }
                )
                LanguageButton(
                    title = stringResource(R.string.kannada),
                    subtitle = stringResource(R.string.language_native_kannada),
                    selected = selectedLanguageCode == LocaleUtils.KANNADA,
                    onClick = { onLanguageSelected(LocaleUtils.KANNADA) }
                )
            }
        }
    }
}

@Composable
private fun LanguageButton(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = if (selected) {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    } else {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    }
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), colors = colors) {
        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SettingsScreen(
    selectedLanguageCode: String?,
    onLanguageSelected: (String) -> Unit,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(stringResource(R.string.language), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.language_settings_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            LanguageButton(
                title = stringResource(R.string.english),
                subtitle = stringResource(R.string.language_native_english),
                selected = selectedLanguageCode == LocaleUtils.ENGLISH,
                onClick = { onLanguageSelected(LocaleUtils.ENGLISH) }
            )
        }
        item {
            LanguageButton(
                title = stringResource(R.string.kannada),
                subtitle = stringResource(R.string.language_native_kannada),
                selected = selectedLanguageCode == LocaleUtils.KANNADA,
                onClick = { onLanguageSelected(LocaleUtils.KANNADA) }
            )
        }
        item {
            OutlinedButton(onClick = onEditProfile, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Text(stringResource(R.string.edit_profile))
            }
        }
        item {
            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Text(stringResource(R.string.logout))
            }
        }
    }
}
