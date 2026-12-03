
package com.gallerypro5.app

import android.app.Activity
import android.os.Bundle
import android.net.Uri
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.view.ViewGroup

class PhotoViewerActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uriString = intent.getStringExtra("media_uri")
        val name = intent.getStringExtra("media_name") ?: "Photo"

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setBackgroundColor(0xFF101B18.toInt())

        val title = TextView(this)
        title.text = name
        title.textSize = 18f
        title.setTextColor(0xFFD9B65D.toInt())
        title.setPadding(16, 20, 16, 20)

        val image = ImageView(this)
        image.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
        image.scaleType = ImageView.ScaleType.FIT_CENTER

        if (uriString != null) {
            image.setImageURI(Uri.parse(uriString))
        }

        layout.addView(title)
        layout.addView(image)

        setContentView(layout)
    }
}
