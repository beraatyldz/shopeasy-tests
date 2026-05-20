package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class PriceCalculatorSpecTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    @ParameterizedTest(name = "Valid input {index}: basePrice={0}, discount={1}, tax={2} -> expected={3}")
    @CsvSource({
            "100.0, 10.0, 20.0, 108.0",
            "0.0,   10.0, 20.0, 0.0",
            "100.0, 0.0,  20.0, 120.0",
            "100.0, 10.0, 0.0,  90.0",
            "100.0, 100.0,20.0, 0.0",
            "100.0, 0.0,  100.0,200.0",
            "0.0,   0.0,  0.0,  0.0"
    })
    void testCalculateWithValidInputsAndBoundaries(double basePrice, double discountRate, double taxRate, double expected) {
        double actual = calculator.calculate(basePrice, discountRate, taxRate);
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual, 0.001);
    }

    @ParameterizedTest(name = "Invalid input {index}: basePrice={0}, discount={1}, tax={2} -> expected={3}")
    @CsvSource({
            "-100.0, 10.0,  20.0,  -108.0",
            "100.0,  -5.0,  20.0,  126.0",
            "100.0,  105.0, 20.0,  -6.0",
            "100.0,  10.0,  -5.0,  85.5"
    })
    void testCalculateWithInvalidInputsOffPoints(double basePrice, double discountRate, double taxRate, double expected) {
        double actual = calculator.calculate(basePrice, discountRate, taxRate);
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual, 0.001);
    }
}