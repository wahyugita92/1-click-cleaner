package com.gitz.oneclickcleaner

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val ink = Color.rgb(24, 35, 56)
    private val muted = Color.rgb(112, 125, 145)
    private val blue = Color.rgb(36, 111, 235)
    private val pale = Color.rgb(239, 245, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(26), dp(22), dp(22))
            setBackgroundColor(Color.WHITE)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        page.addView(TextView(this).apply {
            text = "1 Click Cleaner"
            textSize = 23f
            setTextColor(ink)
            setTypeface(null, android.graphics.Typeface.BOLD)
        })

        page.addView(TextView(this).apply {
            text = "Bersihkan penyimpanan dengan lebih aman"
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(7), 0, dp(22))
        })

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(26), dp(18), dp(26))
            setBackgroundColor(pale)
        }
        hero.addView(TextView(this).apply {
            text = "✦"
            textSize = 42f
            setTextColor(blue)
            gravity = Gravity.CENTER
        })
        hero.addView(TextView(this).apply {
            text = "Siap menjaga ruang penyimpanan?"
            textSize = 19f
            setTextColor(ink)
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        })
        hero.addView(TextView(this).apply {
            text = "Aplikasi ini tidak menghapus foto, video,\ndokumen, akun, atau data aplikasi."
            textSize = 13f
            setTextColor(muted)
            gravity = Gravity.CENTER
        })
        page.addView(hero, LinearLayout.LayoutParams(-1, -2))

        page.addView(TextView(this).apply {
            text = "Cara kerja"
            textSize = 17f
            setTextColor(ink)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(25), 0, dp(10))
        })

        page.addView(TextView(this).apply {
            text = "• Menggunakan pengaturan resmi Android\n" +
                "• Tanpa root, ADB, iklan, atau koneksi internet\n" +
                "• Tidak memaksa menghapus cache aplikasi lain"
            textSize = 14f
            setTextColor(muted)
            setLineSpacing(dp(5).toFloat(), 1f)
        })

        page.addView(android.view.View(this), LinearLayout.LayoutParams(1, 0, 1f))

        page.addView(Button(this).apply {
            text = "BUKA PENGATURAN PENYIMPANAN"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
                } catch (_: Exception) {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            }
        }, LinearLayout.LayoutParams(-1, dp(54)))

        page.addView(TextView(this).apply {
            text = "Catatan: Android membatasi aplikasi pihak ketiga untuk membersihkan cache aplikasi lain secara otomatis. Pembersihan dilakukan melalui kontrol sistem."
            textSize = 11f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(12), dp(4), 0)
        })

        setContentView(page)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
