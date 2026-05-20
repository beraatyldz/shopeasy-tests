package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Task 2 – Structural Testing &amp; Code Coverage (Chapter 3)
 *
 * <p>Target class: {@link ShoppingCart}
 *
 * <h3>Workflow</h3>
 * <ol>
 *   <li>Write an initial test suite based on the specification (Javadoc of ShoppingCart).</li>
 *   <li>Run {@code mvn test} to generate the JaCoCo report:
 *       <pre>  target/site/jacoco/index.html</pre></li>
 *   <li>Open the report, navigate to {@code ShoppingCart}, and identify uncovered branches.</li>
 *   <li>Add tests specifically to cover those branches until branch coverage &gt;= 80%.</li>
 *   <li>Take a screenshot of the final JaCoCo summary and put it in {@code report/jacoco-screenshot.png}.</li>
 * </ol>
 *
 * <h3>Branches to think about</h3>
 * <ul>
 *   <li>{@code addItem}: product already in cart vs. new product</li>
 *   <li>{@code removeItem}: product found vs. not found in cart</li>
 *   <li>{@code updateQuantity}: product found vs. not found, quantity valid vs. invalid</li>
 *   <li>{@code applyDiscount}: zero discount, positive discount</li>
 *   <li>{@code total}: empty cart vs. non-empty cart</li>
 * </ul>
 *
 * <h3>Bonus (PIT Mutation Testing)</h3>
 * Run: {@code mvn org.pitest:pitest-maven:mutationCoverage}
 * <br>Examine the HTML report in {@code target/pit-reports/}. Find two surviving mutants,
 * explain why each survived, and describe a test that would kill it. Add this analysis
 * to your reflection report.
 */
class ShoppingCartStructuralTest {

    private ShoppingCart cart;
    private Product apple;
    private Product banana;

    @BeforeEach
    void setUp() {
        cart   = new ShoppingCart();
        apple  = new Product("P001", "Apple",  1.50, 100);
        banana = new Product("P002", "Banana", 0.80, 50);
    }

    // -----------------------------------------------------------------------
    // TODO: Write your tests below.
    //
    // Start with happy-path tests, then add tests that target specific branches.
    //
    // HINT: Run `mvn test` after every few tests to see coverage progress.
    // -----------------------------------------------------------------------

}
// ==========================================
// TASK 2: STRUCTURAL TESTING & CODE COVERAGE
// ==========================================

@Test
void testAddItem_NewProduct_ShouldAddAsNewProductLine() {
    // Sepet boş, yeni ürün ekliyoruz (Dal: Ürün sepette yok)
    cart.addItem(apple, 3);

    assertThat(cart.itemCount()).isEqualTo(1);
    assertThat(cart.getItems().get(0).getProduct().getId()).isEqualTo("P001");
    assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(3);
}

@Test
void testAddItem_ExistingProduct_ShouldCombineQuantities() {
    // Aynı ürünü iki kez ekliyoruz (Dal: Ürün sepette zaten var)
    cart.addItem(apple, 2);
    cart.addItem(apple, 5);

    assertThat(cart.itemCount()).isEqualTo(1);
    assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(7);
}

@Test
void testRemoveItem_ProductExists_ShouldRemoveFromCart() {
    cart.addItem(apple, 2);
    cart.addItem(banana, 1);

    // Var olan ürünü siliyoruz (Dal: Ürün bulundu)
    cart.removeItem("P001");

    assertThat(cart.itemCount()).isEqualTo(1);
    assertThat(cart.getItems().get(0).getProduct().getId()).isEqualTo("P002");
}

@Test
void testRemoveItem_ProductDoesNotExist_ShouldDoNothing() {
    cart.addItem(apple, 2);

    // Olmayan bir ID'yi silmeye çalışıyoruz (Dal: Ürün bulunamadı)
    cart.removeItem("NON_EXISTENT_ID");

    assertThat(cart.itemCount()).isEqualTo(1);
}

@Test
void testUpdateQuantity_InvalidQuantity_ShouldThrowException() {
    cart.addItem(apple, 2);

    // Miktar 0 veya negatif (Dal: quantity <= 0)
    assertThatThrownBy(() -> cart.updateQuantity("P001", 0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Quantity must be > 0");
}

@Test
void testUpdateQuantity_ProductExists_ShouldUpdateQuantity() {
    cart.addItem(apple, 2);

    // Geçerli miktar ve var olan ürün (Dal: Ürün bulundu)
    cart.updateQuantity("P001", 10);

    assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(10);
}

@Test
void testUpdateQuantity_ProductDoesNotExist_ShouldThrowException() {
    cart.addItem(apple, 2);

    // Geçerli miktar ama sepet dışı ürün (Dal: Ürün bulunamadı)
    assertThatThrownBy(() -> cart.updateQuantity("P002", 5))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Product not found in cart");
}

@Test
void testApplyDiscount_ZeroAndPositiveDiscount() {
    cart.addItem(apple, 2); // 2 * 1.50 = 3.00

    // %0 indirim dalı
    double noDiscount = cart.applyDiscount(0);
    assertThat(noDiscount).isEqualTo(3.00);

    // %10 indirim dalı
    double withDiscount = cart.applyDiscount(10);
    assertThat(withDiscount).isEqualTo(2.70);
}

@Test
void testTotal_EmptyCart_ShouldReturnZero() {
    // Boş sepet toplamı (Dal: Döngüye girmeyen sepet)
    assertThat(cart.total()).isEqualTo(0.0);
}

@Test
void testClear_ShouldEmptyTheCart() {
    cart.addItem(apple, 2);
    cart.clear();

    assertThat(cart.itemCount()).isEqualTo(0);
    assertThat(cart.total()).isEqualTo(0.0);
}

@Test
void testToString_ShouldReturnFormattedString() {
    cart.addItem(apple, 2);
    String expectedString = "ShoppingCart{items=1, total=3.00}";
    assertThat(cart.toString()).isEqualTo(expectedString);
}
}