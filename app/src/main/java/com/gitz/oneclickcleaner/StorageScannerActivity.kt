package com.gitz.oneclickcleaner

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.text.format.Formatter
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.ArrayDeque
import kotlin.concurrent.thread

class StorageScannerActivity : Activity() {
    private val blue = Color.rgb(36, 111, 235)
    private val ink = Color.rgb(24, 35, 56)
    private val muted = Color.rgb(112, 125, 145)
    private lateinit var status: TextView
    private lateinit var results: LinearLayout
    private var selectedTree: Uri? = null
    private val requestTree = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(20))
            setBackgroundColor(Color.WHITE)
        }
        root.addView(TextView(this).apply {
            text = "Pemindai Penyimpanan"
            textSize = 23f
            setTextColor(ink)
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "Pilih folder yang ingin diperiksa. Pemindaian hanya membaca nama dan ukuran file; tidak menghapus atau mengubah apa pun."
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(8), 0, dp(16))
        })
        root.addView(Button(this).apply {
            text = "PILIH FOLDER UNTUK DIPINDAI"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
            setOnClickListener { openFolderPicker() }
        }, LinearLayout.LayoutParams(-1, dp(52)))
        status = TextView(this).apply {
            text = "Belum ada folder dipilih."
            textSize = 14f
            setTextColor(ink)
            setPadding(0, dp(16), 0, dp(10))
        }
        root.addView(status)
        results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(results)
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun openFolderPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        startActivityForResult(intent, requestTree)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != requestTree || resultCode != RESULT_OK) return
        val tree = data?.data ?: return
        val flags = (data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION))
        try { contentResolver.takePersistableUriPermission(tree, flags) } catch (_: Exception) {}
        selectedTree = tree
        scanFolder(tree)
    }

    private fun scanFolder(tree: Uri) {
        status.text = "Memindai folder…"
        results.removeAllViews()
        thread {
            val files = ArrayList<FoundFile>()
            var folders = 0
            var visited = 0
            val queue = ArrayDeque<Uri>()
            try {
                val rootId = DocumentsContract.getTreeDocumentId(tree)
                queue.add(DocumentsContract.buildDocumentUriUsingTree(tree, rootId))
                while (queue.isNotEmpty() && visited < 10000) {
                    val folder = queue.removeFirst()
                    val folderId = DocumentsContract.getDocumentId(folder)
                    val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, folderId)
                    val projection = arrayOf(
                        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                        DocumentsContract.Document.COLUMN_MIME_TYPE,
                        DocumentsContract.Document.COLUMN_SIZE
                    )
                    contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                        val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                        val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                        val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                        val sizeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                        while (cursor.moveToNext() && visited < 10000) {
                            visited++
                            val id = cursor.getString(idCol) ?: continue
                            val name = if (nameCol >= 0) cursor.getString(nameCol) ?: "Tanpa nama" else "Tanpa nama"
                            val mime = if (mimeCol >= 0) cursor.getString(mimeCol) else null
                            val childUri = DocumentsContract.buildDocumentUriUsingTree(tree, id)
                            if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                                folders++
                                queue.add(childUri)
                            } else {
                                val size = if (sizeCol >= 0 && !cursor.isNull(sizeCol)) cursor.getLong(sizeCol).coerceAtLeast(0L) else 0L
                                files.add(FoundFile(name, size))
                            }
                        }
                    }
                }
                val totalBytes = files.sumOf { it.size }
                val largest = files.sortedByDescending { it.size }.take(50)
                runOnUiThread {
                    status.text = "Selesai: $folders folder • ${files.size} file • total terukur ${Formatter.formatFileSize(this, totalBytes)}" +
                        if (visited >= 10000) "\nBatas pemindaian 10.000 item tercapai; hasil mungkin belum mencakup seluruh folder." else ""
                    results.addView(TextView(this).apply {
                        text = "50 file terbesar (atau semua jika kurang dari 50)"
                        textSize = 17f
                        setTextColor(ink)
                        setTypeface(null, android.graphics.Typeface.BOLD)
                        setPadding(0, dp(10), 0, dp(8))
                    })
                    if (largest.isEmpty()) {
                        results.addView(label("Tidak ada file yang terbaca di folder ini."))
                    } else {
                        largest.forEachIndexed { index, file ->
                            results.addView(label("${index + 1}. ${file.name}\n${Formatter.formatFileSize(this, file.size)}"))
                            if (index < largest.lastIndex) results.addView(View(this).apply {
                                setBackgroundColor(Color.rgb(230, 235, 243))
                            }, LinearLayout.LayoutParams(-1, dp(1)))
                        }
                    }
                    results.addView(TextView(this).apply {
                        text = "Catatan: file besar belum tentu sampah. Hasil ini hanya membantu menemukan pemakan ruang. Tidak ada file yang dihapus."
                        textSize = 12f
                        setTextColor(muted)
                        setPadding(0, dp(16), 0, dp(8))
                    })
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Pemindaian gagal. Coba pilih folder lain atau periksa izin akses folder."
                    Toast.makeText(this, "Folder tidak dapat dibaca.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 14f
        setTextColor(ink)
        setPadding(dp(8), dp(10), dp(8), dp(10))
    }

    private data class FoundFile(val name: String, val size: Long)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
