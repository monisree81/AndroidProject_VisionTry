package com.example.visiontry

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.visiontry.databinding.ActivityHomeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var adapter: ProductAdapter
    private lateinit var auth: FirebaseAuth
    private var allProducts = listOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        setupRecyclerView()
        // Delay seeding by 2 seconds to ensure Firebase is ready
        android.os.Handler(mainLooper).postDelayed({
            DatabaseSeeder.seedProducts()
        }, 2000)
        loadProductsFromFirebase()
        setupSearch()
        setupButtons()
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(listOf())
        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.adapter = adapter
    }


    private fun loadProductsFromFirebase() {
        binding.progressBar.visibility = View.VISIBLE

        // Set a 10 second timeout — if Firebase doesn't respond, use local data
        val handler = android.os.Handler(mainLooper)
        val timeoutRunnable = Runnable {
            if (allProducts.isEmpty()) {
                binding.progressBar.visibility = View.GONE
                allProducts = getLocalProducts()
                adapter.updateList(allProducts)
                android.widget.Toast.makeText(
                    this,
                    "Using offline data",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
        handler.postDelayed(timeoutRunnable, 10000) // 10 seconds

        FirebaseDatabase.getInstance(
            "https://visiontry-6e22a-default-rtdb.firebaseio.com/"
        ).getReference("products")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    handler.removeCallbacks(timeoutRunnable) // Cancel timeout
                    val productList = mutableListOf<Product>()

                    snapshot.children.forEach { child ->
                        val product = child.getValue(Product::class.java)
                        if (product != null) {
                            productList.add(product)
                        }
                    }

                    binding.progressBar.visibility = View.GONE
                    binding.tvProductCount.text = "${allProducts.size} items"
                    if (productList.isEmpty()) {
                        DatabaseSeeder.seedProducts()
                        allProducts = getLocalProducts()
                    } else {
                        allProducts = productList
                    }

                    adapter.updateList(allProducts)
                }

                override fun onCancelled(error: DatabaseError) {
                    handler.removeCallbacks(timeoutRunnable) // Cancel timeout
                    binding.progressBar.visibility = View.GONE
                    allProducts = getLocalProducts()
                    adapter.updateList(allProducts)
                }
            })
    }

    // Fallback local products (used if Firebase is empty)
    private fun getLocalProducts() = listOf(
        Product("1", "Classic Aviator", "Ray-Ban", 2999.0, 4.5,
            "Timeless aviator style with UV protection.", "", "Aviator", ""),
        Product("2", "Round Vintage", "Fastrack", 1299.0, 4.2,
            "Retro round frames perfect for a vintage look.", "", "Round", ""),
        Product("3", "Wayfarer Bold", "Ray-Ban", 3499.0, 4.7,
            "Iconic wayfarer design with bold acetate frame.", "", "Wayfarer", ""),
        Product("4", "Slim Rectangle", "Titan", 1899.0, 4.3,
            "Ultra-slim rectangular frames for formal wear.", "", "Rectangle", ""),
        Product("5", "Cat Eye Chic", "Vogue", 2199.0, 4.6,
            "Elegant cat-eye frames with a modern twist.", "", "CatEye", ""),
        Product("6", "Sports Wrap", "Oakley", 4299.0, 4.8,
            "High-performance sports frames.", "", "Sports", ""),
        Product("7", "Hexagon Modern", "Fastrack", 1599.0, 4.1,
            "Trendy hexagonal frames.", "", "Hexagon", ""),
        Product("8", "Half Rim Lite", "Titan", 2499.0, 4.4,
            "Lightweight half-rim design.", "", "HalfRim", "")
    )

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                val filtered = allProducts.filter {
                    it.name.lowercase().contains(query) ||
                            it.brand.lowercase().contains(query)
                }
                adapter.updateList(filtered)
                binding.tvProductCount.text = "${filtered.size} items"
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun setupButtons() {
        binding.btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes") { _, _ ->
                    auth.signOut()
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}