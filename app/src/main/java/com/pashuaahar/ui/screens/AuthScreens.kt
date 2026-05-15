package com.pashuaahar.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pashuaahar.R
import com.pashuaahar.ui.components.FeatureCard
import com.pashuaahar.utils.LocaleUtils
import com.pashuaahar.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    selectedLanguageCode: String?,
    onLanguageSelected: (String) -> Unit,
    onOtpSent: () -> Unit,
    onGuestLogin: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val message = state.messageRes?.let { stringResource(it) }
    val error = state.errorRes?.let { stringResource(it) } ?: state.errorText

    LaunchedEffect(state.isOtpSent) {
        if (state.isOtpSent) onOtpSent()
    }
    LaunchedEffect(state.isLoggedIn, state.hasProfile) {
        if (state.isLoggedIn && state.hasProfile) onGuestLogin()
    }
    LaunchedEffect(message, error) {
        (message ?: error)?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SnackbarHost(snackbarHostState)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    LanguageToggle(
                        selectedLanguageCode = selectedLanguageCode,
                        onLanguageSelected = onLanguageSelected
                    )
                }
            }
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        Icons.Default.HealthAndSafety,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.login_welcome), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(stringResource(R.string.enter_phone), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = state.phoneNumber,
                            onValueChange = viewModel::updatePhone,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.phone_number)) },
                            leadingIcon = { Text("+91", fontWeight = FontWeight.Bold) },
                            isError = state.phoneErrorRes != null,
                            supportingText = { state.phoneErrorRes?.let { Text(stringResource(it)) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            textStyle = TextStyle(fontSize = 20.sp)
                        )
                        Button(
                            onClick = { context.findActivity()?.let { viewModel.sendOtp(it) } },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            enabled = !state.isLoading
                        ) {
                            if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            else Text(stringResource(R.string.send_otp), fontSize = 18.sp)
                        }
                        androidx.compose.material3.OutlinedButton(
                            onClick = { viewModel.continueAsGuest(selectedLanguageCode ?: LocaleUtils.ENGLISH) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            enabled = !state.isLoading
                        ) {
                            Text(stringResource(R.string.continue_as_guest), fontSize = 18.sp)
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FeatureCard(stringResource(R.string.offline_support), stringResource(R.string.offline_support_desc), Icons.Default.OfflineBolt, onClick = {})
                    FeatureCard(stringResource(R.string.low_feed_cost), stringResource(R.string.low_feed_cost_desc), Icons.Default.Payments, onClick = {})
                    FeatureCard(stringResource(R.string.veterinary_guidance), stringResource(R.string.veterinary_guidance_desc), Icons.Default.HealthAndSafety, onClick = {})
                }
            }
        }
    }
}

@Composable
fun OtpVerificationScreen(
    viewModel: AuthViewModel,
    onVerified: (hasProfile: Boolean) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val message = state.messageRes?.let { stringResource(it) }
    val error = state.errorRes?.let { stringResource(it) } ?: state.errorText

    LaunchedEffect(state.isLoggedIn, state.hasProfile) {
        if (state.isLoggedIn) onVerified(state.hasProfile)
    }
    LaunchedEffect(message, error) {
        (message ?: error)?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SnackbarHost(snackbarHostState)
        Text(stringResource(R.string.otp_verification), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.otp_sent_to, state.fullPhoneNumber), color = MaterialTheme.colorScheme.onSurfaceVariant)
        OtpBoxes(value = state.otp, onValueChange = viewModel::updateOtp, isError = state.otpErrorRes != null)
        state.otpErrorRes?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = viewModel::verifyOtp,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = !state.isLoading
        ) {
            if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            else Text(stringResource(R.string.verify_otp), fontSize = 18.sp)
        }
        Button(
            onClick = { context.findActivity()?.let { viewModel.sendOtp(it, isResend = true) } },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = state.resendSeconds == 0 && !state.isLoading
        ) {
            Text(
                if (state.resendSeconds > 0) stringResource(R.string.resend_in, state.resendSeconds)
                else stringResource(R.string.resend_otp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerProfileSetupScreen(
    viewModel: AuthViewModel,
    onLanguageSelected: (String) -> Unit,
    onComplete: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val message = state.messageRes?.let { stringResource(it) }
    val error = state.errorRes?.let { stringResource(it) } ?: state.errorText

    LaunchedEffect(state.hasProfile) {
        if (state.hasProfile) onComplete()
    }
    LaunchedEffect(message, error) {
        (message ?: error)?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Column(Modifier.fillMaxSize()) {
        SnackbarHost(snackbarHostState)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(stringResource(R.string.farmer_profile_setup), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.profile_setup_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item { StepHeader(step = 1, text = stringResource(R.string.farmer_name)) }
            item {
                OutlinedTextField(
                    value = state.farmerName,
                    onValueChange = viewModel::updateFarmerName,
                    label = { Text(stringResource(R.string.farmer_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    isError = state.profileErrors["name"] != null,
                    supportingText = { state.profileErrors["name"]?.let { Text(stringResource(it)) } },
                    singleLine = true
                )
            }
            item { StepHeader(step = 2, text = stringResource(R.string.village_name)) }
            item {
                OutlinedTextField(
                    value = state.villageName,
                    onValueChange = viewModel::updateVillageName,
                    label = { Text(stringResource(R.string.village_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    isError = state.profileErrors["village"] != null,
                    supportingText = { state.profileErrors["village"]?.let { Text(stringResource(it)) } },
                    singleLine = true
                )
            }
            item { StepHeader(step = 3, text = stringResource(R.string.preferred_language)) }
            item {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = if (state.preferredLanguage == LocaleUtils.KANNADA) stringResource(R.string.kannada) else stringResource(R.string.english),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.preferred_language)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.english)) }, onClick = {
                            viewModel.updatePreferredLanguage(LocaleUtils.ENGLISH)
                            onLanguageSelected(LocaleUtils.ENGLISH)
                            expanded = false
                        })
                        DropdownMenuItem(text = { Text(stringResource(R.string.kannada)) }, onClick = {
                            viewModel.updatePreferredLanguage(LocaleUtils.KANNADA)
                            onLanguageSelected(LocaleUtils.KANNADA)
                            expanded = false
                        })
                    }
                }
            }
            item {
                Button(
                    onClick = viewModel::saveProfile,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    else Text(stringResource(R.string.finish_setup), fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun OtpBoxes(value: String, onValueChange: (String) -> Unit, isError: Boolean) {
    val requester = remember { FocusRequester() }
    LaunchedEffect(Unit) { requester.requestFocus() }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.focusRequester(requester),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(6) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .border(
                                width = 1.5.dp,
                                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(value.getOrNull(index)?.toString().orEmpty(), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    )
}

@Composable
private fun LanguageToggle(selectedLanguageCode: String?, onLanguageSelected: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = {
            onLanguageSelected(if (selectedLanguageCode == LocaleUtils.KANNADA) LocaleUtils.ENGLISH else LocaleUtils.KANNADA)
        }) {
            Icon(Icons.Default.Language, contentDescription = stringResource(R.string.language))
        }
        Text(stringResource(R.string.english_short))
        Spacer(Modifier.width(6.dp))
        Text("|")
        Spacer(Modifier.width(6.dp))
        Text(stringResource(R.string.kannada_short))
    }
}

@Composable
private fun StepHeader(step: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier.size(34.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(step.toString(), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
        }
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
