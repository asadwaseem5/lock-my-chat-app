package com.lockmychat.app

import android.accessibilityservice.AccessibilityService
import android.content.*
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ChatLockService : AccessibilityService() {
    companion object {
        var unlocked: String? = null
        var prompting = false
        var instance: ChatLockService? = null
        val apps = setOf("com.whatsapp", "com.whatsapp.w4b", "com.facebook.orca",
            "com.instagram.android", "org.telegram.messenger",
            "com.zhiliaoapp.musically", "com.ss.android.ugc.trill")
    }
    private val screenOff = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, i: Intent?) { unlocked = null }
    }
    override fun onServiceConnected() {
        instance = this
        registerReceiver(screenOff, IntentFilter(Intent.ACTION_SCREEN_OFF))
    }
    override fun onDestroy() {
        if (instance != null) unregisterReceiver(screenOff)
        instance = null
        super.onDestroy()
    }
    override fun onInterrupt() {}

    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        if (prompting) return
        val root = rootInActiveWindow ?: return
        val pkg = root.packageName?.toString() ?: return
        if (pkg !in apps) {
            if (pkg != packageName && pkg != "com.android.systemui") unlocked = null
            return
        }
        val store = Store(this)
        val names = store.chats
        if (names.isEmpty() || !store.hasPin) return
        val h = resources.displayMetrics.heightPixels
        var match: String? = null
        var composer = false
        var seen = 0
        fun walk(n: AccessibilityNodeInfo?) {
            if (n == null || seen++ > 600 || !n.isVisibleToUser) return
            val r = Rect().also { n.getBoundsInScreen(it) }
            if (n.isEditable && r.top > h * 0.3) composer = true
            if (r.top < h * 0.14) {
                val t = (n.text ?: n.contentDescription)?.toString()?.trim()
                if (t != null) names.firstOrNull { it.equals(t, true) }?.let { match = it }
            }
            for (i in 0 until n.childCount) walk(n.getChild(i))
        }
        walk(root)
        if (!composer) { unlocked = null; return }
        val key = match?.let { "$pkg|$it" } ?: return
        if (key != unlocked) {
            prompting = true
            startActivity(Intent(this, LockActivity::class.java)
                .putExtra("key", key).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
