package com.onin.nbagames.storage

import android.content.Context

/** On-device key/value storage. Swap for DataStore or Room when the data grows. */
class LocalStorage(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("nba_games", Context.MODE_PRIVATE)

    fun getString(key: String): String? = prefs.getString(key, null)

    fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }
}
