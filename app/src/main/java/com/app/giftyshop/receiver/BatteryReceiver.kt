package com.app.giftyshop.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class BatteryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED ->
                Toast.makeText(context, "تم توصيل الشاحن", Toast.LENGTH_SHORT).show()
            Intent.ACTION_POWER_DISCONNECTED ->
                Toast.makeText(context, "تم فصل الشاحن", Toast.LENGTH_SHORT).show()
        }
    }
}
