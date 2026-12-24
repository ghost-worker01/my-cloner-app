package com.ghostworker.cloner

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.ghostworker.cloner.data.CloneRepository
import com.ghostworker.cloner.data.ClonedApp

class MainActivity : Activity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var listContainer: LinearLayout
    private var isDarkMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Tambahkan 1 contoh awal (Telegram1) jika masih kosong
        if (CloneRepository.getAll().isEmpty()) {
            CloneRepository.addClone("org.telegram.messenger", "Telegram")
        }

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 48, 40, 40)
        }

        // Bilah atas
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 32)
        }

        val titleView = TextView(this).apply {
            text = "Clone App"
            textSize = 22f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val cleanBtn = Button(this).apply {
            text = "Bersihkan"
            setOnClickListener {
                CloneRepository.clearAllCache()
                renderSlots()
                Toast.makeText(this@MainActivity, "Cache semua slot dibersihkan", Toast.LENGTH_SHORT).show()
            }
        }

        val userCenterBtn = Button(this).apply {
            text = "Pusat"
            setOnClickListener { showUserCenterDialog() }
        }

        topBar.addView(titleView)
        topBar.addView(cleanBtn)
        topBar.addView(userCenterBtn)

        // Area scroll daftar kloningan
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(listContainer)

        // Tombol tambah (+)
        val addBtn = Button(this).apply {
            text = "+ Tambah Kloningan (Slot Baru)"
            textSize = 16f
            setOnClickListener { showAddCloneDialog() }
        }

        rootLayout.addView(topBar)
        rootLayout.addView(scrollView)
        rootLayout.addView(addBtn)

        setContentView(rootLayout)
        applyTheme(titleView)
        renderSlots()
    }

    private fun applyTheme(titleView: TextView) {
        val bg = if (isDarkMode) Color.parseColor("#121212") else Color.parseColor("#F4F6FA")
        val fg = if (isDarkMode) Color.WHITE else Color.parseColor("#1A1C1E")
        rootLayout.setBackgroundColor(bg)
        titleView.setTextColor(fg)
    }

    private fun renderSlots() {
        listContainer.removeAllViews()
        val cardBg = if (isDarkMode) Color.parseColor("#1E1E1E") else Color.WHITE
        val textColor = if (isDarkMode) Color.WHITE else Color.parseColor("#1A1C1E")
        val subColor = if (isDarkMode) Color.parseColor("#B0B0B0") else Color.parseColor("#5F6368")

        CloneRepository.getAll().forEach { app ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(36, 28, 36, 28)
                background = GradientDrawable().apply {
                    setColor(cardBg)
                    cornerRadius = 24f
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 24) }
                setOnClickListener { showSlotDetailDialog(app) }
            }

            val nameTv = TextView(this).apply {
                text = "${app.label}  (user_${app.userId})"
                textSize = 17f
                setTextColor(textColor)
            }

            val deviceTv = TextView(this).apply {
                text = "HP: ${app.deviceProfile.brand} ${app.deviceProfile.model} | ID: ${app.deviceProfile.androidId}"
                textSize = 12f
                setTextColor(subColor)
            }

            val proxyTv = TextView(this).apply {
                text = "Proxy: ${app.proxyConfig.type} ${app.proxyConfig.host}:${app.proxyConfig.port}"
                textSize = 12f
                setTextColor(Color.parseColor("#1A73E8"))
            }

            card.addView(nameTv)
            card.addView(deviceTv)
            card.addView(proxyTv)
            listContainer.addView(card)
        }
    }

    private fun showAddCloneDialog() {
        val apps = arrayOf("Telegram", "WhatsApp", "Instagram", "Facebook", "TikTok")
        val pkgs = arrayOf(
            "org.telegram.messenger",
            "com.whatsapp",
            "com.instagram.android",
            "com.facebook.katana",
            "com.zhiliaoapp.musically"
        )
        AlertDialog.Builder(this)
            .setTitle("Pilih Aplikasi untuk Dikloning")
            .setItems(apps) { _, which ->
                val created = CloneRepository.addClone(pkgs[which], apps[which])
                renderSlots()
                Toast.makeText(
                    this,
                    "${created.label} dibuat (port ${created.proxyConfig.port})",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    private fun showSlotDetailDialog(app: ClonedApp) {
        val info = """
            Paket: ${app.packageName}
            Slot: user_${app.userId}
            
            [Identitas Perangkat Unik]
            Brand: ${app.deviceProfile.brand}
            Model: ${app.deviceProfile.model}
            Android ID: ${app.deviceProfile.androidId}
            MAC: ${app.deviceProfile.macAddress}
            
            [Jaringan & Proxy]
            Tipe: ${app.proxyConfig.type}
            Alamat: ${app.proxyConfig.host}:${app.proxyConfig.port}
            
            (Mesin virtualisasi Bcore akan dihubungkan ke profil ini di tahap berikutnya)
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle(app.label)
            .setMessage(info)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showUserCenterDialog() {
        val items = arrayOf(
            "Aplikasi Berjalan (${CloneRepository.getAll().size} slot terdaftar)",
            "Perbaiki Runtime (Reset Cache)",
            if (isDarkMode) "Matikan Mode Malam" else "Aktifkan Mode Malam"
        )
        AlertDialog.Builder(this)
            .setTitle("Pusat Pengguna")
            .setItems(items) { _, which ->
                when (which) {
                    1 -> {
                        CloneRepository.clearAllCache()
                        renderSlots()
                        Toast.makeText(this, "Runtime diperbaiki", Toast.LENGTH_SHORT).show()
                    }
                    2 -> {
                        isDarkMode = !isDarkMode
                        recreate()
                    }
                }
            }
            .show()
    }
}
