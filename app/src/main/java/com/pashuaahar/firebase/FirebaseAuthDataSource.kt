package com.pashuaahar.firebase

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

data class OtpSendResult(
    val verificationId: String,
    val resendToken: PhoneAuthProvider.ForceResendingToken?
)

class FirebaseAuthDataSource {
    private val auth: FirebaseAuth?
        get() = runCatching { FirebaseAuth.getInstance() }.getOrNull()

    val currentUid: String?
        get() = auth?.currentUser?.uid

    val currentPhoneNumber: String
        get() = auth?.currentUser?.phoneNumber.orEmpty()

    fun isLoggedIn(): Boolean = auth?.currentUser != null

    fun sendOtp(
        activity: Activity,
        phoneNumber: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        onCodeSent: (OtpSendResult) -> Unit,
        onAutoVerified: suspend (PhoneAuthCredential) -> Unit,
        onError: (String) -> Unit
    ) {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            onError(FIREBASE_NOT_CONFIGURED)
            return
        }
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                CoroutineScope(Dispatchers.Main).let { scope ->
                    scope.launchCatching(onError) { onAutoVerified(credential) }
                }
            }

            override fun onVerificationFailed(exception: FirebaseException) {
                onError(exception.localizedMessage ?: "Phone verification failed")
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(OtpSendResult(verificationId, token))
            }
        }

        val builder = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        resendToken?.let { builder.setForceResendingToken(it) }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    suspend fun verifyOtp(verificationId: String, otp: String) {
        val credential = PhoneAuthProvider.getCredential(verificationId, otp)
        signInWithCredential(credential)
    }

    suspend fun signInWithCredential(credential: PhoneAuthCredential) {
        val firebaseAuth = auth ?: error(FIREBASE_NOT_CONFIGURED)
        firebaseAuth.signInWithCredential(credential).await()
    }

    fun logout() {
        auth?.signOut()
    }
}

const val FIREBASE_NOT_CONFIGURED = "FIREBASE_NOT_CONFIGURED"

private fun CoroutineScope.launchCatching(
    onError: (String) -> Unit,
    block: suspend () -> Unit
) {
    launch {
        runCatching { block() }.onFailure {
            onError(it.localizedMessage ?: "Phone verification failed")
        }
    }
}
