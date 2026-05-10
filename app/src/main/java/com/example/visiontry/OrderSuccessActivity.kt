package com.example.visiontry

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.visiontry.databinding.ActivityOrderSuccessBinding

class OrderSuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Receive order details
        val orderId = intent.getStringExtra("order_id") ?: "VT000000"
        val total = intent.getDoubleExtra("total", 0.0)
        val payment = intent.getStringExtra("payment") ?: "Cash on Delivery"

        // Display order details
        binding.tvOrderId.text = "#$orderId"
        binding.tvAmount.text = "₹${String.format("%,.0f", total)}"
        binding.tvPayment.text = payment

        // Continue Shopping — go back to Home
        binding.btnContinue.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }

    // Prevent going back to order screen after placing order
    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }
}