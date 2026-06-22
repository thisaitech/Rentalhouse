package com.example.rentalhub

import android.content.Context
import android.content.Intent
import android.os.Process
import android.util.Log

class CrashHandler(private val context: Context) : Thread.UncaughtExceptionHandler {
    override fun uncaughtException(t: Thread, e: Throwable) {
        val stackTrace = Log.getStackTraceString(e)
        val intent = Intent(context, CrashActivity::class.java).apply {
            putExtra("CRASH_LOG", stackTrace)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        context.startActivity(intent)
        Process.killProcess(Process.myPid())
        System.exit(1)
    }
}
