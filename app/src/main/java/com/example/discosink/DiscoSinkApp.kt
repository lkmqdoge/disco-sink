package com.example.discosink

import android.app.Application
import com.example.discosink.data.LocalSongRepository
import com.example.discosink.data.SettingsRepository

class DiscoSinkApp: Application() {
    val local by lazy { LocalSongRepository(this) }
    val settings by lazy { SettingsRepository(this) }
}