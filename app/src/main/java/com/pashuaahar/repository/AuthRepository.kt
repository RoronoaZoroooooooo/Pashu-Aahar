package com.pashuaahar.repository

import android.app.Activity
import android.content.Context
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.pashuaahar.data.local.FarmerProfileDao
import com.pashuaahar.data.local.FarmerProfileEntity
import com.pashuaahar.firebase.FirebaseAuthDataSource
import com.pashuaahar.firebase.OtpSendResult
import com.pashuaahar.utils.LocaleUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val context: Context,
    private val authDataSource: FirebaseAuthDataSource,
    private val farmerProfileDao: FarmerProfileDao
) {
    val currentUid: String?
        get() = authDataSource.currentUid ?: if (LocaleUtils.isGuestSession(context)) GUEST_UID else null

    val currentPhoneNumber: String
        get() = authDataSource.currentPhoneNumber.ifBlank { if (LocaleUtils.isGuestSession(context)) "Guest" else "" }

    fun isLoggedIn(): Boolean = authDataSource.isLoggedIn() || LocaleUtils.isGuestSession(context)

    fun observeProfile(uid: String): Flow<FarmerProfileEntity?> = farmerProfileDao.observeProfile(uid)

    suspend fun hasLocalProfile(uid: String): Boolean = farmerProfileDao.getProfile(uid) != null

    fun sendOtp(
        activity: Activity,
        phoneNumber: String,
        resendToken: PhoneAuthProvider.ForceResendingToken?,
        onCodeSent: (OtpSendResult) -> Unit,
        onAutoVerified: suspend () -> Unit,
        onError: (String) -> Unit
    ) {
        authDataSource.sendOtp(
            activity = activity,
            phoneNumber = phoneNumber,
            resendToken = resendToken,
            onCodeSent = onCodeSent,
            onAutoVerified = {
                authDataSource.signInWithCredential(it)
                onAutoVerified()
            },
            onError = onError
        )
    }

    suspend fun continueAsGuest(languageCode: String) {
        LocaleUtils.setGuestSession(context, true)
        farmerProfileDao.upsert(
            FarmerProfileEntity(
                uid = GUEST_UID,
                phoneNumber = "Guest",
                farmerName = "Guest Farmer",
                villageName = "Local Village",
                preferredLanguage = languageCode
            )
        )
    }

    suspend fun verifyOtp(verificationId: String, otp: String) {
        authDataSource.verifyOtp(verificationId, otp)
    }

    suspend fun saveFarmerProfile(profile: FarmerProfileEntity) {
        farmerProfileDao.upsert(profile)
        runCatching {
            FirebaseFirestore.getInstance()
                .collection("farmerProfiles")
                .document(profile.uid)
                .set(
                    mapOf(
                        "uid" to profile.uid,
                        "phoneNumber" to profile.phoneNumber,
                        "farmerName" to profile.farmerName,
                        "villageName" to profile.villageName,
                        "preferredLanguage" to profile.preferredLanguage,
                        "updatedAt" to profile.updatedAt
                    )
                )
                .await()
        }
    }

    fun logout() {
        LocaleUtils.setGuestSession(context, false)
        authDataSource.logout()
    }

    companion object {
        const val GUEST_UID = "guest_user"
    }
}
