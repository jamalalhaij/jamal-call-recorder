package com.jamalmods.callrecorder
import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.media.MediaRecorder
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.view.*
import android.widget.Button
import android.widget.Toast
import androidx.core.app.NotificationCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class FloatingBubbleService : Service() {
    private var windowManager: WindowManager? = null
    private var bubbleView: Button? = null
    private var mediaRecorder: MediaRecorder? = null
    private var isRecording = false

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()
        showFloatingBubble()
    }

    private fun startForegroundNotification() {
        val channelId = "jamal_call_rec"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val chan = NotificationChannel(channelId, "تسجيل المكالمات", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(chan)
        }
        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("مسجل مكالمات جمال")
            .setContentText("الزر العائم نشط الآن")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()
        startForeground(1, notification)
    }

    private fun showFloatingBubble() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val btn = Button(this).apply {
            text = "تسجيل"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#1E88E5"))
            }
            setOnClickListener { toggleRecording(this) }
        }

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

        val params = WindowManager.LayoutParams(
            180, 180, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 300
        }

        var initialX = 0; var initialY = 0; var initialTouchX = 0f; var initialTouchY = 0f
        btn.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x; initialY = params.y
                    initialTouchX = event.rawX; initialTouchY = event.rawY
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager?.updateViewLayout(v, params)
                    true
                }
                else -> false
            }
        }

        bubbleView = btn
        try { windowManager?.addView(bubbleView, params) } catch (_: Exception) {}
    }

    private fun toggleRecording(btn: Button) {
        if (isRecording) {
            stopRecording()
            btn.text = "تسجيل"
            (btn.background as GradientDrawable).setColor(Color.parseColor("#1E88E5"))
        } else {
            startRecording()
            if (isRecording) {
                btn.text = "إيقاف"
                (btn.background as GradientDrawable).setColor(Color.parseColor("#E53935"))
            }
        }
    }

    private fun startRecording() {
        try {
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), "JamalRecords")
            if (!dir.exists()) dir.mkdirs()
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val outFile = File(dir, "Call_$timeStamp.m4a")

            mediaRecorder = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(this) else @Suppress("DEPRECATION") MediaRecorder()).apply {
                setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            isRecording = true
            Toast.makeText(this, "بدأ التسجيل...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "خطأ في التسجيل: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun stopRecording() {
        try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
            Toast.makeText(this, "تم حفظ المكالمة في Music/JamalRecords", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {}
        mediaRecorder = null
        isRecording = false
    }

    override fun onDestroy() {
        if (isRecording) stopRecording()
        bubbleView?.let { try { windowManager?.removeView(it) } catch (_: Exception) {} }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
