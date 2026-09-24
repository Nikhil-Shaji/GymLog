package com.gymlog.app.service

import android.app.Service
import android.content.Intent
import android.os.IBinder

class RestTimerService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
}
