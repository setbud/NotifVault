package com.notifvault.app

import android.app.Application
import com.notifvault.app.data.VaultPreferences
import com.notifvault.app.data.VaultRepository

class NotifVaultApp : Application() {
    lateinit var preferences: VaultPreferences
        private set

    lateinit var repository: VaultRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferences = VaultPreferences(this)
        repository = VaultRepository(this, preferences)
    }
}
