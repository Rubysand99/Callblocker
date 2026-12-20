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
import android.widget.Toast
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
            setOnClickListener { saveAllowList(showMessage = true) }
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

    override fun onPause() {
        super.onPause()
        // Không để mất nội dung đang gõ khi thoát app mà chưa bấm Lưu
        saveAllowList(showMessage = false)
    }

    private fun saveAllowList(showMessage: Boolean) {
        val text = allowEdit.text.toString()
        prefs.allowListText = text
        if (!showMessage) return
        val entries = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val ignored = entries.filterNot { NumberRules.isValidAllowEntry(it) }
        val msg = if (ignored.isEmpty()) {
            "Đã lưu ${entries.size} mục"
        } else {
            "Đã lưu. Bỏ qua mục quá ngắn (cần ít nhất ${NumberRules.MIN_ALLOW_LENGTH} chữ số): " +
                ignored.joinToString(", ")
        }
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }

    private fun refresh() {
        status.text = if (hasRole()) "✅ Đã bật bảo vệ" else "⚠️ Chưa bật: bấm nút bên dưới và chọn app này"
        val lines = prefs.logLines()
        logView.text = if (lines.isEmpty()) "(chưa có)" else lines.joinToString("\n") { line ->
            val parts = line.split("|", limit = 2)
            val time = parts.getOrNull(0)?.toLongOrNull()
            if (time == null || parts.size < 2) line
            else DateFormat.format("dd/MM HH:mm", Date(time)).toString() + "  " + parts[1]
        }
    }

    private fun hasRole(): Boolean {
        val rm = getSystemService(RoleManager::class.java)
        return rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
            rm.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
    }

    private fun requestScreeningRole() {
        val rm = getSystemService(RoleManager::class.java)
        when {
            !rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) ->
                Toast.makeText(
                    this,
                    "Máy này không hỗ trợ ứng dụng lọc cuộc gọi. Cần Android 10 trở lên.",
                    Toast.LENGTH_LONG
                ).show()
            rm.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) -> {
                Toast.makeText(this, "Đã bật bảo vệ rồi", Toast.LENGTH_SHORT).show()
                if (prefs.allowContacts) requestContactsPermission()
            }
            else -> {
                // Quyền danh bạ được xin sau, trong onActivityResult, để hai hộp thoại không chồng nhau
                @Suppress("DEPRECATION")
                startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), REQ_ROLE)
            }
        }
    }

    private fun requestContactsPermission() {
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), REQ_CONTACTS)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        refresh()
        if (requestCode == REQ_ROLE && hasRole() && prefs.allowContacts) requestContactsPermission()
    }

    private companion object {
        const val REQ_ROLE = 1
        const val REQ_CONTACTS = 2
    }
}
