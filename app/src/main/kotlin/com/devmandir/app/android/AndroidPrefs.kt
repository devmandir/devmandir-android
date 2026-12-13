package com.devmandir.app.android

import android.content.Context
import com.devmandir.app.ui.Prefs

/** The UI's settings store (city, state, theme, text size, masa system) in SharedPreferences. */
class AndroidPrefs(context: Context) : Prefs {
    private val sp = context.getSharedPreferences("devmandir_prefs", Context.MODE_PRIVATE)
    override fun get(key: String): String? = sp.getString(key, null)
    override fun put(key: String, value: String?) {
        sp.edit().apply { if (value == null) remove(key) else putString(key, value) }.apply()
    }
}
