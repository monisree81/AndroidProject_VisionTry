package com.example.visiontry

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.visiontry.databinding.ActivityCartBinding

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var cartAdapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCartList()
        setupButtons()
    }

    // Called every time screen is shown (so cart stays updated)
    override fun onResume() {
        super.onResume()
        refreshCart()
    }

    private fun setupCartList() {
        val cartItems = CartManager.getCartItems().toMutableList()
        cartAdapter = CartAdapter(cartItems) {
            // This runs whenever quantity changes — update totals
            updateSummary()
        }
        binding.recyclerCart.layoutManager = LinearLayoutManager(this)
        binding.recyclerCart.adapter = cartAdapter
    }

    private fun refreshCart() {
        val cartItems = CartManager.getCartItems()

        if (cartItems.isEmpty()) {
            // Show empty state
            binding.layoutEmpty.visibility = View.VISIBLE
            binding.recyclerCart.visibility = View.GONE
            binding.layoutSummary.visibility = View.GONE
        } else {
            // Show cart items
            binding.layoutEmpty.visibility = View.GONE
            binding.recyclerCart.visibility = View.VISIBLE
            binding.layoutSummary.visibility = View.VISIBLE
            updateSummary()
        }

        binding.tvItemCount.text = "${CartManager.getCartCount()} items"
    }

    private fun updateSummary() {
        val total = CartManager.getTotalPrice()
        binding.tvSubtotal.text = "₹${String.format("%,.0f", total)}"
        binding.tvTotal.text = "₹${String.format("%,.0f", total)}"
        binding.tvItemCount.text = "${CartManager.getCartCount()} items"

        // If all items removed, show empty state
        if (CartManager.getCartItems().isEmpty()) {
            refreshCart()
        }
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { finish() }

        // "Shop Now" button on empty cart screen
        binding.btnShopNow.setOnClickListener { finish() }

        // Place Order button
        binding.btnPlaceOrder.setOnClickListener {
            startActivity(Intent(this, OrderActivity::class.java))
        }
    }
}