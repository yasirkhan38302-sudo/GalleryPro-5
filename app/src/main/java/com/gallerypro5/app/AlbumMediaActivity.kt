
package com.gallerypro5.app

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import android.provider.MediaStore
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.GridLayoutManager

class AlbumMediaActivity : Activity() {

    private lateinit var recycler: RecyclerView
    private lateinit var heading: TextView
    private lateinit var albumName: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        albumName = intent.getStringExtra("album_name") ?: "Album"

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(12, 18, 12, 12)
        root.setBackgroundColor(Color.rgb(16, 27, 24))

        heading = TextView(this)
        heading.text = "GALLERY PRO 5\n\n📁 $albumName"
        heading.textSize = 22f
        heading.setTextColor(0xFFD9B65D.toInt())
        heading.setPadding(10, 10, 10, 20)

        root.addView(heading)

        recycler = RecyclerView(this)
        recycler.layoutManager = GridLayoutManager(this, 2)

        root.addView(
            recycler,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)

        loadAlbumMedia()
    }

    private fun hasImageAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= 34) {
            checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) ==
                PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) ==
                PackageManager.PERMISSION_GRANTED
        } else if (Build.VERSION.SDK_INT >= 33) {
            checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED
        }
    }

    private fun hasVideoAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= 34) {
            checkSelfPermission(Manifest.permission.READ_MEDIA_VIDEO) ==
                PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) ==
                PackageManager.PERMISSION_GRANTED
        } else if (Build.VERSION.SDK_INT >= 33) {
            checkSelfPermission(Manifest.permission.READ_MEDIA_VIDEO) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED
        }
    }

    private fun loadAlbumMedia() {
        val items = mutableListOf<MediaItem>()

        if (hasImageAccess()) {
            readMedia(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                items,
                false
            )
        }

        if (hasVideoAccess()) {
            readMedia(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                items,
                true
            )
        }

        heading.text = "GALLERY PRO 5\n\n📁 $albumName\n${items.size} Items"

        recycler.adapter = MediaAdapter(items)

        if (items.isEmpty()) {
            heading.text =
                "GALLERY PRO 5\n\n📁 $albumName\n\nNo media found"
        }
    }

    private fun readMedia(
        collection: Uri,
        items: MutableList<MediaItem>,
        isVideo: Boolean
    ) {
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME
        )

        try {
            contentResolver.query(
                collection,
                projection,
                "${MediaStore.MediaColumns.BUCKET_DISPLAY_NAME} = ?",
                arrayOf(albumName),
                "${MediaStore.MediaColumns.DATE_ADDED} DESC"
            )?.use { cursor ->

                val idColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.MediaColumns._ID
                )

                val nameColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.MediaColumns.DISPLAY_NAME
                )

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val name = cursor.getString(nameColumn)
                        ?: if (isVideo) "Video" else "Photo"

                    val uri = Uri.withAppendedId(collection, id)

                    items.add(
                        MediaItem(uri, name, isVideo)
                    )
                }
            }
        } catch (e: SecurityException) {
            heading.text = "Media access is limited"
        }
    }
}
