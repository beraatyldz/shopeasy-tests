package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class ContractTest {

    private ShoppingCart cart;
    private PriceCalculator calculator;
    private Product product;

    @BeforeEach
    void setUp() {
        cart       = new ShoppingCart();
        calculator = new PriceCalculator();
        product    = new Product("P001", "Widget", 10.0, 50);
    }

    // ==========================================
    // TASK 3: DESIGN BY CONTRACT TESTS
    // ==========================================

    @Test
    void addItem_nullProduct_shouldViolatePreCondition() {
        assertThatThrownBy(() -> cart.addItem(null, 1))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void addItem_invalidQuantity_shouldViolatePreCondition() {
        assertThatThrownBy(() -> cart.addItem(product, 0))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void addItem_validInput_shouldNotThrow() {
        assertThatCode(() -> cart.addItem(product, 3)).doesNotThrowAnyException();
    }

    @Test
    void applyDiscount_invalidDiscountRate_shouldViolatePreCondition() {
        assertThatThrownBy(() -> cart.applyDiscount(-5.0))
                .isInstanceOf(AssertionError.class);

        assertThatThrownBy(() -> cart.applyDiscount(105.0))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void applyDiscount_validDiscountRate_shouldNotThrow() {
        cart.addItem(product, 2);
        assertThatCode(() -> cart.applyDiscount(15.0)).doesNotThrowAnyException();
    }

    @Test
    void calculate_invalidBasePrice_shouldViolatePreCondition() {
        assertThatThrownBy(() -> calculator.calculate(-1.0, 10, 20))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void calculate_invalidDiscountOrTax_shouldViolatePreCondition() {
        assertThatThrownBy(() -> calculator.calculate(100, -10, 20))
                .isInstanceOf(AssertionError.class);

        assertThatThrownBy(() -> calculator.calculate(100, 10, 120))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void calculate_validInputs_shouldNotThrowAndReturnCorrectPrice() {
        assertThatCode(() -> {
            double res = calculator.calculate(100.0, 10.0, 20.0);
            assertThat(res).isEqualTo(108.0);
        }).doesNotThrowAnyException();
    }
}