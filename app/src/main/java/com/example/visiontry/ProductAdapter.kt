package com.example.visiontry

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import android.widget.LinearLayout

class ProductAdapter(
    private var productList: List<Product>
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProduct: ImageView = itemView.findViewById(R.id.imgProduct)
        val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvBrand: TextView = itemView.findViewById(R.id.tvBrand)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        val btnAddToCart: LinearLayout = itemView.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]

        holder.tvName.text = product.name
        holder.tvBrand.text = product.brand
        holder.tvPrice.text = "₹${String.format("%,.0f", product.price)}"
        holder.tvRating.text = "⭐ ${product.rating}"

        // Load real image using Glide
        if (product.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(product.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .centerCrop()
                .into(holder.imgProduct)
        } else {
            // Fallback color if no image
            val colors = listOf(
                "#E8EAF6", "#FCE4EC", "#E0F2F1",
                "#FFF8E1", "#F3E5F5", "#E3F2FD",
                "#F1F8E9", "#FBE9E7"
            )
            holder.imgProduct.setBackgroundColor(
                android.graphics.Color.parseColor(colors[position % colors.size])
            )
        }

        // Tap product card → go to detail
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ProductDetailActivity::class.java)
            intent.putExtra("product_id", product.id)
            intent.putExtra("product_name", product.name)
            intent.putExtra("product_brand", product.brand)
            intent.putExtra("product_price", product.price)
            intent.putExtra("product_rating", product.rating)
            intent.putExtra("product_description", product.description)
            intent.putExtra("product_image_url", product.imageUrl)
            intent.putExtra("product_tryon_url", product.tryonImage)
            context.startActivity(intent)
        }

        // Add to cart
        holder.btnAddToCart.setOnClickListener {
            CartManager.addToCart(product)
            Toast.makeText(
                holder.itemView.context,
                "✅ ${product.name} added to cart!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun getItemCount(): Int = productList.size

    fun updateList(newList: List<Product>) {
        productList = newList
        notifyDataSetChanged()
    }
}