package com.pashuaahar

import android.app.Application
import com.google.firebase.FirebaseApp
import com.pashuaahar.data.local.PashuAaharDatabase
import com.pashuaahar.data.remote.FirebaseFeedDataSource
import com.pashuaahar.firebase.FirebaseAuthDataSource
import com.pashuaahar.repository.AuthRepository
import com.pashuaahar.repository.FeedRepository

class PashuAaharApplication : Application() {
    private val database: PashuAaharDatabase by lazy { PashuAaharDatabase.getDatabase(this) }

    val repository: FeedRepository by lazy {
        runCatching { FirebaseApp.initializeApp(this) }
        FeedRepository(
            reportDao = database.feedReportDao(),
            firebaseDataSource = FirebaseFeedDataSource()
        )
    }

    val authRepository: AuthRepository by lazy {
        runCatching { FirebaseApp.initializeApp(this) }
        AuthRepository(
            context = this,
            authDataSource = FirebaseAuthDataSource(),
            farmerProfileDao = database.farmerProfileDao()
        )
    }
}
