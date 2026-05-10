package com.example.visiontry

data class Product(
    val id: String = "",
    val name: String = "",
    val brand: String = "",
    val price: Double = 0.0,
    val rating: Double = 0.0,
    val description: String = "",
    val imageUrl: String = "",
    val category: String = "",
    val tryonImage: String = ""  // ← New field for try-on overlay
)