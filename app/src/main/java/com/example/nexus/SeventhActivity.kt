package com.example.nexus

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity


class SeventhActivity : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seven)
        findViewById<ImageButton>(R.id.imageButton333).setOnClickListener {
            val intent = Intent(this, SecondActivity::class.java)
            startActivity(intent)
        }
        findViewById<ImageButton>(R.id.imageButton444).setOnClickListener {
            val intent = Intent(this, NineActivity::class.java)
            startActivity(intent)
        }
        findViewById<ImageButton>(R.id.imageButton111).setOnClickListener {
            val intent = Intent(this, ActivityEight::class.java)
            startActivity(intent)
        }
        val btnBack = findViewById<ImageButton>(R.id.imageButton998)

        btnBack.setOnClickListener {

            finish()
        }
    }
}