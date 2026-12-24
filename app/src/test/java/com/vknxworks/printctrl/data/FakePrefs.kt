package com.vknxworks.printctrl.data

import android.content.SharedPreferences

/** SharedPreferences in memory. */
class FakePrefs(private val map: MutableMap<String, Any?>) : SharedPreferences {
    override fun getAll() = map.toMap()
    override fun getString(k: String, d: String?) = map[k] as String? ?: d
    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(k: String, d: Set<String>?) = map[k] as Set<String>? ?: d
    override fun getInt(k: String, d: Int) = d
    override fun getLong(k: String, d: Long) = map[k] as Long? ?: d
    override fun getFloat(k: String, d: Float) = d
    override fun getBoolean(k: String, d: Boolean) = d
    override fun contains(k: String) = k in map
    override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun edit() = object : SharedPreferences.Editor {
        val next = map.toMutableMap()
        private fun put(k: String, v: Any?) = apply { next[k] = v }
        override fun putString(k: String, v: String?) = put(k, v)
        override fun putStringSet(k: String, v: Set<String>?) = put(k, v)
        override fun putInt(k: String, v: Int) = put(k, v)
        override fun putLong(k: String, v: Long) = put(k, v)
        override fun putFloat(k: String, v: Float) = put(k, v)
        override fun putBoolean(k: String, v: Boolean) = put(k, v)
        override fun remove(k: String) = apply { next.remove(k) }
        override fun clear() = apply { next.clear() }
        override fun commit(): Boolean { map.clear(); map.putAll(next); return true }
        override fun apply() { commit() }
    }
}
