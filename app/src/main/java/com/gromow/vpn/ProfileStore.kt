package com.gromow.vpn

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray
import org.json.JSONObject

class ProfileStore(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "gromow_secure_profiles",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun load(): List<VpnProfile> {
        val raw = prefs.getString("profiles", "[]") ?: "[]"
        val array = JSONArray(raw)
        return (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            VpnProfile(
                id = item.getString("id"),
                name = item.getString("name"),
                source = item.getString("source"),
                protocol = item.getString("protocol")
            )
        }
    }

    fun save(profiles: List<VpnProfile>) {
        val array = JSONArray()
        profiles.forEach {
            array.put(JSONObject().put("id", it.id).put("name", it.name)
                .put("source", it.source).put("protocol", it.protocol))
        }
        prefs.edit().putString("profiles", array.toString()).apply()
    }

    fun getString(key: String, fallback: String) = prefs.getString(key, fallback) ?: fallback
    fun putString(key: String, value: String) { prefs.edit().putString(key, value).apply() }
}
