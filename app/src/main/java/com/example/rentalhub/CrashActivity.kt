package com.example.rentalhub

import android.app.Activity
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView

class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val log = intent.getStringExtra("CRASH_LOG") ?: "No log provided"
        val textView = TextView(this).apply {
            text = "APP CRASHED:\n\n$log"
            setPadding(32, 32, 32, 32)
            setTextIsSelectable(true)
        }
        val scrollView = ScrollView(this).apply {
            addView(textView)
        }
        setContentView(scrollView)
    }
}
