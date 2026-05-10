package com.example.visiontry

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CartAdapter(
    private val cartItems: MutableList<CartItem>,
    private val onQuantityChanged: () -> Unit  // Called when qty changes so total updates
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val viewColor: View = itemView.findViewById(R.id.viewColor)
        val tvName: TextView = itemView.findViewById(R.id.tvCartProductName)
        val tvBrand: TextView = itemView.findViewById(R.id.tvCartBrand)
        val tvPrice: TextView = itemView.findViewById(R.id.tvCartPrice)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val btnIncrease: Button = itemView.findViewById(R.id.btnIncrease)
        val btnDecrease: Button = itemView.findViewById(R.id.btnDecrease)
        val btnRemove: Button = itemView.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val cartItem = cartItems[position]
        val product = cartItem.product

        holder.tvName.text = product.name
        holder.tvBrand.text = product.brand
        holder.tvPrice.text = "₹${String.format("%,.0f", product.price * cartItem.quantity)}"
        holder.tvQuantity.text = cartItem.quantity.toString()

        // Color box based on product
        val colors = listOf(
            "#E8EAF6", "#FCE4EC", "#E0F2F1",
            "#FFF8E1", "#F3E5F5", "#E3F2FD",
            "#F1F8E9", "#FBE9E7"
        )
        val index = ((product.id.toIntOrNull() ?: 1) - 1).coerceIn(0, colors.size - 1)
        holder.viewColor.setBackgroundColor(
            android.graphics.Color.parseColor(colors[index])
        )

        // Increase quantity
        holder.btnIncrease.setOnClickListener {
            cartItem.quantity++
            notifyItemChanged(position)
            onQuantityChanged()
        }

        // Decrease quantity
        holder.btnDecrease.setOnClickListener {
            if (cartItem.quantity > 1) {
                cartItem.quantity--
                notifyItemChanged(position)
                onQuantityChanged()
            }
        }

        // Remove item from cart
        holder.btnRemove.setOnClickListener {
            CartManager.removeFromCart(product.id)
            cartItems.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, cartItems.size)
            onQuantityChanged()
        }
    }

    override fun getItemCount(): Int = cartItems.size
}