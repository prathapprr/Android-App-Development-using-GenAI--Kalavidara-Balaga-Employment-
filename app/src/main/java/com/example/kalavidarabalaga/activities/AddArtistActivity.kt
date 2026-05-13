package com.example.kalavidarabalaga.activities

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.kalavidarabalaga.R
import com.example.kalavidarabalaga.databinding.ActivityAddArtistBinding
import com.example.kalavidarabalaga.databinding.DialogSuccessBinding
import com.example.kalavidarabalaga.repository.ArtistRepository
import com.example.kalavidarabalaga.utils.Resource
import com.example.kalavidarabalaga.viewmodels.AddArtistViewModel
import com.example.kalavidarabalaga.viewmodels.AddArtistViewModelFactory
import kotlinx.coroutines.launch
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import android.widget.ArrayAdapter
import android.widget.MultiAutoCompleteTextView
import androidx.activity.result.PickVisualMediaRequest
import com.example.kalavidarabalaga.models.TroupeProfile
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.concurrent.TimeUnit

class AddArtistActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddArtistBinding
    private var selectedImageUris = listOf<Uri>()

    // Modern Multiple Photo Picker Launcher
    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(5)) { uris ->
        if (uris.isNotEmpty()) {
            selectedImageUris = uris
            binding.rvSelectedImages.visibility = View.VISIBLE
            binding.rvSelectedImages.adapter = com.example.kalavidarabalaga.adapters.SelectedImageAdapter(uris)
            binding.tvImageCount.visibility = View.VISIBLE
            binding.tvImageCount.text = "${uris.size} images selected"
            binding.btnSelectImage.text = "Change Photos"
        }
    }

    private val viewModel: AddArtistViewModel by viewModels {
        AddArtistViewModelFactory(ArtistRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddArtistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupDropdowns()
        setupEquipmentChips()
        setupListeners()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupDropdowns() {
        val districts = resources.getStringArray(R.array.districts_array)
        val districtAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, districts)
        binding.multiAutoCompleteDistrict.setAdapter(districtAdapter)

        val artForms = resources.getStringArray(R.array.art_types_array)
        val artFormAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, artForms)
        binding.autoCompleteArtForm.setAdapter(artFormAdapter)
    }

    private fun setupEquipmentChips() {
        binding.layoutEquipment.setEndIconOnClickListener {
            val text = binding.etEquipmentInput.text.toString().trim()
            if (text.isNotEmpty()) {
                addChip(text)
                binding.etEquipmentInput.text?.clear()
            }
        }

        binding.etEquipmentInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                val text = binding.etEquipmentInput.text.toString().trim()
                if (text.isNotEmpty()) {
                    addChip(text)
                    binding.etEquipmentInput.text?.clear()
                }
                true
            } else false
        }
    }

    private fun addChip(text: String) {
        val chip = Chip(this).apply {
            this.text = text
            isCloseIconVisible = true
            setOnCloseIconClickListener {
                binding.chipGroupEquipment.removeView(this)
            }
        }
        binding.chipGroupEquipment.addView(chip)
    }

    private fun getEquipmentList(): List<String> {
        val list = mutableListOf<String>()
        for (i in 0 until binding.chipGroupEquipment.childCount) {
            val chip = binding.chipGroupEquipment.getChildAt(i) as Chip
            list.add(chip.text.toString())
        }
        return list
    }

    private fun setupListeners() {
        binding.btnSelectImage.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnSave.setOnClickListener {
            if (validateFields()) {
                val troupe = TroupeProfile(
                    name = binding.etName.text.toString().trim(),
                    leadContact = binding.etLeadContact.text.toString().trim(),
                    phoneNumber = binding.etPhone.text.toString().trim(),
                    artForm = binding.autoCompleteArtForm.text.toString(),
                    district = binding.multiAutoCompleteDistrict.text.toString(),
                    equipment = getEquipmentList()
                )
                
                viewModel.registerTroupe(this, troupe, selectedImageUris)
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.submissionState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.btnSave.isEnabled = false
                        }
                        is Resource.Success -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnSave.isEnabled = true
                            if (resource.data) showSuccessDialog()
                        }
                        is Resource.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.btnSave.isEnabled = true
                            Toast.makeText(this@AddArtistActivity, resource.message, Toast.LENGTH_LONG).show()
                        }
                        null -> {}
                    }
                }
            }
        }
    }

    private fun validateFields(): Boolean {
        var isValid = true
        if (binding.etName.text.isNullOrEmpty()) {
            binding.etName.error = "Troupe name is required"
            isValid = false
        }
        if (binding.etLeadContact.text.isNullOrEmpty()) {
            binding.etLeadContact.error = "Lead artist name is required"
            isValid = false
        }
        if (binding.etPhone.text.isNullOrEmpty()) {
            binding.etPhone.error = "Phone number is required"
            isValid = false
        }
        if (binding.autoCompleteArtForm.text.isNullOrEmpty()) {
            binding.autoCompleteArtForm.error = "Please select an art form"
            isValid = false
        }
        if (binding.multiAutoCompleteDistrict.text.isNullOrEmpty()) {
            binding.multiAutoCompleteDistrict.error = "Please select a district"
            isValid = false
        }
        if (selectedImageUris.isEmpty()) {
            Toast.makeText(this, "Please select at least one photo", Toast.LENGTH_SHORT).show()
            isValid = false
        }
        return isValid
    }

    private fun showSuccessDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Registration Successful!")
            .setMessage("Your troupe's profile is now live on Kalavidara Balaga.")
            .setPositiveButton("Awesome") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }
}
