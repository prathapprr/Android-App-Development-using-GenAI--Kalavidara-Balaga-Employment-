package com.example.kalavidarabalaga.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kalavidarabalaga.databinding.ItemFeaturedArtistBinding
import com.example.kalavidarabalaga.models.TroupeProfile
import com.example.kalavidarabalaga.utils.loadWithShimmer

class FeaturedTroupeAdapter(
    private val onTroupeClick: (TroupeProfile) -> Unit
) : RecyclerView.Adapter<FeaturedTroupeAdapter.FeaturedViewHolder>() {

    private var troupes = listOf<TroupeProfile>()

    fun setTroupes(newTroupes: List<TroupeProfile>) {
        troupes = newTroupes
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeaturedViewHolder {
        val binding = ItemFeaturedArtistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FeaturedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FeaturedViewHolder, position: Int) {
        holder.bind(troupes[position])
    }

    override fun getItemCount() = troupes.size

    inner class FeaturedViewHolder(private val binding: ItemFeaturedArtistBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(troupe: TroupeProfile) {
            binding.tvFeaturedName.text = troupe.name
            binding.tvFeaturedArt.text = troupe.artForm
            binding.tvFeaturedDistrict.text = troupe.district
            
            if (troupe.imageUrls.isNotEmpty()) {
                binding.ivFeatured.loadWithShimmer(troupe.imageUrls[0])
            }

            binding.root.setOnClickListener { onTroupeClick(troupe) }
        }
    }
}
