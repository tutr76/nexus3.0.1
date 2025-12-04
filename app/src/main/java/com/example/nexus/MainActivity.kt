package com.example.nexus

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.nexus.data.AppDatabase
import com.example.nexus.data.User
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnRegister = findViewById(R.id.btnRegister)
    }

    private fun setupClickListeners() {
        btnRegister.setOnClickListener {
            registerUser()
        }
    }

    private fun registerUser() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        if (validateInput(name, email, password, confirmPassword)) {
            lifecycleScope.launch {
                try {
                    val database = AppDatabase.getDatabase(applicationContext)
                    val userDao = database.userDao()

                    
                    val emailExists = userDao.checkEmailExists(email)

                    if (emailExists) {
                        runOnUiThread {
                            showToast("Email уже зарегистрирован")
                        }
                        return@launch
                    }

                    
                    val user = User(
                        fullName = name,
                        email = email,
                        password = password
                    )

                    
                    val userId = userDao.insert(user)

                    runOnUiThread {
                        showToast("Успешно! ID: $userId")

                        
                        val intent = Intent(this@MainActivity, NineActivity::class.java).apply {
                            putExtra("USER_NAME", name)
                            putExtra("USER_EMAIL", email)
                        }
                        startActivity(intent)
                        finish()
                    }

                } catch (e: Exception) {
                    runOnUiThread {
                        showToast("Ошибка: ${e.message}")
                    }
                }
            }
        }
    }

    private fun validateInput(name: String, email: String, password: String, confirmPassword: String): Boolean {
        if (name.isEmpty()) {
            showToast("Введите имя")
            return false
        }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Введите корректный email")
            return false
        }
        if (password.isEmpty() || password.length < 6) {
            showToast("Пароль должен быть не менее 6 символов")
            return false
        }
        if (password != confirmPassword) {
            showToast("Пароли не совпадают")
            return false
        }
        return true
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}