package com.example.prak20

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var backgroundImage: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        backgroundImage = findViewById(R.id.backgroundImage)

        findViewById<Button>(R.id.btnBrowser).setOnClickListener { openBrowser() }
        findViewById<Button>(R.id.btnYouTube).setOnClickListener { openYouTube() }
        findViewById<Button>(R.id.btnOpenImage).setOnClickListener { openImage() }
        findViewById<Button>(R.id.btnOpenImageChooser).setOnClickListener { openImageChooser() }
        findViewById<Button>(R.id.btnCall).setOnClickListener { makeCall() }
        findViewById<Button>(R.id.btnPickForBackground).setOnClickListener { pickImageForBackground() }

        requestPermissions()
    }

    private fun openBrowser() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://google.com"))
        startActivity(intent)
    }

    private fun openYouTube() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        intent.setPackage("com.google.android.youtube")
        startActivity(intent)
    }

    private fun openImage() {
        val file = copyImageFromRaw()
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)

        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, "image/*")
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        startActivity(intent)
    }

    private fun openImageChooser() {
        val file = copyImageFromRaw()
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)

        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, "image/*")
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        val chooser = Intent.createChooser(intent, "Выберите приложение для просмотра")
        startActivity(chooser)
    }

    private fun copyImageFromRaw(): File {
        val file = File(cacheDir, "photo.jpg")
        val inputStream = resources.openRawResource(R.raw.myimage)
        file.outputStream().use { output -> inputStream.copyTo(output) }
        return file
    }

    private fun makeCall() {
        val intent = Intent(Intent.ACTION_DIAL)
        intent.data = Uri.parse("tel:88005553535")
        startActivity(intent)
    }

    private val imagePickerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val uri = result.data?.data
            if (uri != null) {
                backgroundImage.setImageURI(uri)
            }
        }

    private fun pickImageForBackground() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        imagePickerLauncher.launch(intent)
    }

    private fun requestPermissions() {
        val permission = Manifest.permission.READ_MEDIA_IMAGES
        if (ContextCompat.checkSelfPermission(this, permission)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(permission), 1)
        }
    }
}