package com.gravity.docs

import android.app.Application
import com.gravity.docs.data.local.GravityDatabase
import com.gravity.docs.data.local.SettingsDataStore
import com.gravity.docs.data.repository.DocumentRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GravityApp : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: GravityDatabase by lazy { GravityDatabase.getInstance(this) }
    val repository: DocumentRepository by lazy { DocumentRepository(this, database.documentDao()) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(this) }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            repository.purgeExpiredTrash()
        }
    }
}
