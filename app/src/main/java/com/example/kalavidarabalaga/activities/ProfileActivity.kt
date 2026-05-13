package com.example.kalavidarabalaga.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.kalavidarabalaga.R
import com.example.kalavidarabalaga.adapters.GalleryAdapter
import com.example.kalavidarabalaga.databinding.ActivityProfileBinding
import com.example.kalavidarabalaga.models.TroupeProfile
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.lifecycle.lifecycleScope
import com.example.kalavidarabalaga.utils.Resource
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var troupe: TroupeProfile

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Receive data using Parcelable Intent
        val receivedTroupe = intent.getParcelableExtra<TroupeProfile>("troupe")
        if (receivedTroupe == null) {
            Toast.makeText(this, "Error loading profile", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        troupe = receivedTroupe

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        binding.tvTroupeName.text = troupe.name
        binding.tvArtFormDistrict.text = "${troupe.artForm} | ${troupe.district}"
        
        // Generate Biography based on Art Form
        binding.tvBiography.text = getArtFormBiography(troupe.artForm)

        // Load Cover Photo
        val coverUrl = troupe.imageUrls.firstOrNull() ?: ""
        Glide.with(this)
            .load(coverUrl)
            .transition(DrawableTransitionOptions.withCrossFade())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.drawable.bg_shimmer_rounded)
            .into(binding.ivCoverPhoto)

        // Setup Equipment Chips
        setupEquipmentChips()

        // Setup Horizontal Gallery
        setupGallery()
        
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupEquipmentChips() {
        binding.chipGroupEquipment.removeAllViews()
        troupe.equipment.forEach { item ->
            val chip = Chip(this).apply {
                text = item
                isClickable = false
                isCheckable = false
                setChipBackgroundColorResource(R.color.primaryLightColor)
                setTextColor(resources.getColor(R.color.primaryTextColor, null))
            }
            binding.chipGroupEquipment.addView(chip)
        }
        
        if (troupe.equipment.isEmpty()) {
            val emptyChip = Chip(this).apply {
                text = "Standard Folk Instruments"
            }
            binding.chipGroupEquipment.addView(emptyChip)
        }
    }

    private fun setupGallery() {
        val galleryAdapter = GalleryAdapter(troupe.imageUrls) { imageUrl, view ->
            val intent = Intent(this, FullScreenImageActivity::class.java)
            intent.putExtra("imageUrl", imageUrl)
            val options = ActivityOptionsCompat.makeSceneTransitionAnimation(this, view, "gallery_image")
            startActivity(intent, options.toBundle())
        }
        
        binding.rvPerformanceGallery.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvPerformanceGallery.adapter = galleryAdapter
    }

    private fun setupListeners() {
        // Direct Call Logic
        binding.btnBookNow.setOnClickListener {
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${troupe.phoneNumber}")
            }
            try {
                startActivity(dialIntent)
            } catch (e: Exception) {
                Toast.makeText(this, "Could not open dialer", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnLocation.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:0,0?q=${troupe.district}, Karnataka")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                startActivity(Intent(Intent.ACTION_VIEW, gmmIntentUri))
            }
        }

        binding.btnShare.setOnClickListener {
            val shareText = "Check out this traditional folk troupe: ${troupe.name}\n" +
                    "Art Form: ${troupe.artForm}\n" +
                    "District: ${troupe.district}\n" +
                    "Contact: ${troupe.phoneNumber}\n\n" +
                    "Preserved on Kalavidara Balaga App"
            
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(shareIntent, "Share Troupe"))
        }

        binding.btnDelete?.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Delete Profile?")
                .setMessage("Are you sure you want to permanently delete this troupe? This cannot be undone.")
                .setPositiveButton("Delete") { dialog, _ ->
                    deleteTroupe()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun deleteTroupe() {
        val repository = com.example.kalavidarabalaga.repository.TroupeRepository()
        lifecycleScope.launch {
            val result = repository.deleteTroupe(troupe.id)
            if (result is Resource.Success) {
                Toast.makeText(this@ProfileActivity, "Troupe deleted", Toast.LENGTH_SHORT).show()
                finish()
            } else if (result is Resource.Error) {
                Toast.makeText(this@ProfileActivity, "Error: ${result.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getArtFormBiography(artForm: String): String {
        return when (artForm) {
            "Dollu Kunitha" -> "Dollu Kunitha is a major popular drum dance of Karnataka. It is performed by the Kuruba community to honor Beeralingeswara. It's known for its powerful rhythmic beats and synchronized movements."
            "Yakshagana" -> "Yakshagana is a traditional theater form that combines dance, music, dialogue, costume, make-up, and stage techniques with a unique style and form. It is practiced in coastal and Malenadu regions of Karnataka."
            "Veeragase" -> "Veeragase is a vigorous dance based on Hindu mythology. It is one of the dances demonstrated in the Dasara procession held in Mysuru. It involves intense energy and traditional storytelling."
            else -> "This troupe specializes in ${artForm}, a traditional folk art that has been passed down through generations. They are dedicated to preserving the cultural heritage of Karnataka through their vibrant performances."
        }
    }
}
