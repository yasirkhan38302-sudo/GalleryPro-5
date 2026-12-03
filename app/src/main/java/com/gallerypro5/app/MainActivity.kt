
package com.gallerypro5.app

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.content.pm.PackageManager
import android.Manifest
import android.provider.MediaStore
import android.widget.TextView
import android.widget.LinearLayout

class MainActivity : Activity() {

    private lateinit var output: TextView

    private fun requiredPermissions(): Array<String> {
        return when {
            Build.VERSION.SDK_INT >= 34 -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
            Build.VERSION.SDK_INT >= 33 -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            )
            else -> arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(24, 40, 24, 24)

        output = TextView(this)
        output.textSize = 18f
        output.text = "Gallery Pro 5\nChecking permissions..."

        layout.addView(output)
        setContentView(layout)

        checkPermissions()
    }

    private fun checkPermissions() {
        val permissions = requiredPermissions()

        val missing = permissions.filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isEmpty()) {
            loadMedia()
        } else {
            requestPermissions(missing.toTypedArray(), 100)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        if (requestCode == 100) {
            if (grantResults.isNotEmpty() &&
                grantResults.any {
                    it == PackageManager.PERMISSION_GRANTED
                }) {
                loadMedia()
            } else {
                output.text = "Media permission is required."
            }
        }
    }

    private fun loadMedia() {
        val items = mutableListOf<String>()

        val imageUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val videoUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.MediaColumns.DISPLAY_NAME
        )

        try {
            contentResolver.query(
                imageUri, projection, null, null,
                "${MediaStore.MediaColumns.DATE_ADDED} DESC"
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    items.add(
                        "PHOTO: " + cursor.getString(0)
                    )
                }
            }

            contentResolver.query(
                videoUri, projection, null, null,
                "${MediaStore.MediaColumns.DATE_ADDED} DESC"
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    items.add(
                        "VIDEO: " + cursor.getString(0)
                    )
                }
            }

            output.text =
                "GALLERY PRO 5\n\nFound ${items.size} media files\n\n" +
                items.joinToString("\n")

        } catch (e: Exception) {
            output.text = "Unable to read media: ${e.message}"
        }
    }
}
