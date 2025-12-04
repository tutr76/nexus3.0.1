package com.example.nexus

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class ActivityEight: AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_eight)
        findViewById<ImageButton>(R.id.imageButton303).setOnClickListener {
            val intent = Intent(this, SecondActivity::class.java)
            startActivity(intent)
        }
        findViewById<ImageButton>(R.id.imageButton404).setOnClickListener {
            val intent = Intent(this, NineActivity::class.java)
            startActivity(intent)
        }
        findViewById<ImageButton>(R.id.imageButton202).setOnClickListener {
            val intent = Intent(this, SeventhActivity::class.java)
            startActivity(intent)
        }
        val btnBack = findViewById<ImageButton>(R.id.imageButton52)

        btnBack.setOnClickListener {

            finish()
        }
    }
}