package com.example

import android.app.Application
import com.example.data.AfnanDatabase
import com.example.data.ChatRepository
import com.example.data.SettingsPreferences

class AfnanChatApp : Application() {
    val database: AfnanDatabase by lazy { AfnanDatabase.getInstance(this) }
    val repository: ChatRepository by lazy { ChatRepository(database) }
    val settingsPreferences: SettingsPreferences by lazy { SettingsPreferences(this) }
}
