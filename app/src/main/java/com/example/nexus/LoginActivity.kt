package com.example.nexus

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.nexus.data.AppDatabase
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: Button
    private lateinit var btnRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        initViews()
        setupClickListeners()


        checkIfUserLoggedIn()
    }

    private fun initViews() {
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.bttnLogin)
        btnRegister = findViewById(R.id.btnRegister)
    }

    private fun setupClickListeners() {
        btnLogin.setOnClickListener {
            loginUser()
        }

        btnRegister.setOnClickListener {

            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loginUser() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (validateInput(email, password)) {
            lifecycleScope.launch {
                try {
                    val database = AppDatabase.getDatabase(applicationContext)
                    val userDao = database.userDao()


                    val user = userDao.getUserByEmail(email)

                    if (user == null) {
                        runOnUiThread {
                            showToast("Пользователь не найден")
                        }
                        return@launch
                    }


                    if (user.password != password) {
                        runOnUiThread {
                            showToast("Неверный пароль")
                        }
                        return@launch
                    }


                    runOnUiThread {
                        showToast("Вход выполнен успешно!")


                        saveUserSession(user.id, user.fullName, user.email)


                        val intent = Intent(this@LoginActivity, NineActivity::class.java).apply {
                            putExtra("USER_ID", user.id)
                            putExtra("USER_NAME", user.fullName)
                            putExtra("USER_EMAIL", user.email)
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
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

    private fun validateInput(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            showToast("Введите email")
            return false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Введите корректный email")
            return false
        }

        if (password.isEmpty()) {
            showToast("Введите пароль")
            return false
        }

        if (password.length < 6) {
            showToast("Пароль должен быть не менее 6 символов")
            return false
        }

        return true
    }

    private fun checkIfUserLoggedIn() {

        val sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE)
        val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)

        if (isLoggedIn) {
            val userId = sharedPreferences.getLong("user_id", -1)
            val userName = sharedPreferences.getString("user_name", "")
            val userEmail = sharedPreferences.getString("user_email", "")

            if (userId != -1L) {
                val intent = Intent(this, NineActivity::class.java).apply {
                    putExtra("USER_ID", userId)
                    putExtra("USER_NAME", userName)
                    putExtra("USER_EMAIL", userEmail)
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
                finish()
            }
        }
    }

    private fun saveUserSession(userId: Long, userName: String, userEmail: String) {
        val sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        editor.putBoolean("is_logged_in", true)
        editor.putLong("user_id", userId)
        editor.putString("user_name", userName)
        editor.putString("user_email", userEmail)
        editor.apply()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }


    companion object {
        fun logout(context: AppCompatActivity) {
            val sharedPreferences = context.getSharedPreferences("user_session", MODE_PRIVATE)
            val editor = sharedPreferences.edit()
            editor.clear()
            editor.apply()

            val intent = Intent(context, LoginActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            context.finish()
        }
    }
}