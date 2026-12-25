package com.lockmychat.app

import android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME
import android.os.Bundle
import android.view.WindowManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class LockActivity : FragmentActivity() {
    private var done = false
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val store = Store(this)
        val ui = Ui(this)
        val pin = ui.pinField("Enter PIN")
        val bio = BiometricPrompt(this, ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(r: BiometricPrompt.AuthenticationResult) = open()
            })
        val ask = {
            bio.authenticate(BiometricPrompt.PromptInfo.Builder()
                .setTitle("Locked chat").setNegativeButtonText("Use PIN").build())
        }
        ui.screen("This chat is locked", if (store.pinOnly) "Enter your PIN to open it." else "Use your fingerprint or PIN to open it.",
            pin,
            ui.button("Unlock") { if (store.check(pin.text.toString())) open() else pin.error = "Wrong PIN. Try again." },
            *(if (store.pinOnly) emptyArray() else arrayOf(ui.button("Use fingerprint", false) { ask() })))
        if (!store.pinOnly) ask()
    }
    private fun open() {
        done = true
        ChatLockService.unlocked = intent.getStringExtra("key")
        finish()
    }
    private fun leave() {
        ChatLockService.instance?.performGlobalAction(GLOBAL_ACTION_HOME)
        finish()
    }
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() = leave()
    override fun onStop() { super.onStop(); if (!done) finish() }
    override fun onDestroy() { ChatLockService.prompting = false; super.onDestroy() }
}
