
package com.gallerypro5.app

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.MediaStore
import android.net.Uri
import android.widget.TextView
import android.widget.Button
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.GridLayoutManager

class MainActivity : Activity() {

    private lateinit var recycler: RecyclerView
    private lateinit var count: TextView

    private fun permissions(): Array<String> {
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

        setContentView(R.layout.activity_main)

        recycler = findViewById(R.id.galleryRecycler)
        count = findViewById(R.id.mediaCount)

        recycler.layoutManager = GridLayoutManager(this, 2)

        val albumsButton: Button = findViewById(R.id.openAlbums)

        albumsButton.setOnClickListener {
            startActivity(
                Intent(this, AlbumActivity::class.java)
            )
        }

        checkAccess()
    }

    private fun checkAccess() {
        val missing = permissions().filter {
            checkSelfPermission(it) !=
                PackageManager.PERMISSION_GRANTED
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
        results: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, results
        )

        if (requestCode == 100) {
            if (results.any {
                it == PackageManager.PERMISSION_GRANTED
            }) {
                loadMedia()
            } else {
                count.text = "Please allow media access."
            }
        }
    }

    private fun loadMedia() {
        val items = mutableListOf<MediaItem>()

        readImages(items)
        readVideos(items)

        count.text = "Photos & Videos: ${items.size}"
        recycler.adapter = MediaAdapter(items)
    }

    private fun readImages(items: MutableList<MediaItem>) {
        val collection =
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )

        contentResolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->

            val idColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Images.Media._ID
            )

            val nameColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Images.Media.DISPLAY_NAME
            )

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val name = cursor.getString(nameColumn) ?: "Photo"
                val uri = Uri.withAppendedId(collection, id)

                items.add(MediaItem(uri, name, false))
            }
        }
    }

    private fun readVideos(items: MutableList<MediaItem>) {
        val collection =
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME
        )

        contentResolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )?.use { cursor ->

            val idColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Video.Media._ID
            )

            val nameColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Video.Media.DISPLAY_NAME
            )

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val name = cursor.getString(nameColumn) ?: "Video"
                val uri = Uri.withAppendedId(collection, id)

                items.add(MediaItem(uri, name, true))
            }
        }
    }
}
