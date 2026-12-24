package com.example.discosink.data

import androidx.annotation.StringRes
import com.example.discosink.R

enum class SortOrder(@StringRes val titleRes: Int) {
    DEFAULT(R.string.sort_default),
    TITLE(R.string.sort_title),
    ARTIST(R.string.sort_artist),
    DATE_ADDED(R.string.sort_date),
    DURATION(R.string.sort_duration)
}