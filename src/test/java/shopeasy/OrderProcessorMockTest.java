package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderProcessorMockTest {

    @Mock
    private InventoryService inventoryService;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderProcessor orderProcessor;

    private ShoppingCart cart;
    private Product widget;

    @BeforeEach
    void setUp() {
        cart   = new ShoppingCart();
        widget = new Product("P001", "Widget", 25.0, 100);
    }

    // ==========================================
    // TASK 5: MOCKS & STUBS (MOCKITO TESTS)
    // ==========================================

    /**
     * Scenario 1: Happy path — inventory available, payment succeeds -> non-null Order returned.
     */
    @Test
    void process_inventoryOkAndPaymentOk_returnsOrder() {
        cart.addItem(widget, 2); // Total = 50.0

        when(inventoryService.isAvailable(widget, 2)).thenReturn(true);
        when(paymentGateway.charge("customer-1", 50.0)).thenReturn(true);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNotNull();
        assertThat(order.getCustomerId()).isEqualTo("customer-1");
        assertThat(order.getTotal()).isEqualTo(50.0);
        verify(paymentGateway).charge("customer-1", 50.0);
    }

    /**
     * Scenario 2: Inventory failure — isAvailable() returns false for at least one item
     * -> method returns null AND charge() is NEVER called.
     */
    @Test
    void process_inventoryInsufficient_returnsNullAndNeverCharges() {
        cart.addItem(widget, 5);

        when(inventoryService.isAvailable(widget, 5)).thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();
        // Verification rule from javadoc
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }

    /**
     * Scenario 3: Payment failure — inventory OK, charge() returns false -> method returns null.
     */
    @Test
    void process_paymentFails_returnsNull() {
        cart.addItem(widget, 2); // Total = 50.0

        when(inventoryService.isAvailable(widget, 2)).thenReturn(true);
        when(paymentGateway.charge("customer-1", 50.0)).thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();
        verify(paymentGateway).charge("customer-1", 50.0);
    }

    /**
     * Scenario 4: Partial quantity — Expected behaviour: if any item fails stock check,
     * the whole order fails and returns null.
     */
    @Test
    void process_partialQuantityFailureInCart_returnsNull() {
        Product banana = new Product("P002", "Banana", 10.0, 20);
        cart.addItem(widget, 1);  // Available
        cart.addItem(banana, 30); // NOT Available (Partial failure)

        when(inventoryService.isAvailable(widget, 1)).thenReturn(true);
        when(inventoryService.isAvailable(banana, 30)).thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }
}