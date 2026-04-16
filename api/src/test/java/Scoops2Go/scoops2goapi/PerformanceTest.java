package Scoops2Go.scoops2goapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import Scoops2Go.scoops2goapi.dto.OrderDTO;
import Scoops2Go.scoops2goapi.dto.TreatDTO;
import Scoops2Go.scoops2goapi.dto.ProductDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PerformanceTest {

    @Autowired
    private TestRestTemplate restTemplate;

    // ============================================
    // REQ-PER-002: API GET /api/product response time <= 500ms (95th percentile)
    // ============================================

    @Test
    void shouldRespondToProductListWithin500ms() {
        long startTime = System.currentTimeMillis();

        ResponseEntity<String> response = restTemplate.getForEntity("/api/product", String.class);

        long duration = System.currentTimeMillis() - startTime;

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(
            duration <= 500,
            "Response time should be <= 500ms, actual: " + duration + "ms"
        );
    }

    @Test
    void shouldRespondToProductByIdWithin500ms() {
        long startTime = System.currentTimeMillis();

        ResponseEntity<String> response = restTemplate.getForEntity("/api/product/1", String.class);

        long duration = System.currentTimeMillis() - startTime;

        assertNotEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(
            duration <= 500,
            "Response time should be <= 500ms, actual: " + duration + "ms"
        );
    }

    @Test
    void shouldHandleConcurrentProductRequests() {
        int concurrentRequests = 10;
        long[] responseTimes = new long[concurrentRequests];
        Thread[] threads = new Thread[concurrentRequests];

        for (int i = 0; i < concurrentRequests; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                long start = System.currentTimeMillis();
                restTemplate.getForEntity("/api/product", String.class);
                responseTimes[index] = System.currentTimeMillis() - start;
            });
            threads[i].start();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                fail("Thread interrupted");
            }
        }

        long p95Time = calculatePercentile(responseTimes, 95);
        assertTrue(
            p95Time <= 500,
            "95th percentile response time should be <= 500ms, actual: " + p95Time + "ms"
        );
    }

    // ============================================
    // REQ-PER-001: Confirmation message within 3 sec avg, 6 sec max
    // ============================================

    @Test
    void shouldCompleteCheckoutWithin6Seconds() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        List<ProductDTO> products = List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.50), null, null, "FLAVOUR")
        );
        TreatDTO treat = new TreatDTO(products);
        OrderDTO orderDTO = new OrderDTO(
                0L,
                LocalDateTime.now(),
                BigDecimal.valueOf(3.50),
                BigDecimal.valueOf(2.50),
                15,
                null,
                List.of(treat)
        );

        long startTime = System.currentTimeMillis();

        HttpEntity<OrderDTO> request = new HttpEntity<>(orderDTO, headers);
        ResponseEntity<OrderDTO> response = restTemplate.postForEntity(
                "/api/order",
                request,
                OrderDTO.class
        );

        long duration = System.currentTimeMillis() - startTime;

        assertNotEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(
            duration <= 6000,
            "Checkout should complete within 6 seconds, actual: " + duration + "ms"
        );
    }

    @Test
    void shouldCompleteOrderCreationWithin3SecondsOnAverage() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        int iterations = 5;
        long totalTime = 0;

        for (int i = 0; i < iterations; i++) {
            List<ProductDTO> products = List.of(
                    new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE")
            );
            TreatDTO treat = new TreatDTO(products);
            OrderDTO orderDTO = new OrderDTO(
                    0L,
                    LocalDateTime.now(),
                    BigDecimal.valueOf(2.00),
                    BigDecimal.valueOf(2.50),
                    15,
                    null,
                    List.of(treat)
            );

            long startTime = System.currentTimeMillis();

            HttpEntity<OrderDTO> request = new HttpEntity<>(orderDTO, headers);
            restTemplate.postForEntity("/api/order", request, OrderDTO.class);

            totalTime += (System.currentTimeMillis() - startTime);
        }

        long averageTime = totalTime / iterations;
        assertTrue(
            averageTime <= 3000,
            "Average checkout time should be <= 3 seconds, actual: " + averageTime + "ms"
        );
    }

    // ============================================
    // REQ-PER-003: Delivery time calculation <= 1 second
    // ============================================

    @Test
    void shouldCalculateDeliveryTimeWithin1Second() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        List<ProductDTO> products = List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE")
        );
        TreatDTO treat = new TreatDTO(products);
        OrderDTO orderDTO = new OrderDTO(
                1L,
                LocalDateTime.now(),
                BigDecimal.valueOf(2.00),
                BigDecimal.valueOf(2.50),
                25,
                null,
                List.of(treat)
        );

        long startTime = System.currentTimeMillis();

        HttpEntity<OrderDTO> request = new HttpEntity<>(orderDTO, headers);
        restTemplate.postForEntity("/api/order", request, OrderDTO.class);

        long duration = System.currentTimeMillis() - startTime;

        assertTrue(
            duration <= 1000,
            "Delivery time calculation should complete within 1 second, actual: " + duration + "ms"
        );
    }

    // ============================================
    // REQ-PER-004: System maintains 99.5% uptime
    // ============================================

    @Test
    void shouldMaintainHighAvailability() {
        int totalRequests = 100;
        int successfulRequests = 0;

        for (int i = 0; i < totalRequests; i++) {
            try {
                ResponseEntity<String> response = restTemplate.getForEntity("/api/product", String.class);
                if (response.getStatusCode() == HttpStatus.OK) {
                    successfulRequests++;
                }
            } catch (Exception e) {
                // Request failed
            }
        }

        double uptimePercentage = (successfulRequests * 100.0) / totalRequests;
        assertTrue(
            uptimePercentage >= 99.5,
            "System should maintain 99.5% uptime, actual: " + uptimePercentage + "%"
        );
    }

    // Helper method to calculate percentile
    private long calculatePercentile(long[] values, int percentile) {
        long[] sorted = values.clone();
        java.util.Arrays.sort(sorted);
        int index = (int) Math.ceil((percentile / 100.0) * sorted.length) - 1;
        return sorted[Math.max(index, 0)];
    }
}
