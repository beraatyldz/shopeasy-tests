
package shopeasy;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import static org.assertj.core.api.Assertions.*;

class ShopEasyPropertyTest {

    // ==========================================
    // TASK 4: PROPERTY-BASED TESTING
    // ==========================================

    /**
     * 1. Property: Identity Property for PriceCalculator.
     * Plain English: A 0% discount and 0% tax must return exactly the original base price.
     * Bug class caught: Caught any logic errors where mathematical calculations mutate or offset the original value even when no rates are applied.
     */
    @Property
    void identityProperty(@ForAll @DoubleRange(min = 0, max = 10000) double basePrice) {
        PriceCalculator calc = new PriceCalculator();
        double result = calc.calculate(basePrice, 0, 0);
        assertThat(result).isEqualTo(basePrice, offset(0.001));
    }

    /**
     * 2. Property: Boundedness / Non-negativity for ShoppingCart.
     * Plain English: The final total of the shopping cart must always be greater than or equal to 0, regardless of the product prices and discounts applied.
     * Bug class caught: Implementation errors where bad calculations or edge-case rates cause negative final totals.
     */
    @Property
    void cartTotalIsAlwaysNonNegative(@ForAll("validProducts") Product product,
                                      @ForAll @DoubleRange(min = 0, max = 100) double discount) {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(product, 1);
        double finalPrice = cart.applyDiscount(discount);
        assertThat(finalPrice).isGreaterThanOrEqualTo(0.0);
    }

    /**
     * 3. Property: Monotonicity for PriceCalculator.
     * Plain English: For any fixed base price and tax rate, increasing the discount rate must never increase the final price.
     * Bug class caught: Caught wrong branch steps or sign swaps (+ instead of -) inside the calculation logic.
     */
    @Property
    void monotonicityProperty(@ForAll @DoubleRange(min = 0, max = 10000) double base,
                              @ForAll @DoubleRange(min = 0, max = 50) double lowDiscount,
                              @ForAll @DoubleRange(min = 51, max = 100) double highDiscount,
                              @ForAll @DoubleRange(min = 0, max = 100) double tax) {
        PriceCalculator calc = new PriceCalculator();
        double priceWithLowDiscount = calc.calculate(base, lowDiscount, tax);
        double priceWithHighDiscount = calc.calculate(base, highDiscount, tax);
        assertThat(priceWithHighDiscount).isLessThanOrEqualTo(priceWithLowDiscount);
    }

    // --- CUSTOM PROVIDER FOR TASK 4 ---
    @Provide
    Arbitrary<Product> validProducts() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(5),
                Arbitraries.doubles().between(0.01, 500.0)
        ).as((name, price) -> new Product("P-" + name, name, price, 100));
    }
}