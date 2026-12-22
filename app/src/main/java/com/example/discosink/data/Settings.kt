package com.example.discosink.data

import androidx.annotation.StringRes
import com.example.discosink.R

enum class ThemeMode(@StringRes val titleRes: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark)
}

data class Settings (
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)
