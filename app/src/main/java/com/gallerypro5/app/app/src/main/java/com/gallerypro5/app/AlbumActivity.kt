 
package com.gallerypro5.app

import android.app.Activity
import android.os.Bundle
import android.provider.MediaStore
import android.content.Intent
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView
import android.graphics.Color

class AlbumActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(20, 24, 20, 20)
        root.setBackgroundColor(Color.rgb(16, 27, 24))

        val heading = TextView(this)
        heading.text = "GALLERY PRO 5\n\nMY ALBUMS"
        heading.textSize = 24f
        heading.setTextColor(0xFFD9B65D.toInt())
        heading.setPadding(8, 8, 8, 24)

        root.addView(heading)

        val scroll = ScrollView(this)
        val list = LinearLayout(this)
        list.orientation = LinearLayout.VERTICAL

        scroll.addView(list)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)

        val albums = linkedMapOf<String, Int>()

        loadAlbums(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            albums
        )

        loadAlbums(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            albums
        )

        if (albums.isEmpty()) {
            addAlbumRow(list, "No albums found", 0)
        } else {
            albums.toSortedMap().forEach { (name, total) ->
                addAlbumRow(list, name, total)
            }
        }
    }

    private fun loadAlbums(
        uri: android.net.Uri,
        albums: MutableMap<String, Int>
    ) {
        val projection = arrayOf(
            MediaStore.MediaColumns.BUCKET_DISPLAY_NAME
        )

        try {
            contentResolver.query(
                uri,
                projection,
                null,
                null,
                null
            )?.use { cursor ->

                val column = cursor.getColumnIndexOrThrow(
                    MediaStore.MediaColumns.BUCKET_DISPLAY_NAME
                )

                while (cursor.moveToNext()) {
                    val name = cursor.getString(column)
                        ?: "Other"

                    albums[name] = (albums[name] ?: 0) + 1
                }
            }
        } catch (e: SecurityException) {
            // Access may be limited.
        }
    }

    private fun addAlbumRow(
        list: LinearLayout,
        name: String,
        total: Int
    ) {
        val row = TextView(this)

        row.text = "📁  $name\n      $total Photos / Videos"
        row.textSize = 17f
        row.setTextColor(Color.WHITE)
        row.setPadding(18, 22, 18, 22)
        row.setBackgroundColor(0xFF263A33.toInt())

        row.setOnClickListener {
            if (name != "No albums found") {
                val intent = Intent(
                    this,
                    AlbumMediaActivity::class.java
                )

                intent.putExtra("album_name", name)
                startActivity(intent)
            }
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.bottomMargin = 12
        list.addView(row, params)
    }
}
