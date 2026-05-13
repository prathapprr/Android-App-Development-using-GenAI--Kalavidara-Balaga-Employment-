package com.example.kalavidarabalaga.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.io.Serializable

@Parcelize
data class TroupeProfile(
    val id: String = "",
    val name: String = "",
    val leadContact: String = "",
    val phoneNumber: String = "",
    val artForm: String = "",
    val district: String = "",
    val equipment: List<String> = emptyList(),
    val imageUrls: List<String> = emptyList(),
    val isVerified: Boolean = false
) : Parcelable, Serializable
