package com.example.kalavidarabalaga.models

import java.io.Serializable

data class Artist(
    var id: String = "",
    val name: String = "",
    val contact: String = "",
    val district: String = "",
    val artType: String = "",
    val equipment: String = "",
    val imageUrl: String = "",
    val gallery: List<String> = emptyList(),
    val aiDescription: String = ""
) : Serializable
