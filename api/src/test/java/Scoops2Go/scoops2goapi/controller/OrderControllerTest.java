package Scoops2Go.scoops2goapi.controller;

import Scoops2Go.scoops2goapi.dto.*;
import Scoops2Go.scoops2goapi.model.*;
import Scoops2Go.scoops2goapi.infrastructure.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class OrderControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        orderRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        orderRepository.deleteAll();
    }

    // ============================================
    // V. Order Lifecycle Integration Tests
    // POST /api/order - Create Order
    // ============================================

    @Test
    void shouldCreateOrderAndReturn201() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, null, BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        ResponseEntity<OrderDTO> response = restTemplate.postForEntity("/api/order", orderDTO, OrderDTO.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().orderId() > 0);
    }

    @Test
    void shouldReturnEmptyOrderWithDeliveryFee() {
        OrderDTO orderDTO = new OrderDTO(
                0, null, BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of()
        );

        ResponseEntity<OrderDTO> response = restTemplate.postForEntity("/api/order", orderDTO, OrderDTO.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, BigDecimal.valueOf(2.50).compareTo(response.getBody().deliveryCost()));
        assertEquals(0, BigDecimal.valueOf(2.50).compareTo(response.getBody().orderTotal()));
    }

    // ============================================
    // GET /api/order/{id} - Get Order by ID
    // ============================================

    @Test
    void shouldGetOrderById() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, null, BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        ResponseEntity<OrderDTO> createResponse = restTemplate.postForEntity("/api/order", orderDTO, OrderDTO.class);
        Long orderId = createResponse.getBody().orderId();

        ResponseEntity<OrderDTO> getResponse = restTemplate.getForEntity("/api/order/" + orderId, OrderDTO.class);

        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertNotNull(getResponse.getBody());
        assertEquals(orderId, getResponse.getBody().orderId());
    }

    @Test
    void shouldReturn404ForNonExistentOrder() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/order/999", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // ============================================
    // PUT /api/order - Update Order
    // ============================================

    @Test
    void shouldUpdateOrder() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, null, BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        ResponseEntity<OrderDTO> createResponse = restTemplate.postForEntity("/api/order", orderDTO, OrderDTO.class);
        Long orderId = createResponse.getBody().orderId();

        TreatDTO updatedTreat = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR"),
                new ProductDTO(3L, "Chocolate", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO updatedOrder = new OrderDTO(
                orderId, null, BigDecimal.valueOf(4.00), BigDecimal.valueOf(2.50), 25, null, List.of(updatedTreat)
        );

        HttpEntity<OrderDTO> request = new HttpEntity<>(updatedOrder);
        ResponseEntity<OrderDTO> updateResponse = restTemplate.exchange("/api/order", HttpMethod.PUT, request, OrderDTO.class);

        assertEquals(HttpStatus.OK, updateResponse.getStatusCode());
        assertNotNull(updateResponse.getBody());
    }

    // ============================================
    // POST /api/order/{id}/checkout - Checkout
    // ============================================

    @Test
    void shouldCheckoutOrderSuccessfully() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, null, BigDecimal.valueOf(3.00), BigDecimal.valueOf(2.50), 25, null, List.of(treatDTO)
        );

        ResponseEntity<OrderDTO> createResponse = restTemplate.postForEntity("/api/order", orderDTO, OrderDTO.class);
        Long orderId = createResponse.getBody().orderId();

        CheckoutDTO checkoutDTO = new CheckoutDTO(true, "tx123", createResponse.getBody(), null);

        HttpEntity<CheckoutDTO> request = new HttpEntity<>(checkoutDTO);
        ResponseEntity<CheckoutDTO> checkoutResponse = restTemplate.exchange(
                "/api/order/" + orderId + "/checkout",
                HttpMethod.POST,
                request,
                CheckoutDTO.class
        );

        assertEquals(HttpStatus.OK, checkoutResponse.getStatusCode());
        assertNotNull(checkoutResponse.getBody());
        assertTrue(checkoutResponse.getBody().paid());
        assertNotNull(checkoutResponse.getBody().transactionId());
        assertFalse(checkoutResponse.getBody().transactionId().isEmpty());
    }

    // ============================================
    // DELETE /api/order/{id} - Delete Order
    // ============================================

    @Test
    void shouldDeleteOrderAndReturn204() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, null, BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        ResponseEntity<OrderDTO> createResponse = restTemplate.postForEntity("/api/order", orderDTO, OrderDTO.class);
        Long orderId = createResponse.getBody().orderId();

        restTemplate.delete("/api/order/" + orderId);

        ResponseEntity<String> getResponse = restTemplate.getForEntity("/api/order/" + orderId, String.class);

        assertEquals(HttpStatus.NOT_FOUND, getResponse.getStatusCode());
    }
}