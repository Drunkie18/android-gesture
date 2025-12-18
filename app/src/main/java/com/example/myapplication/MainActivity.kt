package com.example.myapplication // <--- This must match your project!

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Loads your new XML layout

        val button = findViewById<Button>(R.id.btnStartService)
        button.setOnClickListener {
            // This starts your service when the button is clicked
            val intent = Intent(this, GestureService::class.java)
            startForegroundService(intent)
        }
    }

}