package com.example.kalavidarabalaga.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kalavidarabalaga.R
import com.example.kalavidarabalaga.databinding.TroupeItemBinding
import com.example.kalavidarabalaga.models.TroupeProfile
import com.example.kalavidarabalaga.utils.loadWithShimmer

class TroupeAdapter(
    private var troupes: List<TroupeProfile> = emptyList(),
    private val onClick: (TroupeProfile) -> Unit,
    private val onLongClick: (TroupeProfile) -> Unit
) : RecyclerView.Adapter<TroupeAdapter.TroupeViewHolder>() {

    inner class TroupeViewHolder(private val binding: TroupeItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(troupe: TroupeProfile) {
            binding.tvTroupeName.text = troupe.name
            binding.tvArtForm.text = troupe.artForm
            binding.chipVerified.visibility = if (troupe.isVerified) android.view.View.VISIBLE else android.view.View.GONE

            val imageUrl = troupe.imageUrls.firstOrNull() ?: ""
            binding.ivTroupePhoto.loadWithShimmer(imageUrl)

            binding.root.setOnClickListener { onClick(troupe) }
            binding.root.setOnLongClickListener {
                onLongClick(troupe)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TroupeViewHolder {
        val binding = TroupeItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TroupeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TroupeViewHolder, position: Int) {
        holder.bind(troupes[position])
    }

    override fun getItemCount(): Int = troupes.size

    fun updateList(newList: List<TroupeProfile>) {
        troupes = newList
        notifyDataSetChanged()
    }
}
