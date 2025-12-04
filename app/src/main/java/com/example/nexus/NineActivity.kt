package com.example.nexus

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.nexus.data.AppDatabase
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NineActivity : AppCompatActivity() {

    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var btnEditProfile: MaterialButton
    private lateinit var btnLogout: MaterialButton
    private lateinit var imageButton53: ImageButton
    private lateinit var imageButton191: ImageButton
    private lateinit var imageButton393: ImageButton
    private lateinit var imageButton292: ImageButton
    private lateinit var ivAvatar: ImageView
    private lateinit var currentUserEmail: String

    private var currentPhotoPath: String? = null
    private val cameraPermission = Manifest.permission.CAMERA
    private val storagePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && currentPhotoPath != null) {
            val file = File(currentPhotoPath!!)
            if (file.exists()) {
                saveAvatarToLocalStorage(file)
            }
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            saveImageFromGallery(it)
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            showAvatarSelectionDialog()
        } else {
            Toast.makeText(this, "Нужны разрешения для доступа к камере и галерее", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nine)

        initViews()

        val userName = intent.getStringExtra("USER_NAME") ?: "User name"
        val userEmail = intent.getStringExtra("USER_EMAIL") ?: "email@example.com"
        currentUserEmail = userEmail

        tvUserName.text = userName
        tvUserEmail.text = userEmail

        loadUserInfo(userEmail)
        loadSavedAvatar()
        setupClickListeners()
    }

    private fun initViews() {
        tvUserName = findViewById(R.id.tvUserName)
        tvUserEmail = findViewById(R.id.tvUserEmail)
        btnEditProfile = findViewById(R.id.btnEditProfile)
        btnLogout = findViewById(R.id.btnLogout)
        imageButton53 = findViewById(R.id.imageButton53)
        imageButton393 = findViewById(R.id.imageButton393)
        imageButton191 = findViewById(R.id.imageButton191)
        imageButton292 = findViewById(R.id.imageButton292)
        ivAvatar = findViewById(R.id.ivAvatar)

        ivAvatar.setOnClickListener {
            if (checkPermissions()) {
                showAvatarSelectionDialog()
            } else {
                requestPermissions()
            }
        }
    }

    private fun checkPermissions(): Boolean {
        val cameraGranted = ContextCompat.checkSelfPermission(this, cameraPermission) == PackageManager.PERMISSION_GRANTED
        val storageGranted = ContextCompat.checkSelfPermission(this, storagePermission) == PackageManager.PERMISSION_GRANTED
        return cameraGranted && storageGranted
    }

    private fun requestPermissions() {
        permissionLauncher.launch(arrayOf(cameraPermission, storagePermission))
    }

    private fun showAvatarSelectionDialog() {
        val options = mutableListOf<String>()

        val cameraAvailable = packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
        if (cameraAvailable) {
            options.add("Сделать фото")
        }

        options.add("Выбрать из галереи")
        options.add("Отмена")

        AlertDialog.Builder(this)
            .setTitle("Выберите аватарку")
            .setItems(options.toTypedArray()) { dialog, which ->
                when {
                    which == 0 && cameraAvailable -> openCamera()
                    which == 0 && !cameraAvailable -> openGallery()
                    which == 1 && cameraAvailable -> openGallery()
                    which == 1 && !cameraAvailable -> dialog.dismiss()
                    else -> dialog.dismiss()
                }
            }
            .setCancelable(true)
            .show()
    }

    private fun openCamera() {
        try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            val imageFile = File.createTempFile(
                "JPEG_${timeStamp}_",
                ".jpg",
                storageDir
            )

            currentPhotoPath = imageFile.absolutePath
            val photoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.provider",
                imageFile
            )

            cameraLauncher.launch(photoUri)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка при открытии камеры", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    private fun saveImageFromGallery(uri: Uri) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream.close()

                    val fileName = "avatar_${currentUserEmail.hashCode()}.jpg"
                    val file = File(filesDir, fileName)

                    FileOutputStream(file).use { fos ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                    }

                    val sharedPrefs = getSharedPreferences("user_avatars", MODE_PRIVATE)
                    val editor = sharedPrefs.edit()
                    editor.putString("${currentUserEmail}_path", file.absolutePath)
                    editor.apply()

                    withContext(Dispatchers.Main) {
                        ivAvatar.setImageBitmap(bitmap)
                        Toast.makeText(this@NineActivity, "Аватарка сохранена", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@NineActivity, "Ошибка при сохранении", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun saveAvatarToLocalStorage(imageFile: File) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
                if (bitmap != null) {
                    val fileName = "avatar_${currentUserEmail.hashCode()}.jpg"
                    val destinationFile = File(filesDir, fileName)

                    FileOutputStream(destinationFile).use { fos ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                    }

                    val sharedPrefs = getSharedPreferences("user_avatars", MODE_PRIVATE)
                    val editor = sharedPrefs.edit()
                    editor.putString("${currentUserEmail}_path", destinationFile.absolutePath)
                    editor.apply()

                    withContext(Dispatchers.Main) {
                        ivAvatar.setImageBitmap(bitmap)
                        Toast.makeText(this@NineActivity, "Аватарка сохранена", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@NineActivity, "Ошибка при сохранении", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadUserInfo(email: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val database = AppDatabase.getDatabase(applicationContext)
                val userDao = database.userDao()
                val user = userDao.getUserByEmail(email)

                if (user != null) {
                    withContext(Dispatchers.Main) {
                        tvUserName.text = user.fullName
                        tvUserEmail.text = user.email
                        currentUserEmail = user.email
                        loadSavedAvatar()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun loadSavedAvatar() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val sharedPrefs = getSharedPreferences("user_avatars", MODE_PRIVATE)
                val avatarPath = sharedPrefs.getString("${currentUserEmail}_path", null)

                avatarPath?.let { path ->
                    val file = File(path)
                    if (file.exists()) {
                        val bitmap = BitmapFactory.decodeFile(path)
                        withContext(Dispatchers.Main) {
                            ivAvatar.setImageBitmap(bitmap)
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            ivAvatar.setImageResource(R.drawable.avatar_background)
                        }
                    }
                } ?: run {
                    withContext(Dispatchers.Main) {
                        ivAvatar.setImageResource(R.drawable.avatar_background)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    ivAvatar.setImageResource(R.drawable.avatar_background)
                }
            }
        }
    }

    private fun setupClickListeners() {
        btnLogout.setOnClickListener {
            logout()
        }

        btnEditProfile.setOnClickListener {
            Toast.makeText(this, "Редактирование профиля (в разработке)", Toast.LENGTH_SHORT).show()
        }

        imageButton53.setOnClickListener {
            startActivity(Intent(this, SecondActivity::class.java))
        }

        imageButton393.setOnClickListener {
            startActivity(Intent(this, SecondActivity::class.java))
        }

        imageButton191.setOnClickListener {
            startActivity(Intent(this, ActivityEight::class.java))
        }

        imageButton292.setOnClickListener {
            startActivity(Intent(this, SeventhActivity::class.java))
        }
    }

    private fun logout() {
        clearSession()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun clearSession() {
        val sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()
    }
}