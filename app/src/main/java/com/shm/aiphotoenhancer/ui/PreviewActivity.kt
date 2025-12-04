package com.shm.aiphotoenhancer.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.shm.aiphotoenhancer.databinding.ActivityPreviewBinding
import com.shm.aiphotoenhancer.utils.FileUtils
import com.google.android.material.snackbar.Snackbar

class PreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPreviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val bitmap = TempStorage.enhancedBitmap
        val originalUri = TempStorage.originalUri

        if (bitmap != null && originalUri != null) {
            binding.ivOriginal.load(originalUri)
            binding.ivEnhanced.setImageBitmap(bitmap)
        }

        binding.btnSave.setOnClickListener {
            if (bitmap != null) {
                val success = FileUtils.saveBitmapToGallery(this, bitmap, "Enhanced_${System.currentTimeMillis()}")
                val msg = if (success) "Saved to Gallery!" else "Failed to save"
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) TempStorage.enhancedBitmap = null
    }
}