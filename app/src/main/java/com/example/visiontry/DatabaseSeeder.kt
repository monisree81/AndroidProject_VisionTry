package com.example.visiontry

import com.google.firebase.database.FirebaseDatabase

object DatabaseSeeder {

    private val products = listOf(
        mapOf(
            "id" to "1",
            "name" to "Classic Aviator",
            "brand" to "Ray-Ban",
            "price" to 2999.0,
            "rating" to 4.5,
            "description" to "Timeless aviator style with UV protection and lightweight metal frame. Perfect for all face shapes.",
            "category" to "Aviator",
            "imageUrl" to "https://i.ibb.co/TDz926Vj/aviator.webp",
            "tryonImage" to "https://i.ibb.co/kRSSXgP/a.jpg"
        ),
        mapOf(
            "id" to "2",
            "name" to "Round Vintage",
            "brand" to "Fastrack",
            "price" to 1299.0,
            "rating" to 4.2,
            "description" to "Retro round frames perfect for a vintage look. Comes in multiple colors.",
            "category" to "Round",
            "imageUrl" to "https://i.ibb.co/Mxy5H3tY/round.jpg",
            "tryonImage" to "https://i.ibb.co/qFxFB4D3/r.jpg"
        ),
        mapOf(
            "id" to "3",
            "name" to "Wayfarer Bold",
            "brand" to "Ray-Ban",
            "price" to 3499.0,
            "rating" to 4.7,
            "description" to "Iconic wayfarer design with bold acetate frame. Extremely durable.",
            "category" to "Wayfarer",
            "imageUrl" to "https://i.ibb.co/VcBLQfnP/wayfarer.webp",
            "tryonImage" to "https://i.ibb.co/Fk9YTh9X/w.jpg"
        ),
        mapOf(
            "id" to "4",
            "name" to "Slim Rectangle",
            "brand" to "Titan",
            "price" to 1899.0,
            "rating" to 4.3,
            "description" to "Ultra-slim rectangular frames ideal for office and formal wear.",
            "category" to "Rectangle",
            "imageUrl" to "https://i.ibb.co/27BdvtRz/rectangle.jpg",
            "tryonImage" to "https://i.ibb.co/kRSSXgP/a.jpg"
        ),
        mapOf(
            "id" to "5",
            "name" to "Cat Eye Chic",
            "brand" to "Vogue",
            "price" to 2199.0,
            "rating" to 4.6,
            "description" to "Elegant cat-eye frames with a modern twist. Perfect for women.",
            "category" to "CatEye",
            "imageUrl" to "https://i.ibb.co/6c6w8DyK/cateye.jpg",
            "tryonImage" to "https://i.ibb.co/qFxFB4D3/r.jpg"
        ),
        mapOf(
            "id" to "6",
            "name" to "Sports Wrap",
            "brand" to "Oakley",
            "price" to 4299.0,
            "rating" to 4.8,
            "description" to "High-performance sports frames with anti-slip grip and impact resistance.",
            "category" to "Sports",
            "imageUrl" to "https://i.ibb.co/8gznxxxn/sports.jpg",
            "tryonImage" to "https://i.ibb.co/Fk9YTh9X/w.jpg"
        ),
        mapOf(
            "id" to "7",
            "name" to "Hexagon Modern",
            "brand" to "Fastrack",
            "price" to 1599.0,
            "rating" to 4.1,
            "description" to "Trendy hexagonal frames for the fashion-forward individual.",
            "category" to "Hexagon",
            "imageUrl" to "https://i.ibb.co/Fkzq38P6/hexagon.jpg",
            "tryonImage" to "https://i.ibb.co/kRSSXgP/a.jpg"
        ),
        mapOf(
            "id" to "8",
            "name" to "Half Rim Lite",
            "brand" to "Titan",
            "price" to 2499.0,
            "rating" to 4.4,
            "description" to "Lightweight half-rim design that feels almost invisible when worn.",
            "category" to "HalfRim",
            "imageUrl" to "https://i.ibb.co/99WBs7RY/halfrim.jpg",
            "tryonImage" to "https://i.ibb.co/qFxFB4D3/r.jpg"
        )
    )

    fun seedProducts() {
        val db = FirebaseDatabase.getInstance(
            "https://visiontry-6e22a-default-rtdb.firebaseio.com/"
        ).getReference("products")

        products.forEach { product ->
            val id = product["id"] as String
            db.child(id).setValue(product)
                .addOnSuccessListener {
                    android.util.Log.d("Seeder", "Product $id saved successfully")
                }
                .addOnFailureListener {
                    android.util.Log.e("Seeder", "Failed to save product $id: ${it.message}")
                }
        }
    }
}