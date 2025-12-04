package com.shm.aiphotoenhancer.data.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.net.URL
import java.util.concurrent.TimeUnit
import kotlin.io.encoding.Base64

class ImageRepository {

    private val API_KEY = "a698fb98d2mshd12c5a75a9fb0e2p162069jsn6e31d517e0dc"
    private val API_HOST = "ai-image-upscaler1.p.rapidapi.com"
    private val API_URL = "https://ai-image-upscaler1.p.rapidapi.com/v1"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun enhanceImage(file: File): Result<Bitmap> {
        return try {
            // 1. Validation
            if (!file.exists() || file.length() == 0L) {
                return Result.failure(Exception("File is empty or missing"))
            }

            // 2. Prepare Request
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("image", file.name, file.asRequestBody("image/jpeg".toMediaTypeOrNull()))
                .addFormDataPart("scale_factor", "4") // Ensure this matches your API requirements
                .build()

            val request = Request.Builder()
                .url(API_URL)
                .post(requestBody)
                .addHeader("X-RapidAPI-Key", API_KEY)
                .addHeader("X-RapidAPI-Host", API_HOST)
                .build()

            // 3. Execute Request
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (!response.isSuccessful || responseBody.isNullOrEmpty()) {
                return Result.failure(Exception("API Error: ${response.code} ${response.message}"))
            }

            // 4. Parse Response
            val json = JSONObject(responseBody)

            // LOGGING: Check the status code from the JSON itself
            val code = json.optInt("code", -1)
            val msg = json.optString("msg")
            if (code != 0 && code != 200) {
                // Some APIs return 200 HTTP status but an error code inside JSON
                android.util.Log.e("API_ERROR", "Server returned error logic: $msg")
            }

            // *** FIX HERE: Look for "result_base64" first ***
            var base64String = json.optString("result_base64")

            // Fallbacks just in case the API format changes slightly
            if (base64String.isEmpty()) base64String = json.optString("image_base64")
            if (base64String.isEmpty()) base64String = json.optString("base64")
            if (base64String.isEmpty()) base64String = json.optString("output_base64")

            if (base64String.isNotEmpty()) {
                // Decode Base64 to Bitmap
                val imageBytes = android.util.Base64.decode(base64String, android.util.Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

                if (bitmap != null) {
                    return Result.success(bitmap)
                } else {
                    return Result.failure(Exception("Failed to decode base64 string into Bitmap"))
                }
            }

            // Fallback: Check for URL if base64 is missing
            val imageUrl = json.optString("image_url").ifEmpty { json.optString("url") }
            if (imageUrl.isNotEmpty()) {
                val bitmap = BitmapFactory.decodeStream(URL(imageUrl).openStream())
                if (bitmap != null) return Result.success(bitmap)
            }

            Result.failure(Exception("No 'result_base64' or image URL found in response: $responseBody"))

        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}
