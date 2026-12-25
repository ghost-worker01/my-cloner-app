package com.ghostworker.cloner

import com.ghostworker.cloner.core.BcoreBridge
import com.ghostworker.cloner.core.WireProxyRunner

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.ghostworker.cloner.data.CloneRepository
import com.ghostworker.cloner.data.ClonedApp
import com.ghostworker.cloner.data.ProfileGenerator
import com.ghostworker.cloner.data.ProxyConfig

class MainActivity : Activity() {

    private lateinit var rootLayout: LinearLayout
    private lateinit var listContainer: LinearLayout
    private lateinit var titleView: TextView
    private var isDarkMode = false

    private lateinit var wireProxyRunner: WireProxyRunner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BcoreBridge.init(this)
        wireProxyRunner = WireProxyRunner(this)

        CloneRepository.init(this)
        isDarkMode = CloneRepository.isDarkMode(this)

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setPadding(40, 36, 40, 36)
        }

        // Bilah atas
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 28)
        }

        titleView = TextView(this).apply {
            text = "Clone App"
            textSize = 22f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val cleanBtn = Button(this).apply {
            text = "Bersihkan"
            setOnClickListener {
                CloneRepository.clearAllCache(this@MainActivity)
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
        applyTheme()
        renderSlots()
    }

    private fun applyTheme() {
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

            val locTv = TextView(this).apply {
                text = "Locale: ${app.deviceProfile.locale} | TZ: ${app.deviceProfile.timeZone}"
                textSize = 12f
                setTextColor(subColor)
            }

            val wgTag = if (app.proxyConfig.wireguardConfPath.isNotBlank()) " [WG OK]" else ""
            val proxyTv = TextView(this).apply {
                text = "Proxy: ${app.proxyConfig.type} ${app.proxyConfig.host}:${app.proxyConfig.port}$wgTag"
                textSize = 12f
                setTextColor(Color.parseColor("#1A73E8"))
            }

            card.addView(nameTv)
            card.addView(deviceTv)
            card.addView(locTv)
            card.addView(proxyTv)
            listContainer.addView(card)
        }
    }

    private fun showAddCloneDialog() {
        val apps = arrayOf("Telegram", "WhatsApp", "Instagram", "Facebook", "TikTok", "Input Package Manual...")
        val pkgs = arrayOf(
            "org.telegram.messenger",
            "com.whatsapp",
            "com.instagram.android",
            "com.facebook.katana",
            "com.zhiliaoapp.musically",
            ""
        )
        AlertDialog.Builder(this)
            .setTitle("Pilih Aplikasi untuk Dikloning")
            .setItems(apps) { _, which ->
                if (which == apps.lastIndex) {
                    showCustomAppDialog()
                } else {
                    val created = CloneRepository.addClone(this, pkgs[which], apps[which])
                    renderSlots()
                    Toast.makeText(
                        this,
                        "${created.label} dibuat & disimpan (port ${created.proxyConfig.port})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .show()
    }

    private fun showCustomAppDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }
        val labelEt = EditText(this).apply { hint = "Nama Label (contoh: Shopee)" }
        val pkgEt = EditText(this).apply { hint = "Package Name (contoh: com.shopee.id)" }
        container.addView(labelEt)
        container.addView(pkgEt)

        AlertDialog.Builder(this)
            .setTitle("Tambah Aplikasi Manual")
            .setView(container)
            .setPositiveButton("Tambah") { _, _ ->
                val label = labelEt.text.toString().trim().ifEmpty { "App" }
                val pkg = pkgEt.text.toString().trim()
                if (pkg.isNotEmpty()) {
                    val created = CloneRepository.addClone(this, pkg, label)
                    renderSlots()
                    Toast.makeText(this, "${created.label} dibuat", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Package name wajib diisi", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showSlotDetailDialog(app: ClonedApp) {
        val wgStatus = if (app.proxyConfig.wireguardConfPath.isBlank()) "-" else "Tersimpan (${app.proxyConfig.wireguardConfPath.length} karakter)"
        val info = """
            Paket: ${app.packageName}
            Slot: user_${app.userId}
            
            [Identitas Perangkat Unik]
            Brand: ${app.deviceProfile.brand}
            Model: ${app.deviceProfile.model}
            Android ID: ${app.deviceProfile.androidId}
            MAC: ${app.deviceProfile.macAddress}
            Locale: ${app.deviceProfile.locale}
            TimeZone: ${app.deviceProfile.timeZone}
            
            [Jaringan & Proxy]
            Tipe: ${app.proxyConfig.type}
            Alamat: ${app.proxyConfig.host}:${app.proxyConfig.port}
            User: ${if (app.proxyConfig.username.isBlank()) "-" else app.proxyConfig.username}
            WireGuard Conf: $wgStatus
        """.trimIndent()

        val actions = arrayOf("Jalankan (WG + Klon)", "Atur Proxy / WG", "Atur Perangkat", "Hapus Slot")
        AlertDialog.Builder(this)
            .setTitle(app.label)
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> {
                        if (app.proxyConfig.wireguardConfPath.isNotBlank()) {
                            wireProxyRunner.start(app.id, app.proxyConfig.wireguardConfPath, app.proxyConfig.port)
                                .onFailure { Toast.makeText(this, "WG Error: ${it.message}", Toast.LENGTH_LONG).show() }
                        }
                        BcoreBridge.launchClone(app.packageName, 0, app.deviceProfile.toString())
                            .onSuccess { Toast.makeText(this, "Membuka ${app.label}...", Toast.LENGTH_SHORT).show() }
                            .onFailure { Toast.makeText(this, "Clone Error: ${it.message}", Toast.LENGTH_LONG).show() }
                    }
                    1 -> showEditProxyDialog(app)
                    2 -> showEditDeviceDialog(app)
                    3 -> {
                        CloneRepository.removeSlot(this, app.id)
                        renderSlots()
                        Toast.makeText(this, "${app.label} dihapus", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun showEditDeviceDialog(app: ClonedApp) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }
        val localeEt = EditText(this).apply {
            hint = "Locale (contoh: id_ID / en_US)"
            setText(app.deviceProfile.locale)
        }
        val tzEt = EditText(this).apply {
            hint = "TimeZone (contoh: Asia/Makassar)"
            setText(app.deviceProfile.timeZone)
        }
        container.addView(localeEt)
        container.addView(tzEt)

        AlertDialog.Builder(this)
            .setTitle("Perangkat - ${app.label}")
            .setView(container)
            .setPositiveButton("Simpan Lokasi") { _, _ ->
                val updated = app.deviceProfile.copy(
                    locale = localeEt.text.toString().trim().ifEmpty { "id_ID" },
                    timeZone = tzEt.text.toString().trim().ifEmpty { "Asia/Makassar" }
                )
                CloneRepository.updateDeviceProfile(this, app.id, updated)
                renderSlots()
                Toast.makeText(this, "Locale & TimeZone disimpan", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Acak Ulang ID/HP") { _, _ ->
                val fresh = ProfileGenerator.generateForSlot(app.userId + (1..9).random()).copy(
                    locale = localeEt.text.toString().trim().ifEmpty { app.deviceProfile.locale },
                    timeZone = tzEt.text.toString().trim().ifEmpty { app.deviceProfile.timeZone }
                )
                CloneRepository.updateDeviceProfile(this, app.id, fresh)
                renderSlots()
                Toast.makeText(this, "Profil perangkat ${app.label} diacak ulang", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showEditProxyDialog(app: ClonedApp) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }

        val typeEt = EditText(this).apply {
            hint = "Tipe (SOCKS5 / HTTP / WIREGUARD)"
            setText(app.proxyConfig.type)
        }
        val hostEt = EditText(this).apply {
            hint = "Host / IP (contoh: 127.0.0.1)"
            setText(app.proxyConfig.host)
        }
        val portEt = EditText(this).apply {
            hint = "Port (contoh: 1081)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(app.proxyConfig.port.toString())
        }
        val userEt = EditText(this).apply {
            hint = "Username (opsional)"
            setText(app.proxyConfig.username)
        }
        val passEt = EditText(this).apply {
            hint = "Password (opsional)"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(app.proxyConfig.password)
        }
        val wgEt = EditText(this).apply {
            hint = "Tempel isi config WireGuard (.conf) di sini (opsional)"
            minLines = 3
            maxLines = 6
            setText(app.proxyConfig.wireguardConfPath)
        }

        container.addView(typeEt)
        container.addView(hostEt)
        container.addView(portEt)
        container.addView(userEt)
        container.addView(passEt)
        container.addView(wgEt)

        AlertDialog.Builder(this)
            .setTitle("Atur Proxy / WG - ${app.label}")
            .setView(container)
            .setPositiveButton("Simpan") { _, _ ->
                val newProxy = ProxyConfig(
                    type = typeEt.text.toString().trim().ifEmpty { "SOCKS5" }.uppercase(),
                    host = hostEt.text.toString().trim().ifEmpty { "127.0.0.1" },
                    port = portEt.text.toString().trim().toIntOrNull() ?: app.proxyConfig.port,
                    username = userEt.text.toString().trim(),
                    password = passEt.text.toString().trim(),
                    wireguardConfPath = wgEt.text.toString().trim()
                )
                CloneRepository.updateProxy(this, app.id, newProxy)
                renderSlots()
                Toast.makeText(this, "Proxy ${app.label} tersimpan", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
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
                        CloneRepository.clearAllCache(this)
                        renderSlots()
                        Toast.makeText(this, "Runtime diperbaiki", Toast.LENGTH_SHORT).show()
                    }
                    2 -> {
                        isDarkMode = !isDarkMode
                        CloneRepository.setDarkMode(this, isDarkMode)
                        recreate()
                    }
                }
            }
            .show()
    }

    override fun onDestroy() {
        if (::wireProxyRunner.isInitialized) {
            wireProxyRunner.stop()
        }
        super.onDestroy()
    }
}
