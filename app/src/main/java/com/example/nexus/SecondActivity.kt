package com.example.nexus

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class SecondActivity : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)




        findViewById<ImageButton>(R.id.imageButton2).setOnClickListener {
            val intent = Intent(this, SeventhActivity::class.java)
            startActivity(intent)
        }
        findViewById<ImageButton>(R.id.imageButton).setOnClickListener {
            val intent = Intent(this, ActivityEight::class.java)
            startActivity(intent)
        }
        findViewById<ImageButton>(R.id.imageButton4).setOnClickListener {
            val intent = Intent(this, NineActivity::class.java)
            startActivity(intent)
        }
    }
}



