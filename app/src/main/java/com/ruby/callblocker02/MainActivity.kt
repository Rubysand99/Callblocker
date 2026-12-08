package com.ruby.callblocker02

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.format.DateFormat
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import java.util.Date

class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var status: TextView
    private lateinit var logView: TextView
    private lateinit var allowEdit: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)

        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }

        fun text(s: String, size: Float = 16f) = TextView(this).apply {
            text = s; textSize = size; setPadding(0, pad / 2, 0, pad / 2)
        }

        root.addView(text("Chặn số đầu 02", 24f))
        status = text("")
        root.addView(status)

        root.addView(Button(this).apply {
            text = "Bật bảo vệ (cấp quyền lọc cuộc gọi)"
            setOnClickListener { requestScreeningRole() }
        })

        root.addView(Switch(this).apply {
            text = "Đang chặn số đầu 02"
            isChecked = prefs.enabled
            setOnCheckedChangeListener { _, v -> prefs.enabled = v }
        })

        root.addView(Switch(this).apply {
            text = "Cho phép số trong danh bạ"
            isChecked = prefs.allowContacts
            setOnCheckedChangeListener { _, v ->
                prefs.allowContacts = v
                if (v) requestContactsPermission()
            }
        })

        root.addView(text("Số / đầu số luôn được phép (mỗi dòng một mục, vd 024 hoặc 02838123456):", 14f))
        allowEdit = EditText(this).apply {
            setText(prefs.allowListText)
            minLines = 2
        }
        root.addView(allowEdit)
        root.addView(Button(this).apply {
            text = "Lưu danh sách cho phép"
            setOnClickListener { prefs.allowListText = allowEdit.text.toString() }
        })

        root.addView(text("Cuộc gọi đã chặn gần đây:", 14f))
        logView = text("", 14f)
        root.addView(logView)
        root.addView(Button(this).apply {
            text = "Xóa nhật ký"
            setOnClickListener { prefs.clearLog(); refresh() }
        })

        setContentView(ScrollView(this).apply {
            addView(root, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        status.text = if (hasRole()) "✅ Đã bật bảo vệ" else "⚠️ Chưa bật: bấm nút bên dưới và chọn app này"
        val lines = prefs.logLines()
        logView.text = if (lines.isEmpty()) "(chưa có)" else lines.joinToString("\n") {
            val (t, n) = it.split("|", limit = 2)
            DateFormat.format("dd/MM HH:mm", Date(t.toLong())).toString() + "  " + n
        }
    }

    private fun hasRole(): Boolean {
        val rm = getSystemService(RoleManager::class.java)
        return rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
            rm.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
    }

    private fun requestScreeningRole() {
        val rm = getSystemService(RoleManager::class.java)
        if (rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            @Suppress("DEPRECATION")
            startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), 1)
        }
        requestContactsPermission()
    }

    private fun requestContactsPermission() {
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), 2)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        refresh()
    }
}
