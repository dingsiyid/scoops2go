package Scoops2Go.scoops2goapi.infrastructure;

import Scoops2Go.scoops2goapi.dto.OrderDTO;
import Scoops2Go.scoops2goapi.dto.PaymentDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class StubPaymentGatewayTest {

    private StubPaymentGateway paymentGateway;

    @BeforeEach
    void setUp() {
        paymentGateway = new StubPaymentGateway();
    }

    // ============================================
    // VI. Component and Integration Tests - StubPaymentGateway
    // ============================================

    @Test
    void shouldReturnSuccessForValidOrder() {
        OrderDTO orderDTO = new OrderDTO(
                1L, LocalDateTime.now(), BigDecimal.valueOf(10.00), BigDecimal.valueOf(2.50), 25, null, List.of()
        );

        PaymentDTO result = paymentGateway.processPayment(orderDTO);

        assertTrue(result.success());
        assertNotNull(result.transactionId());
        assertFalse(result.transactionId().isEmpty());
        assertEquals("Payment successful.", result.message());
    }

    @Test
    void shouldGenerateUniqueTransactionIds() {
        OrderDTO orderDTO = new OrderDTO(
                1L, LocalDateTime.now(), BigDecimal.valueOf(10.00), BigDecimal.valueOf(2.50), 25, null, List.of()
        );

        PaymentDTO result1 = paymentGateway.processPayment(orderDTO);
        PaymentDTO result2 = paymentGateway.processPayment(orderDTO);

        assertNotEquals(result1.transactionId(), result2.transactionId());
    }

    @Test
    void shouldHandleEmptyOrderSuccessfully() {
        OrderDTO orderDTO = new OrderDTO(
                1L, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.valueOf(2.50), 25, null, new ArrayList<>()
        );

        PaymentDTO result = paymentGateway.processPayment(orderDTO);

        assertTrue(result.success());
        assertNotNull(result.transactionId());
    }
}