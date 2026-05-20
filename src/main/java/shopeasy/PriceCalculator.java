package shopeasy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A mutable shopping cart that holds {@link CartItem}s.
 * Invariant: total() is always >= 0 after any operation.
 */
public class ShoppingCart {

    private final List<CartItem> items = new ArrayList<>();

    /**
     * Adds a product to the cart.
     */
    public void addItem(Product product, int quantity) {
        // --- TASK 3: PRE-CONDITIONS ---
        assert product != null : "Product cannot be null";
        assert quantity > 0 : "Quantity must be > 0";

        int oldDistinctCount = items.size();

        for (CartItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                // --- TASK 3: POST-CONDITION ---
                assert items.size() >= oldDistinctCount : "Item count decreased invalidly";
                return;
            }
        }
        items.add(new CartItem(product, quantity));
        // --- TASK 3: POST-CONDITION ---
        assert items.size() >= oldDistinctCount : "Item count did not increase/stay same";
    }

    /**
     * Removes all units of the given product from the cart.
     */
    public void removeItem(String productId) {
        items.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    /**
     * Updates the quantity of an existing cart line.
     */
    public void updateQuantity(String productId, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(productId)) {
                item.setQuantity(quantity);
                return;
            }
        }
        throw new IllegalArgumentException("Product not found in cart: " + productId);
    }

    /**
     * Applies a percentage discount to the current total.
     */
    public double applyDiscount(double discountRate) {
        // --- TASK 3: PRE-CONDITION ---
        assert discountRate >= 0 && discountRate <= 100 : "Discount rate must be in [0, 100]";

        double rawTotal = total();
        double discounted = rawTotal - (rawTotal * discountRate / 100);

        // --- TASK 3: POST-CONDITION ---
        if (discountRate > 0) {
            assert discounted <= rawTotal : "Discounted total cannot exceed raw total";
        }
        return discounted;
    }

    /**
     * Returns the sum of all cart-item subtotals.
     */
    public double total() {
        double sum = 0;
        for (CartItem item : items) {
            sum += item.subtotal();
        }
        return sum;
    }

    public int itemCount() {
        return items.size();
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void clear() {
        items.clear();
    }

    @Override
    public String toString() {
        return String.format("ShoppingCart{items=%d, total=%.2f}", items.size(), total());
    }
}