package com.shm.aiphotoenhancer.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.shm.aiphotoenhancer.databinding.ActivityMainBinding
import com.shm.aiphotoenhancer.utils.FileUtils
import com.google.android.material.snackbar.Snackbar

// Singleton to pass data between activities efficiently
object TempStorage {
    var enhancedBitmap: android.graphics.Bitmap? = null
    var originalUri: Uri? = null
}

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ImageViewModel by viewModels()
    private var currentImageUri: Uri? = null

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            currentImageUri = uri
            binding.ivSelected.load(uri)
            binding.tvPlaceholder.visibility = View.GONE
            binding.btnEnhance.isEnabled = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSelect.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnEnhance.setOnClickListener {
            currentImageUri?.let { uri ->
                val file = FileUtils.uriToFile(this, uri)
                if (file != null) {
                    viewModel.uploadImage(file)
                } else {
                    Snackbar.make(binding.root, "Error processing file", Snackbar.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnEnhance.isEnabled = !isLoading
            binding.btnSelect.isEnabled = !isLoading
        }

        viewModel.error.observe(this) { error ->
            if (error != null) Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
        }

        viewModel.enhancedImage.observe(this) { bitmap ->
            if (bitmap != null) {
                TempStorage.enhancedBitmap = bitmap
                TempStorage.originalUri = currentImageUri
                startActivity(Intent(this, PreviewActivity::class.java))
            }
        }
    }
}