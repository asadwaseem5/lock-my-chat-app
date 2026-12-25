package com.lockmychat.app

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.View
import android.widget.*

class Ui(private val a: Activity) {
    private fun dp(v: Int) = (v * a.resources.displayMetrics.density).toInt()
    private fun box(color: String) = GradientDrawable().apply { setColor(Color.parseColor(color)); cornerRadius = dp(14).toFloat() }
    fun text(s: String, size: Float = 16f, color: String = "#B9B7D6") =
        TextView(a).apply { text = s; textSize = size; setTextColor(Color.parseColor(color)) }
    fun field(h: String) = EditText(a).apply {
        hint = h; setSingleLine(); background = box("#232145"); setPadding(dp(16), dp(14), dp(16), dp(14))
        setTextColor(Color.WHITE); setHintTextColor(Color.parseColor("#8E8BB5"))
    }
    fun pinField(h: String) = field(h).apply { inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD }
    fun button(s: String, main: Boolean = true, f: () -> Unit) = Button(a).apply {
        text = s; isAllCaps = false; textSize = 16f; background = box(if (main) "#FFC857" else "#232145")
        setTextColor(Color.parseColor(if (main) "#14132B" else "#FFFFFF")); setOnClickListener { f() }
    }
    fun screen(title: String, sub: String, vararg views: View) {
        val col = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(32), dp(24), dp(32)) }
        (listOf(text(title, 28f, "#FFFFFF"), text(sub)) + views).forEach {
            col.addView(it, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
        }
        a.setContentView(ScrollView(a).apply { fitsSystemWindows = true; addView(col) })
    }
}
