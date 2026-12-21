package com.example.discosink

import android.app.Application
import com.example.discosink.data.LocalSongRepository

class DiscoSinkApp: Application() {
    val local by lazy { LocalSongRepository(this) }
}