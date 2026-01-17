package com.example.cart;

import com.example.model.Product;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cart class manages shopping cart items using Map<Integer, CartItem>
 *
 * Why Map instead of List?
 * - Map provides O(1) lookup by productId, much faster than List's O(n) search
 * - Prevents duplicate products (same productId will overwrite)
 * - Maintains insertion order with LinkedHashMap for consistent display
 * - Easy to update quantities and remove items by productId
 */
public class Cart {
    // Using LinkedHashMap to maintain insertion order and provide fast lookup
    private Map<Integer, CartItem> items;

    public Cart() {
        // LinkedHashMap maintains insertion order and provides O(1) access by key
        this.items = new LinkedHashMap<>();
    }

    /**
     * Add product to cart - O(1) operation
     * If product already exists, increases quantity
     */
    public void addProduct(Product product, int quantity) {
        CartItem existingItem = items.get(product.getId());

        if (existingItem != null) {
            // Product already in cart, increase quantity
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
        } else {
            // New product, add to cart
            items.put(product.getId(), new CartItem(product, quantity));
        }
    }

    /**
     * Update quantity of a product in cart - O(1) operation
     */
    public void updateQuantity(int productId, int quantity) {
        CartItem item = items.get(productId);
        if (item != null) {
            if (quantity <= 0) {
                // Remove item if quantity is 0 or negative
                items.remove(productId);
            } else {
                item.setQuantity(quantity);
            }
        }
    }

    /**
     * Remove a product from cart - O(1) operation
     */
    public void removeProduct(int productId) {
        items.remove(productId);
    }

    /**
     * Clear all items from cart - O(1) operation (just creates new map)
     */
    public void clearCart() {
        items.clear();
    }

    /**
     * Get all cart items
     */
    public Map<Integer, CartItem> getItems() {
        return items;
    }

    /**
     * Get total number of items in cart
     */
    public int getTotalQuantity() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Get total price of all items in cart
     */
    public double getTotalPrice() {
        return items.values().stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }

    /**
     * Check if cart is empty
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Get number of different products in cart
     */
    public int getItemCount() {
        return items.size();
    }

    @Override
    public String toString() {
        return "Cart{" +
                "items=" + items +
                ", totalQuantity=" + getTotalQuantity() +
                ", totalPrice=" + getTotalPrice() +
                '}';
    }
}
