package com.example.visiontry

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.visiontry.databinding.ActivityProductDetailBinding
import android.widget.LinearLayout
class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Receive product data sent from HomeActivity
        val productId = intent.getStringExtra("product_id") ?: ""
        val name = intent.getStringExtra("product_name") ?: "Unknown"
        val brand = intent.getStringExtra("product_brand") ?: ""
        val price = intent.getDoubleExtra("product_price", 0.0)
        val rating = intent.getDoubleExtra("product_rating", 0.0)
        val description = intent.getStringExtra("product_description") ?: ""

        // Fill the UI with product data
        displayProductInfo(productId, name, brand, price, rating, description)

        // Set background color of image area based on product
        setImageBackground(productId)

        // Button click listeners
        setupButtons(productId, name, brand, price, rating, description)
    }

    private fun displayProductInfo(
        id: String, name: String, brand: String,
        price: Double, rating: Double, description: String
    ) {
        binding.tvProductName.text = name
        binding.tvBrand.text = brand
        binding.tvPrice.text = "₹${String.format("%,.0f", price)}"
        binding.tvDescription.text = description
        binding.tvRatingNum.text = "$rating / 5.0"
        binding.tvRatingBadge.text = "⭐ $rating"

        val fullStars = rating.toInt()
        binding.tvRating.text = "⭐".repeat(fullStars)

        // Load real product image
        val imageUrl = intent.getStringExtra("product_image_url") ?: ""
        if (imageUrl.isNotEmpty()) {
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .centerCrop()
                .into(binding.imgProduct)
        }
    }

    private fun setImageBackground(productId: String) {
        // Different color for each product (placeholder until real images)
        val colors = listOf(
            "#E8EAF6", "#FCE4EC", "#E0F2F1",
            "#FFF8E1", "#F3E5F5", "#E3F2FD",
            "#F1F8E9", "#FBE9E7"
        )
        val index = (productId.toIntOrNull() ?: 1) - 1
        val colorIndex = index.coerceIn(0, colors.size - 1)
        binding.imgProduct.setBackgroundColor(
            android.graphics.Color.parseColor(colors[colorIndex])
        )
    }

    private fun setupButtons(
        id: String, name: String, brand: String,
        price: Double, rating: Double, description: String
    ) {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.btnTryOn.setOnClickListener {
            val tryonUrl = intent.getStringExtra("product_tryon_url") ?: ""
            val intent = Intent(this, TryOnActivity::class.java)
            intent.putExtra("product_name", name)
            intent.putExtra("product_tryon_url", tryonUrl)
            startActivity(intent)
        }

        binding.btnAddToCart.setOnClickListener {
            val product = Product(id, name, brand, price, rating, description, "")
            CartManager.addToCart(product)
            Toast.makeText(this, "✅ $name added to cart!", Toast.LENGTH_SHORT).show()
        }
    }
}