
package com.gallerypro5.app

import android.net.Uri
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.LinearLayout
import android.graphics.Color
import android.content.Intent
import androidx.recyclerview.widget.RecyclerView

data class MediaItem(
    val uri: Uri,
    val name: String,
    val isVideo: Boolean
)

class MediaAdapter(
    private val items: List<MediaItem>
) : RecyclerView.Adapter<MediaAdapter.MediaViewHolder>() {

    class MediaViewHolder(val layout: LinearLayout) :
        RecyclerView.ViewHolder(layout) {

        val image = ImageView(layout.context)
        val title = TextView(layout.context)

        init {
            layout.orientation = LinearLayout.VERTICAL
            layout.setPadding(6, 6, 6, 6)

            image.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                300
            )

            image.scaleType = ImageView.ScaleType.CENTER_CROP

            title.setTextColor(Color.WHITE)
            title.textSize = 12f
            title.setPadding(5, 8, 5, 8)

            layout.addView(image)
            layout.addView(title)
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MediaViewHolder {

        val layout = LinearLayout(parent.context)
        return MediaViewHolder(layout)
    }

    override fun onBindViewHolder(
        holder: MediaViewHolder,
        position: Int
    ) {
        val item = items[position]

        holder.title.text = item.name

        if (item.isVideo) {
            holder.image.setImageResource(
                android.R.drawable.ic_media_play
            )
        } else {
            holder.image.setImageURI(item.uri)
        }

        holder.image.setOnClickListener {

            if (item.isVideo) {

                val intent = Intent(
                    holder.layout.context,
                    VideoPlayerActivity::class.java
                )

                intent.putExtra(
                    "media_uri",
                    item.uri.toString()
                )

                holder.layout.context.startActivity(intent)

            } else {

                val intent = Intent(
                    holder.layout.context,
                    PhotoViewerActivity::class.java
                )

                intent.putExtra(
                    "media_uri",
                    item.uri.toString()
                )

                intent.putExtra(
                    "media_name",
                    item.name
                )

                holder.layout.context.startActivity(intent)
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }
}
