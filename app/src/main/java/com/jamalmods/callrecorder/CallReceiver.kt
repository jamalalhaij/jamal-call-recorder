package com.jamalmods.callrecorder
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat

class CallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            val serviceIntent = Intent(context, FloatingBubbleService::class.java)
            when (state) {
                TelephonyManager.EXTRA_STATE_OFFHOOK, TelephonyManager.EXTRA_STATE_RINGING -> {
                    ContextCompat.startForegroundService(context, serviceIntent)
                }
                TelephonyManager.EXTRA_STATE_IDLE -> {
                    context.stopService(serviceIntent)
                }
            }
        }
    }
}
