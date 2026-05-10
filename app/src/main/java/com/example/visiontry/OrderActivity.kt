package com.example.visiontry

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.visiontry.databinding.ActivityOrderBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class OrderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        loadOrderSummary()
        setupButtons()
    }

    private fun loadOrderSummary() {
        val cartItems = CartManager.getCartItems()
        val total = CartManager.getTotalPrice()

        // Dynamically add each cart item to the summary
        cartItems.forEach { cartItem ->
            val itemView = createOrderItemView(cartItem)
            binding.layoutOrderItems.addView(itemView)
        }

        // Show totals
        binding.tvSubtotal.text = "₹${String.format("%,.0f", total)}"
        binding.tvTotal.text = "₹${String.format("%,.0f", total)}"
    }

    // Creates a simple text row for each order item
    private fun createOrderItemView(cartItem: CartItem): View {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
        }

        // Product name + quantity
        val nameView = TextView(this).apply {
            text = "${cartItem.product.name} x${cartItem.quantity}"
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#333333"))
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
        }

        // Item total price
        val priceView = TextView(this).apply {
            val itemTotal = cartItem.product.price * cartItem.quantity
            text = "₹${String.format("%,.0f", itemTotal)}"
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#E74C3C"))
        }

        layout.addView(nameView)
        layout.addView(priceView)
        return layout
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnPlaceOrder.setOnClickListener {
            if (validateForm()) {
                placeOrder()
            }
        }
    }

    private fun validateForm(): Boolean {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val city = binding.etCity.text.toString().trim()
        val pincode = binding.etPincode.text.toString().trim()

        return when {
            name.isEmpty() -> {
                showError("Please enter your full name")
                false
            }
            phone.isEmpty() || phone.length < 10 -> {
                showError("Please enter a valid phone number")
                false
            }
            address.isEmpty() -> {
                showError("Please enter your street address")
                false
            }
            city.isEmpty() -> {
                showError("Please enter your city")
                false
            }
            pincode.isEmpty() || pincode.length < 6 -> {
                showError("Please enter a valid pincode")
                false
            }
            else -> {
                binding.tvError.visibility = View.GONE
                true
            }
        }
    }

    private fun getSelectedPaymentMethod(): String {
        return when (binding.radioPayment.checkedRadioButtonId) {
            R.id.radioCOD -> "Cash on Delivery"
            R.id.radioUPI -> "UPI Payment"
            R.id.radioCard -> "Credit/Debit Card"
            else -> "Cash on Delivery"
        }
    }

    private fun placeOrder() {
        showLoading(true)

        val userId = auth.currentUser?.uid ?: "guest"
        val orderId = "VT${System.currentTimeMillis()}"
        val total = CartManager.getTotalPrice()
        val paymentMethod = getSelectedPaymentMethod()

        // Build order items list for Firebase
        val orderItems = CartManager.getCartItems().map { cartItem ->
            mapOf(
                "productId" to cartItem.product.id,
                "productName" to cartItem.product.name,
                "brand" to cartItem.product.brand,
                "price" to cartItem.product.price,
                "quantity" to cartItem.quantity,
                "itemTotal" to (cartItem.product.price * cartItem.quantity)
            )
        }

        // Build the full order map to save in Firebase
        val orderMap = mapOf(
            "orderId" to orderId,
            "userId" to userId,
            "items" to orderItems,
            "totalAmount" to total,
            "paymentMethod" to paymentMethod,
            "status" to "Confirmed",
            "deliveryName" to binding.etName.text.toString().trim(),
            "deliveryPhone" to binding.etPhone.text.toString().trim(),
            "deliveryAddress" to binding.etAddress.text.toString().trim(),
            "deliveryCity" to binding.etCity.text.toString().trim(),
            "deliveryPincode" to binding.etPincode.text.toString().trim(),
            "timestamp" to System.currentTimeMillis()
        )

        // Save order to Firebase Realtime Database
        FirebaseDatabase.getInstance("https://visiontry-6e22a-default-rtdb.firebaseio.com/")
            .getReference("orders")
            .child(userId)
            .child(orderId)
            .setValue(orderMap)
            .addOnSuccessListener {
                showLoading(false)

                // Clear the cart after successful order
                CartManager.clearCart()

                // Go to success screen
                val intent = Intent(this, OrderSuccessActivity::class.java)
                intent.putExtra("order_id", orderId)
                intent.putExtra("total", total)
                intent.putExtra("payment", paymentMethod)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                showLoading(false)
                showError("Failed to place order: ${e.message}")
            }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnPlaceOrder.isEnabled = !isLoading
        binding.btnPlaceOrder.text = if (isLoading) "Placing Order..." else "✅ Place Order"
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }
}