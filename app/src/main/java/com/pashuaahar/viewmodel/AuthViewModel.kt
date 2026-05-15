package com.pashuaahar.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.PhoneAuthProvider
import com.pashuaahar.R
import com.pashuaahar.data.local.FarmerProfileEntity
import com.pashuaahar.firebase.FIREBASE_NOT_CONFIGURED
import com.pashuaahar.repository.AuthRepository
import com.pashuaahar.utils.LocaleUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val phoneNumber: String = "",
    val otp: String = "",
    val verificationId: String? = null,
    val resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    val farmerName: String = "",
    val villageName: String = "",
    val preferredLanguage: String = LocaleUtils.ENGLISH,
    val isLoading: Boolean = false,
    val isOtpSent: Boolean = false,
    val isLoggedIn: Boolean = false,
    val hasProfile: Boolean = false,
    val resendSeconds: Int = 0,
    val messageRes: Int? = null,
    val errorRes: Int? = null,
    val errorText: String? = null,
    val phoneErrorRes: Int? = null,
    val otpErrorRes: Int? = null,
    val profileErrors: Map<String, Int> = emptyMap()
) {
    val fullPhoneNumber: String = "+91$phoneNumber"
}

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState(isLoggedIn = authRepository.isLoggedIn()))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    private var countdownJob: Job? = null

    init {
        refreshSession()
    }

    fun refreshSession() {
        viewModelScope.launch {
            val uid = authRepository.currentUid
            val hasProfile = uid?.let { authRepository.hasLocalProfile(it) } == true
            _uiState.update {
                it.copy(
                    isLoggedIn = uid != null,
                    hasProfile = hasProfile
                )
            }
        }
    }

    fun updatePhone(value: String) {
        _uiState.update {
            it.copy(
                phoneNumber = value.filter { char -> char.isDigit() }.take(10),
                phoneErrorRes = null,
                errorRes = null,
                errorText = null
            )
        }
    }

    fun updateOtp(value: String) {
        _uiState.update {
            it.copy(
                otp = value.filter { char -> char.isDigit() }.take(6),
                otpErrorRes = null,
                errorRes = null,
                errorText = null
            )
        }
    }

    fun updateFarmerName(value: String) {
        _uiState.update { it.copy(farmerName = value.take(40), profileErrors = it.profileErrors - "name") }
    }

    fun updateVillageName(value: String) {
        _uiState.update { it.copy(villageName = value.take(40), profileErrors = it.profileErrors - "village") }
    }

    fun updatePreferredLanguage(value: String) {
        _uiState.update { it.copy(preferredLanguage = value) }
    }

    fun sendOtp(activity: Activity, isResend: Boolean = false) {
        val state = _uiState.value
        if (state.phoneNumber.length != 10) {
            _uiState.update { it.copy(phoneErrorRes = R.string.error_phone_number) }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorRes = null, errorText = null, messageRes = null) }
        authRepository.sendOtp(
            activity = activity,
            phoneNumber = state.fullPhoneNumber,
            resendToken = if (isResend) state.resendToken else null,
            onCodeSent = { result ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isOtpSent = true,
                        verificationId = result.verificationId,
                        resendToken = result.resendToken,
                        messageRes = R.string.otp_sent
                    )
                }
                startCountdown()
            },
            onAutoVerified = {
                _uiState.update {
                    it.copy(isLoading = false, isLoggedIn = true, messageRes = R.string.login_success)
                }
                refreshSession()
            },
            onError = { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorRes = if (error == FIREBASE_NOT_CONFIGURED) R.string.error_firebase_not_configured else null,
                        errorText = if (error == FIREBASE_NOT_CONFIGURED) null else error
                    )
                }
            }
        )
    }

    fun continueAsGuest(languageCode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorRes = null, errorText = null, messageRes = null) }
            runCatching { authRepository.continueAsGuest(languageCode) }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            hasProfile = true,
                            preferredLanguage = languageCode,
                            messageRes = R.string.guest_login_success
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorText = error.localizedMessage) }
                }
        }
    }

    fun verifyOtp() {
        val state = _uiState.value
        val verificationId = state.verificationId
        if (state.otp.length != 6) {
            _uiState.update { it.copy(otpErrorRes = R.string.error_otp) }
            return
        }
        if (verificationId == null) {
            _uiState.update { it.copy(errorRes = R.string.error_otp_session) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorRes = null, errorText = null, messageRes = null) }
            runCatching { authRepository.verifyOtp(verificationId, state.otp) }
                .onSuccess {
                    val uid = authRepository.currentUid
                    val hasProfile = uid?.let { authRepository.hasLocalProfile(it) } == true
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = uid != null,
                            hasProfile = hasProfile,
                            messageRes = R.string.login_success
                        )
                    }
                }
                .onFailure { error ->
                    val firebaseMissing = error.message == FIREBASE_NOT_CONFIGURED
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorRes = if (firebaseMissing) R.string.error_firebase_not_configured else null,
                            errorText = if (firebaseMissing) null else error.localizedMessage ?: "Invalid OTP"
                        )
                    }
                }
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        val errors = buildMap {
            if (state.farmerName.trim().length < 2) put("name", R.string.error_farmer_name)
            if (state.villageName.trim().length < 2) put("village", R.string.error_village_name)
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(profileErrors = errors) }
            return
        }
        val uid = authRepository.currentUid
        if (uid == null) {
            _uiState.update { it.copy(errorRes = R.string.error_login_required) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorRes = null, errorText = null, messageRes = null) }
            val profile = FarmerProfileEntity(
                uid = uid,
                phoneNumber = authRepository.currentPhoneNumber,
                farmerName = state.farmerName.trim(),
                villageName = state.villageName.trim(),
                preferredLanguage = state.preferredLanguage
            )
            runCatching { authRepository.saveFarmerProfile(profile) }
                .onSuccess {
                    _uiState.update {
                        it.copy(isLoading = false, hasProfile = true, messageRes = R.string.profile_saved)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorText = error.localizedMessage ?: "Profile save failed")
                    }
                }
        }
    }

    fun logout() {
        authRepository.logout()
        countdownJob?.cancel()
        _uiState.value = AuthUiState()
    }

    fun clearMessages() {
        _uiState.update { it.copy(messageRes = null, errorRes = null, errorText = null) }
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (second in 60 downTo 0) {
                _uiState.update { it.copy(resendSeconds = second) }
                delay(1_000)
            }
        }
    }
}
