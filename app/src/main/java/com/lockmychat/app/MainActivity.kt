package com.lockmychat.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var store: Store
    private lateinit var ui: Ui
    private var authed = false
    override fun onCreate(b: Bundle?) { super.onCreate(b); store = Store(this); ui = Ui(this) }
    override fun onResume() { super.onResume(); render() }
    override fun onStop() { super.onStop(); authed = false }

    private fun render() {
        when {
            !store.hasPin -> {
                val a = ui.pinField("New PIN (4 digits or more)")
                val b = ui.pinField("Repeat PIN")
                ui.screen("Create your PIN", "It protects your locked chats and this app.", a, b,
                    ui.button("Save PIN") {
                        val p = a.text.toString()
                        if (p.length < 4) a.error = "Use at least 4 digits."
                        else if (p != b.text.toString()) b.error = "PINs do not match."
                        else { store.setPin(p); authed = true; render() }
                    })
            }
            !authed -> {
                val p = ui.pinField("PIN")
                ui.screen("LockMyChat", "Enter your PIN to manage locked chats.", p,
                    ui.button("Open") { if (store.check(p.text.toString())) { authed = true; render() } else p.error = "Wrong PIN." })
            }
            !store.consent -> ui.screen("Accessibility permission",
                "LockMyChat uses Android’s AccessibilityService API to read text on the screen of WhatsApp, WhatsApp Business, Messenger, Instagram, Telegram and TikTok, so it can spot when a chat you chose is open and show a lock.\n\n" +
                "It also checks which app is in front, so it can lock again when you leave.\n\nMessages are not saved. No data is collected or shared. Everything stays on your phone.",
                ui.button("I agree") { store.consent = true; render() },
                ui.button("No thanks", false) { finish() })
            else -> home()
        }
    }

    private fun home() {
        val on = ChatLockService.instance != null
        val name = ui.field("Exact chat name, e.g. Sara Khan")
        val list = store.chats.sorted().map { n ->
            ui.button("$n   (tap to remove)", false) { store.chats = store.chats - n; render() }
        }
        ui.screen("Your locked chats",
            if (on) "Protection is on." else "Protection is off. Turn on LockMyChat in Accessibility settings.",
            *listOfNotNull(
                if (on) null else ui.button("Turn on protection") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                ui.button(if (store.pinOnly) "PIN only: On" else "PIN only: Off", false) { store.pinOnly = !store.pinOnly; render() },
                ui.text("Turn on if other people’s fingerprints are saved on this phone.", 14f),
                name,
                ui.button("Lock this chat") {
                    val n = name.text.toString().trim()
                    if (n.isEmpty()) name.error = "Type a chat name." else { store.chats = store.chats + n; render() }
                },
                if (list.isEmpty()) ui.text("No chats yet. Add a name exactly as it appears at the top of the chat.") else null
            ).toTypedArray(), *list.toTypedArray())
    }
}
