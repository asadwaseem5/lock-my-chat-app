package com.lockmychat.app

import android.content.Context
import java.security.MessageDigest
import java.util.UUID

class Store(c: Context) {
    private val p = c.getSharedPreferences("store", Context.MODE_PRIVATE)
    var chats: Set<String>
        get() = p.getStringSet("chats", emptySet())!!.toSet()
        set(v) { p.edit().putStringSet("chats", v).apply() }
    var consent: Boolean
        get() = p.getBoolean("consent", false)
        set(v) { p.edit().putBoolean("consent", v).apply() }
    var pinOnly: Boolean
        get() = p.getBoolean("pinOnly", false)
        set(v) { p.edit().putBoolean("pinOnly", v).apply() }
    val hasPin get() = p.contains("hash")
    private fun hash(pin: String, salt: String) = MessageDigest.getInstance("SHA-256")
        .digest((salt + pin).toByteArray()).joinToString("") { "%02x".format(it) }
    fun setPin(pin: String) {
        val s = UUID.randomUUID().toString()
        p.edit().putString("salt", s).putString("hash", hash(pin, s)).apply()
    }
    fun check(pin: String) = hash(pin, p.getString("salt", "")!!) == p.getString("hash", null)
}
