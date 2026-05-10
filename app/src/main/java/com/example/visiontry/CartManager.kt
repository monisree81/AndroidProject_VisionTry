package com.example.visiontry

// CartManager is a singleton — one shared cart for the whole app
object CartManager {

    // This list holds all items in the cart
    private val cartItems = mutableListOf<CartItem>()

    fun addToCart(product: Product) {
        // Check if product is already in cart
        val existing = cartItems.find { it.product.id == product.id }
        if (existing != null) {
            // If yes, increase quantity
            existing.quantity++
        } else {
            // If no, add new item
            cartItems.add(CartItem(product, 1))
        }
    }

    fun getCartItems(): List<CartItem> = cartItems

    fun getTotalPrice(): Double {
        return cartItems.sumOf { it.product.price * it.quantity }
    }

    fun getCartCount(): Int = cartItems.sumOf { it.quantity }

    fun removeFromCart(productId: String) {
        cartItems.removeAll { it.product.id == productId }
    }

    fun clearCart() {
        cartItems.clear()
    }
}

// CartItem holds a product and how many of it are in the cart
data class CartItem(
    val product: Product,
    var quantity: Int = 1
)