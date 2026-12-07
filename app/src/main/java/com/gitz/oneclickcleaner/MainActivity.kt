package com.gitz.oneclickcleaner

import android.app.Activity
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Process
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.text.format.Formatter
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {
    private val ink = Color.rgb(24, 35, 56)
    private val muted = Color.rgb(112, 125, 145)
    private val blue = Color.rgb(36, 111, 235)
    private val pale = Color.rgb(239, 245, 255)

    private lateinit var usedValue: TextView
    private lateinit var freeValue: TextView
    private lateinit var totalValue: TextView
    private lateinit var usageBar: ProgressBar
    private lateinit var scanStatus: TextView
    private lateinit var appsCount: TextView
    private lateinit var appsContainer: LinearLayout
    private lateinit var appSearch: EditText
    private lateinit var sortButton: Button
    private lateinit var cleanOwnCacheCheck: CheckBox
    private lateinit var systemStorageCheck: CheckBox
    private var sortMode = 0 // 0=A-Z, 1=Z-A, 2=recently installed, 3=most used
    private var installedApps: List<ApplicationInfo> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(24))
            setBackgroundColor(Color.WHITE)
        }

        content.addView(TextView(this).apply {
            text = "1 Click Cleaner"
            textSize = 24f
            setTextColor(ink)
            setTypeface(null, android.graphics.Typeface.BOLD)
        })

        content.addView(TextView(this).apply {
            text = "Analisis penyimpanan yang aman"
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(6), 0, dp(20))
        })

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(pale)
        }
        hero.addView(TextView(this).apply {
            text = "✦"
            textSize = 34f
            setTextColor(blue)
            gravity = Gravity.CENTER
        })
        hero.addView(TextView(this).apply {
            text = "Periksa ruang penyimpanan"
            textSize = 18f
            setTextColor(ink)
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, dp(6))
        })
        hero.addView(TextView(this).apply {
            text = "Hanya membaca informasi kapasitas. Tidak ada file yang diubah atau dihapus."
            textSize = 13f
            setTextColor(muted)
            gravity = Gravity.CENTER
        })
        content.addView(hero, LinearLayout.LayoutParams(-1, -2))

        content.addView(Button(this).apply {
            text = "PINDAI FILE BESAR & PENYIMPANAN"
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
            setOnClickListener {
                startActivity(Intent(this@MainActivity, StorageScannerActivity::class.java))
            }
        }, LinearLayout.LayoutParams(-1, dp(52)).apply {
            bottomMargin = dp(4)
        })

        content.addView(sectionTitle("Pilih yang boleh dibersihkan"))
        cleanOwnCacheCheck = CheckBox(this).apply {
            text = "Cache milik 1 Click Cleaner"
            textSize = 14f
            setTextColor(ink)
            isChecked = true
        }
        content.addView(cleanOwnCacheCheck)
        systemStorageCheck = CheckBox(this).apply {
            text = "Buka pengelolaan penyimpanan Android"
            textSize = 14f
            setTextColor(ink)
            isChecked = false
        }
        content.addView(systemStorageCheck)
        content.addView(TextView(this).apply {
            text = "Pilihan ini membuka layar sistem agar kamu bisa meninjau dan memilih tindakan sendiri. Jangan pilih Hapus data atau menghapus file pribadi. Android 8.1 tidak menyediakan izin untuk aplikasi ini menghapus cache aplikasi lain secara otomatis."
            textSize = 12f
            setTextColor(muted)
            setPadding(dp(2), dp(2), dp(2), dp(4))
        })
        content.addView(TextView(this).apply {
            text = "Cache aplikasi lain belum bisa dibersihkan langsung oleh aplikasi biasa di Android 8.1. File pribadi, akun, dan data aplikasi tidak termasuk pilihan pembersihan."
            textSize = 12f
            setTextColor(muted)
            setPadding(dp(2), dp(2), dp(2), dp(4))
        })

        content.addView(Button(this).apply {
            text = "BERSIHKAN SEKARANG"
            isAllCaps = false
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
            setOnClickListener {
                if (!cleanOwnCacheCheck.isChecked && !systemStorageCheck.isChecked) {
                    Toast.makeText(this@MainActivity, "Pilih tindakan pembersihan terlebih dahulu.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (cleanOwnCacheCheck.isChecked) {
                    val removedBytes = clearAppOwnedCache()
                    refreshStorageInfo()
                    Toast.makeText(
                        this@MainActivity,
                        "Cache 1 Click Cleaner yang berhasil dihapus: " + Formatter.formatFileSize(this@MainActivity, removedBytes),
                        Toast.LENGTH_LONG
                    ).show()
                }
                if (systemStorageCheck.isChecked) {
                    try {
                        startActivityForResult(Intent("android.os.storage.action.MANAGE_STORAGE"), 2001)
                    } catch (_: Exception) {
                        try {
                            startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
                        } catch (_: Exception) {
                            startActivity(Intent(Settings.ACTION_SETTINGS))
                        }
                    }
                }
            }
        }, LinearLayout.LayoutParams(-1, dp(54)).apply {
            topMargin = dp(14)
        })

        content.addView(TextView(this).apply {
            text = "Tombol ini hanya menghapus file cache milik 1 Click Cleaner sendiri. File pribadi, akun, dan data aplikasi lain tidak disentuh."
            textSize = 12f
            setTextColor(muted)
            setPadding(dp(2), dp(7), dp(2), 0)
        })

        content.addView(sectionTitle("Ringkasan penyimpanan"))

        val storageCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(Color.rgb(248, 250, 253))
        }

        scanStatus = TextView(this).apply {
            text = "Membaca informasi penyimpanan..."
            textSize = 13f
            setTextColor(muted)
        }
        storageCard.addView(scanStatus)

        usageBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            progressTintList = android.content.res.ColorStateList.valueOf(blue)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(222, 230, 241))
        }
        storageCard.addView(usageBar, LinearLayout.LayoutParams(-1, dp(9)).apply {
            topMargin = dp(14)
            bottomMargin = dp(14)
        })

        usedValue = addStorageRow(storageCard, "Terpakai", "—")
        freeValue = addStorageRow(storageCard, "Tersedia", "—")
        totalValue = addStorageRow(storageCard, "Total terdeteksi", "—")
        content.addView(storageCard, LinearLayout.LayoutParams(-1, -2))

        content.addView(sectionTitle("Aplikasi terpasang"))
        appsCount = TextView(this).apply {
            text = "Memuat daftar aplikasi..."
            textSize = 13f
            setTextColor(muted)
            setPadding(0, 0, 0, dp(10))
        }
        content.addView(appsCount)

        appSearch = EditText(this).apply {
            hint = "Cari nama aplikasi..."
            textSize = 14f
            setSingleLine(true)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(Color.rgb(248, 250, 253))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    renderInstalledApps(s?.toString().orEmpty())
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
        content.addView(appSearch, LinearLayout.LayoutParams(-1, dp(48)).apply {
            bottomMargin = dp(8)
        })

        sortButton = Button(this).apply {
            text = "Urutkan: A–Z"
            isAllCaps = false
            setTextColor(blue)
            setBackgroundColor(Color.rgb(239, 245, 255))
            setOnClickListener {
                val nextMode = (sortMode + 1) % 4
                sortMode = nextMode
                text = sortModeLabel()
                if (sortMode == 3 && !hasUsageAccess()) {
                    Toast.makeText(
                        this@MainActivity,
                        "Aktifkan akses penggunaan aplikasi di Pengaturan agar urutan paling sering digunakan bisa dihitung. Akses ini hanya membaca statistik penggunaan.",
                        Toast.LENGTH_LONG
                    ).show()
                    try {
                        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    } catch (_: Exception) {
                        Toast.makeText(this@MainActivity, "Pengaturan akses penggunaan tidak tersedia.", Toast.LENGTH_LONG).show()
                    }
                }
                renderInstalledApps(appSearch.text.toString())
            }
        }
        content.addView(sortButton, LinearLayout.LayoutParams(-1, dp(44)).apply {
            bottomMargin = dp(10)
        })

        appsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(4), dp(12), dp(4))
            setBackgroundColor(Color.rgb(248, 250, 253))
        }
        content.addView(appsContainer, LinearLayout.LayoutParams(-1, -2))

        content.addView(TextView(this).apply {
            text = "Cara melihat cache: pilih aplikasi di atas, buka bagian Penyimpanan & cache pada halaman Info aplikasi Android, lalu gunakan Hapus cache jika tersedia. Jangan pilih Hapus data."
            textSize = 13f
            setTextColor(muted)
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(0, dp(10), 0, 0)
        })

        content.addView(sectionTitle("Yang perlu diketahui"))
        content.addView(TextView(this).apply {
            text = "• Daftar ini hanya menampilkan aplikasi pengguna, bukan aplikasi sistem.\n" +
                "• 1 Click Cleaner tidak membaca ukuran cache privat aplikasi lain.\n" +
                "• Android membatasi aplikasi pihak ketiga untuk menghapus cache aplikasi lain secara otomatis.\n" +
                "• Foto, video, dokumen, akun, dan data aplikasi tidak disentuh."
            textSize = 13f
            setTextColor(muted)
            setLineSpacing(dp(5).toFloat(), 1f)
        })

        content.addView(Button(this).apply {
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
        }, LinearLayout.LayoutParams(-1, dp(52)).apply {
            topMargin = dp(22)
        })

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }
        setContentView(scroll)
        refreshStorageInfo()
        loadInstalledApps()
    }

    override fun onResume() {
        super.onResume()
        if (::usageBar.isInitialized) refreshStorageInfo()
        if (::appsContainer.isInitialized) {
            if (::sortButton.isInitialized) sortButton.text = sortModeLabel()
            loadInstalledApps()
        }
    }

    private fun refreshStorageInfo() {
        try {
            val stats = StatFs(Environment.getDataDirectory().path)
            val total = stats.totalBytes
            val free = stats.availableBytes.coerceAtMost(total)
            val used = (total - free).coerceAtLeast(0L)
            val percent = if (total > 0L) ((used * 100.0) / total).toInt().coerceIn(0, 100) else 0

            usedValue.text = Formatter.formatFileSize(this, used)
            freeValue.text = Formatter.formatFileSize(this, free)
            totalValue.text = Formatter.formatFileSize(this, total)
            usageBar.progress = percent
            scanStatus.text = "Penggunaan partisi internal: $percent%"
        } catch (_: Exception) {
            scanStatus.text = "Informasi penyimpanan tidak dapat dibaca di perangkat ini."
            usedValue.text = "—"
            freeValue.text = "—"
            totalValue.text = "—"
            usageBar.progress = 0
        }
    }

    @Suppress("DEPRECATION")
    private fun loadInstalledApps() {
        try {
            installedApps = packageManager.getInstalledApplications(0)
                .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
                .sortedBy { packageManager.getApplicationLabel(it).toString().toLowerCase() }

            appsCount.text = installedApps.size.toString() + " aplikasi pengguna terdeteksi"
            renderInstalledApps(appSearch.text.toString())
        } catch (_: Exception) {
            appsCount.text = "Daftar aplikasi tidak dapat dibaca."
            appsContainer.removeAllViews()
            appsContainer.addView(TextView(this).apply {
                text = "Periksa daftar aplikasi melalui Pengaturan Android."
                textSize = 13f
                setTextColor(muted)
                setPadding(dp(8), dp(12), dp(8), dp(12))
            })
        }
    }

    private fun renderInstalledApps(query: String) {
        if (!::appsContainer.isInitialized) return
        appsContainer.removeAllViews()
        val normalizedQuery = query.trim().toLowerCase()
        val matchingApps = installedApps.filter {
            packageManager.getApplicationLabel(it).toString().toLowerCase().contains(normalizedQuery)
        }
        val filteredApps = when (sortMode) {
            1 -> matchingApps.sortedByDescending {
                packageManager.getApplicationLabel(it).toString().toLowerCase()
            }
            2 -> matchingApps.sortedByDescending { appInstallTime(it) }
            3 -> {
                if (hasUsageAccess()) {
                    val usageByPackage = getUsageTimeByPackage()
                    matchingApps.sortedByDescending { usageByPackage[it.packageName] ?: 0L }
                } else {
                    matchingApps.sortedBy {
                        packageManager.getApplicationLabel(it).toString().toLowerCase()
                    }
                }
            }
            else -> matchingApps.sortedBy {
                packageManager.getApplicationLabel(it).toString().toLowerCase()
            }
        }

        if (filteredApps.isEmpty()) {
            appsContainer.addView(TextView(this).apply {
                text = if (normalizedQuery.isEmpty()) {
                    "Tidak ada aplikasi pengguna yang ditemukan."
                } else {
                    "Tidak ditemukan aplikasi dengan nama tersebut."
                }
                textSize = 13f
                setTextColor(muted)
                setPadding(dp(8), dp(12), dp(8), dp(12))
            })
            return
        }

        filteredApps.forEachIndexed { index, app ->
            val appName = packageManager.getApplicationLabel(app).toString()
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8), dp(10), dp(8), dp(10))
                isClickable = true
                isFocusable = true
                setBackgroundResource(android.R.drawable.list_selector_background)
            }

            val appIcon = ImageView(this).apply {
                setImageDrawable(packageManager.getApplicationIcon(app))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            row.addView(appIcon, LinearLayout.LayoutParams(dp(40), dp(40)))

            val appLabel = TextView(this).apply {
                text = appName + "\nBuka info aplikasi  ›"
                textSize = 14f
                setTextColor(ink)
                setLineSpacing(dp(3).toFloat(), 1f)
                setPadding(dp(12), 0, 0, 0)
            }
            row.addView(appLabel, LinearLayout.LayoutParams(0, -2, 1f))

            row.setOnClickListener {
                try {
                    val detailsIntent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + app.packageName)
                    )
                    startActivity(detailsIntent)
                } catch (_: Exception) {
                    Toast.makeText(
                        this@MainActivity,
                        "Halaman info aplikasi tidak dapat dibuka.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            appsContainer.addView(row, LinearLayout.LayoutParams(-1, -2))

            if (index < filteredApps.lastIndex) {
                appsContainer.addView(View(this).apply {
                    setBackgroundColor(Color.rgb(230, 235, 243))
                }, LinearLayout.LayoutParams(-1, dp(1)))
            }
        }
    }


    private fun sortModeLabel(): String = when (sortMode) {
        1 -> "Urutkan: Z–A"
        2 -> "Urutkan: Baru dipasang"
        3 -> "Urutkan: Paling sering (7 hari)"
        else -> "Urutkan: A–Z"
    }

    @Suppress("DEPRECATION")
    private fun appInstallTime(app: ApplicationInfo): Long {
        return try {
            packageManager.getPackageInfo(app.packageName, 0).firstInstallTime
        } catch (_: Exception) {
            0L
        }
    }

    private fun hasUsageAccess(): Boolean {
        return try {
            val appOps = getSystemService(APP_OPS_SERVICE) as AppOpsManager
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                packageName
            ) == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    private fun getUsageTimeByPackage(): Map<String, Long> {
        return try {
            val manager = getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager
            val end = System.currentTimeMillis()
            val start = end - 7L * 24L * 60L * 60L * 1000L
            manager.queryUsageStats(UsageStatsManager.INTERVAL_BEST, start, end)
                ?.groupBy { it.packageName }
                ?.mapValues { entry -> entry.value.sumOf { it.totalTimeInForeground } }
                ?: emptyMap()
        } catch (_: Exception) {
            emptyMap()
        }
    }


    private fun clearAppOwnedCache(): Long {
        val cacheFolders = listOfNotNull(cacheDir, externalCacheDir)
        var removedBytes = 0L
        cacheFolders.forEach { folder ->
            val children = folder.listFiles() ?: return@forEach
            children.forEach { child ->
                val childBytes = calculateFileSize(child)
                try {
                    if (child.deleteRecursively()) removedBytes += childBytes
                } catch (_: Exception) {
                    // Keep going; never touch files outside this app's cache folders.
                }
            }
        }
        return removedBytes
    }

    private fun calculateFileSize(file: File): Long {
        return try {
            if (file.isFile) file.length()
            else file.listFiles()?.sumOf { calculateFileSize(it) } ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 17f
        setTextColor(ink)
        setTypeface(null, android.graphics.Typeface.BOLD)
        setPadding(0, dp(22), 0, dp(10))
    }

    private fun addStorageRow(parent: LinearLayout, label: String, initial: String): TextView {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(5), 0, dp(5))
        }
        row.addView(TextView(this).apply {
            text = label
            textSize = 14f
            setTextColor(muted)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        val value = TextView(this).apply {
            text = initial
            textSize = 14f
            setTextColor(ink)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        row.addView(value)
        parent.addView(row)
        return value
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
