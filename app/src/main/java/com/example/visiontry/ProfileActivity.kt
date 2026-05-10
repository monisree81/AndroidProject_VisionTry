package com.example.visiontry

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.visiontry.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        loadUserProfile()
        loadOrderHistory()
        setupButtons()
    }

    private fun loadUserProfile() {
        val user = auth.currentUser
        val userId = user?.uid ?: return

        // Show email directly from Firebase Auth
        binding.tvUserEmail.text = user.email ?: ""

        // Load name from Realtime Database
        FirebaseDatabase.getInstance(
            "https://visiontry-6e22a-default-rtdb.firebaseio.com/"
        ).getReference("users").child(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val name = snapshot.child("name").getValue(String::class.java)
                    binding.tvUserName.text = name ?: user.email?.substringBefore("@") ?: "User"
                }
                override fun onCancelled(error: DatabaseError) {
                    binding.tvUserName.text = user.email?.substringBefore("@") ?: "User"
                }
            })
    }

    private fun loadOrderHistory() {
        val userId = auth.currentUser?.uid ?: return
        binding.progressBar.visibility = View.VISIBLE

        FirebaseDatabase.getInstance(
            "https://visiontry-6e22a-default-rtdb.firebaseio.com/"
        ).getReference("orders").child(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    binding.progressBar.visibility = View.GONE

                    if (!snapshot.exists() || snapshot.childrenCount == 0L) {
                        binding.layoutNoOrders.visibility = View.VISIBLE
                        binding.tvOrderCount.text = "0"
                        binding.tvTotalSpent.text = "₹0"
                        return
                    }

                    var totalSpent = 0.0
                    var orderCount = 0

                    // Loop through each order
                    snapshot.children.forEach { orderSnap ->
                        orderCount++
                        val orderId = orderSnap.child("orderId")
                            .getValue(String::class.java) ?: ""
                        val total = orderSnap.child("totalAmount")
                            .getValue(Double::class.java) ?: 0.0
                        val payment = orderSnap.child("paymentMethod")
                            .getValue(String::class.java) ?: ""
                        val status = orderSnap.child("status")
                            .getValue(String::class.java) ?: "Confirmed"
                        val timestamp = orderSnap.child("timestamp")
                            .getValue(Long::class.java) ?: 0L

                        totalSpent += total

                        // Create order card view
                        val orderCard = createOrderCard(
                            orderId, total, payment, status, timestamp
                        )
                        binding.layoutOrders.addView(orderCard)
                    }

                    // Update stats
                    binding.tvOrderCount.text = orderCount.toString()
                    binding.tvTotalSpent.text = "₹${String.format("%,.0f", totalSpent)}"
                }

                override fun onCancelled(error: DatabaseError) {
                    binding.progressBar.visibility = View.GONE
                    binding.layoutNoOrders.visibility = View.VISIBLE
                }
            })
    }

    private fun createOrderCard(
        orderId: String,
        total: Double,
        payment: String,
        status: String,
        timestamp: Long
    ): CardView {
        // Create card
        val card = CardView(this).apply {
            radius = 16f
            cardElevation = 4f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12
            }
        }

        // Inner layout
        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 40, 48, 40)
        }

        // Order ID row
        val idRow = createRow(
            "🧾 Order ID",
            "#$orderId"
        )
        inner.addView(idRow)

        // Amount row
        val amountRow = createRow(
            "💰 Amount",
            "₹${String.format("%,.0f", total)}"
        )
        inner.addView(amountRow)

        // Payment row
        val paymentRow = createRow("💳 Payment", payment)
        inner.addView(paymentRow)

        // Status row with colored badge
        val statusLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
        }

        val statusLabel = TextView(this).apply {
            text = "📊 Status"
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#888888"))
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
        }

        val statusBadge = TextView(this).apply {
            text = "✅ $status"
            textSize = 12f
            setTextColor(android.graphics.Color.WHITE)
            setBackgroundColor(android.graphics.Color.parseColor("#27AE60"))
            setPadding(20, 8, 20, 8)
        }

        statusLayout.addView(statusLabel)
        statusLayout.addView(statusBadge)
        inner.addView(statusLayout)

        // Date row
        if (timestamp > 0) {
            val date = java.text.SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                java.util.Locale.getDefault()
            ).format(java.util.Date(timestamp))

            val dateRow = createRow("📅 Date", date)
            inner.addView(dateRow)
        }

        card.addView(inner)
        return card
    }

    // Helper to create a label-value row
    private fun createRow(label: String, value: String): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
        }

        val labelView = TextView(this).apply {
            text = label
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#888888"))
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
        }

        val valueView = TextView(this).apply {
            text = value
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#1A1A2E"))
            android.text.TextUtils.TruncateAt.END.also { ellipsize = it }
            maxLines = 1
        }

        row.addView(labelView)
        row.addView(valueView)
        return row
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { finish() }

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