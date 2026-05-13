package com.example.kalavidarabalaga.adapters

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.kalavidarabalaga.R
import com.example.kalavidarabalaga.databinding.ItemArtistBinding
import com.example.kalavidarabalaga.models.Artist
import com.example.kalavidarabalaga.utils.FavoritesManager

class ArtistAdapter(
    private var artistList: List<Artist>,
    private val onFavoriteToggled: (String) -> Unit,
    private val onClick: (Artist, android.widget.ImageView, android.widget.TextView) -> Unit
) : RecyclerView.Adapter<ArtistAdapter.ArtistViewHolder>() {

    private lateinit var favoritesManager: FavoritesManager

    class ArtistViewHolder(val binding: ItemArtistBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtistViewHolder {
        if (!::favoritesManager.isInitialized) {
            favoritesManager = FavoritesManager(parent.context)
        }
        val binding = ItemArtistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ArtistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ArtistViewHolder, position: Int) {
        val artist = artistList[position]
        val binding = holder.binding
        
        // Transition names for shared element animation
        binding.ivArtistImage.transitionName = "image_${artist.id}"
        binding.tvTroupeName.transitionName = "name_${artist.id}"
        
        binding.tvTroupeName.text = artist.name
        binding.tvArtType.text = artist.artType
        binding.tvDistrict.text = "📍 ${artist.district}"

        if (artist.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(artist.imageUrl)
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(R.drawable.bg_spinner) // Using an existing drawable as placeholder
                .error(android.R.drawable.ic_menu_gallery)
                .into(binding.ivArtistImage)
        }

        // Handle Favorite button
        updateFavoriteIcon(binding, artist.id)
        binding.btnFavorite.setOnClickListener {
            favoritesManager.toggleFavorite(artist.id)
            updateFavoriteIcon(binding, artist.id)
            onFavoriteToggled(artist.id)
        }

        binding.btnQuickCall.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${artist.contact}")
            }
            holder.itemView.context.startActivity(intent)
        }

        holder.itemView.setOnClickListener {
            onClick(artist, binding.ivArtistImage, binding.tvTroupeName)
        }
    }

    private fun updateFavoriteIcon(binding: ItemArtistBinding, artistId: String) {
        if (favoritesManager.isFavorite(artistId)) {
            binding.btnFavorite.setImageResource(android.R.drawable.btn_star_big_on)
        } else {
            binding.btnFavorite.setImageResource(android.R.drawable.btn_star_big_off)
        }
    }

    override fun getItemCount(): Int = artistList.size

    fun updateList(newList: List<Artist>) {
        val diffResult = DiffUtil.calculateDiff(ArtistDiffCallback(artistList, newList))
        artistList = newList
        diffResult.dispatchUpdatesTo(this)
    }

    class ArtistDiffCallback(
        private val oldList: List<Artist>,
        private val newList: List<Artist>
    ) : DiffUtil.Callback() {
        override fun getOldListSize(): Int = oldList.size
        override fun getNewListSize(): Int = newList.size
        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition].id == newList[newItemPosition].id
        }
        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition] == newList[newItemPosition]
        }
    }
}
