package com.example.kalavidarabalaga.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.kalavidarabalaga.R

class GalleryAdapter(
    private val imageUrls: List<String>,
    private val onItemClick: (String, View) -> Unit
) : RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder>() {

    class GalleryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivGalleryImage: ImageView = itemView.findViewById(R.id.ivGalleryImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_gallery, parent, false)
        return GalleryViewHolder(view)
    }

    override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
        val url = imageUrls[position]
        
        // Set unique transition name for each image
        holder.ivGalleryImage.transitionName = url
        
        Glide.with(holder.itemView.context)
            .load(url)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(holder.ivGalleryImage)

        holder.itemView.setOnClickListener { onItemClick(url, holder.ivGalleryImage) }
    }

    override fun getItemCount(): Int = imageUrls.size
}
