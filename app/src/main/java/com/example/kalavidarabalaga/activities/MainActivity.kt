package com.example.kalavidarabalaga.activities

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.example.kalavidarabalaga.R
import com.example.kalavidarabalaga.adapters.TroupeAdapter
import com.example.kalavidarabalaga.adapters.FeaturedTroupeAdapter
import com.example.kalavidarabalaga.databinding.ActivityMainBinding
import com.example.kalavidarabalaga.utils.Resource
import com.example.kalavidarabalaga.viewmodels.TroupeViewModel
import com.example.kalavidarabalaga.models.TroupeProfile
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TroupeAdapter
    private lateinit var featuredAdapter: FeaturedTroupeAdapter
    private val viewModel: TroupeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerViews()
        setupFilters()
        setupSearch()
        setupListeners()
        observeViewModel()
    }

    /**
     * Pinterest-Style Gallery Setup:
     * Using StaggeredGridLayoutManager(2, VERTICAL) allows items to have different heights
     * based on their content (or aspect ratio of images). This creates a dynamic,
     * non-linear grid that looks more artistic and gallery-like compared to a standard grid.
     */
    private fun setupRecyclerViews() {
        adapter = TroupeAdapter(
            onClick = { troupe ->
                val intent = android.content.Intent(this, ProfileActivity::class.java).apply {
                    putExtra("troupe", troupe as android.os.Parcelable)
                }
                startActivity(intent)
            },
            onLongClick = { troupe ->
                showActionDialog(troupe)
            }
        )
        
        val layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        layoutManager.gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS
        
        binding.rvArtists.layoutManager = layoutManager
        binding.rvArtists.adapter = adapter

        // Featured List
        featuredAdapter = FeaturedTroupeAdapter { troupe ->
            val intent = android.content.Intent(this, ProfileActivity::class.java).apply {
                putExtra("troupe", troupe as android.os.Parcelable)
            }
            startActivity(intent)
        }
        binding.rvFeatured.adapter = featuredAdapter
    }

    private fun showActionDialog(troupe: TroupeProfile) {
        val options = arrayOf("Share Troupe", "Delete Troupe")
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(troupe.name)
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> shareTroupe(troupe)
                    1 -> confirmDelete(troupe)
                }
            }
            .show()
    }

    private fun shareTroupe(troupe: TroupeProfile) {
        val shareText = "Check out ${troupe.name} (${troupe.artForm}) from ${troupe.district} on Kalavidara Balaga app!"
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, shareText)
        }
        startActivity(android.content.Intent.createChooser(intent, "Share via"))
    }

    private fun confirmDelete(troupe: TroupeProfile) {
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Delete Troupe?")
            .setMessage("Are you sure you want to remove '${troupe.name}'? This action cannot be undone.")
            .setPositiveButton("Delete") { dialog, _ ->
                viewModel.deleteTroupe(troupe.id)
                Toast.makeText(this, "Troupe deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                if (query.isNotEmpty()) {
                    viewModel.searchTroupes(query)
                } else {
                    applyFilters()
                }
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun setupFilters() {
        // Setup District Dropdown
        val districts = resources.getStringArray(R.array.districts_array)
        val districtAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, districts)
        binding.autoCompleteDistrict.setAdapter(districtAdapter)
        binding.autoCompleteDistrict.setText(districts[0], false) // Set "All Districts" default

        // Setup Art Type Dropdown
        val artTypes = resources.getStringArray(R.array.art_types_array)
        val artAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, artTypes)
        binding.autoCompleteArtType.setAdapter(artAdapter)
        binding.autoCompleteArtType.setText(artTypes[0], false) // Set "All Art Types" default
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            applyFilters()
            binding.swipeRefresh.isRefreshing = false
        }

        binding.autoCompleteDistrict.setOnItemClickListener { _, _, _, _ ->
            applyFilters()
        }

        binding.autoCompleteArtType.setOnItemClickListener { _, _, _, _ ->
            applyFilters()
        }
        
        binding.ivProfile.setOnClickListener {
            Toast.makeText(this, "Refreshing traditional troupes...", Toast.LENGTH_SHORT).show()
            viewModel.fetchAllTroupes()
        }
        
        binding.fabAddArtist.setOnClickListener {
            val intent = android.content.Intent(this, AddArtistActivity::class.java)
            startActivity(intent)
        }

        binding.emptyState.btnClearFilters.setOnClickListener {
            val districts = resources.getStringArray(R.array.districts_array)
            val artTypes = resources.getStringArray(R.array.art_types_array)
            
            binding.autoCompleteDistrict.setText(districts[0], false)
            binding.autoCompleteArtType.setText(artTypes[0], false)
            
            viewModel.fetchAllTroupes()
        }
    }

    private fun applyFilters() {
        val selectedDistrict = binding.autoCompleteDistrict.text.toString()
        val selectedArtType = binding.autoCompleteArtType.text.toString()

        val districtFilter = if (selectedDistrict == "All Districts") null else selectedDistrict
        val artTypeFilter = if (selectedArtType == "All Art Types") null else selectedArtType

        viewModel.fetchFilteredTroupes(districtFilter, artTypeFilter)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.shimmerView.visibility = View.VISIBLE
                            binding.shimmerView.startShimmer()
                            binding.rvArtists.visibility = View.GONE
                            binding.emptyState.root.visibility = View.GONE
                        }
                        is Resource.Success -> {
                            binding.shimmerView.stopShimmer()
                            binding.shimmerView.visibility = View.GONE
                            binding.rvArtists.visibility = View.VISIBLE
                            
                            val troupes = resource.data
                            adapter.updateList(troupes)
                            featuredAdapter.setTroupes(troupes.take(5))
                            
                            binding.emptyState.root.visibility = if (troupes.isEmpty()) View.VISIBLE else View.GONE
                        }
                        is Resource.Error -> {
                            binding.shimmerView.stopShimmer()
                            binding.shimmerView.visibility = View.GONE
                            Toast.makeText(this@MainActivity, resource.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}

