package com.jamalmods.callrecorder
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "مسجل مكالمات جمال (Jamal Mods)"
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 48)
        }

        val btnPerms = Button(this).apply {
            text = "1. منح صلاحيات الميكروفون والهاتف"
            setOnClickListener { requestBasicPermissions() }
        }

        val btnOverlay = Button(this).apply {
            text = "2. تفعيل الظهور فوق التطبيقات (الزر العائم)"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
            }
        }

        val btnAcc = Button(this).apply {
            text = "3. تفعيل خدمة إمكانية الوصول (مهم جداً)"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }

        val btnTest = Button(this).apply {
            text = "تجربة إظهار الزر العائم الآن"
            setOnClickListener {
                ContextCompat.startForegroundService(this@MainActivity, Intent(this@MainActivity, FloatingBubbleService::class.java))
            }
        }

        layout.addView(title)
        layout.addView(btnPerms)
        layout.addView(btnOverlay)
        layout.addView(btnAcc)
        layout.addView(btnTest)
        setContentView(layout)
    }

    private fun requestBasicPermissions() {
        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.READ_PHONE_STATE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        ActivityCompat.requestPermissions(this, perms.toTypedArray(), 100)
    }
}
