package com.example.nexus

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class FiveActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_five)

        val btnBack = findViewById<ImageButton>(R.id.imageButton55)

        btnBack.setOnClickListener {

            finish()
        }
    }
}