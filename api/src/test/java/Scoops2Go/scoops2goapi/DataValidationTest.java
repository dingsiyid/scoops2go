package Scoops2Go.scoops2goapi;

import Scoops2Go.scoops2goapi.dto.OrderDTO;
import Scoops2Go.scoops2goapi.dto.ProductDTO;
import Scoops2Go.scoops2goapi.dto.TreatDTO;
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
public class DataValidationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    // ============================================
    // ProductName: Max length 100 characters
    // ============================================

    @Test
    void shouldRejectProductNameExceedingMaxLength() {
        ProductDTO product = new ProductDTO(
                1L, "a".repeat(101), BigDecimal.valueOf(2.00), null, null, "CONE"
        );

        List<ProductDTO> products = List.of(product);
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

        HttpEntity<OrderDTO> request = new HttpEntity<>(orderDTO, getHeaders());
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/order",
                request,
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(),
                "101-char name should be rejected with 400");
    }

    // ============================================
    // ProductDesc: Max length 500 characters
    // ============================================

    @Test
    void shouldRejectProductDescExceedingMaxLength() {
        ProductDTO product = new ProductDTO(
                1L, "Waffle Cone", BigDecimal.valueOf(2.00), "d".repeat(501), null, "CONE"
        );

        List<ProductDTO> products = List.of(product);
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

        HttpEntity<OrderDTO> request = new HttpEntity<>(orderDTO, getHeaders());
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/order",
                request,
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(),
                "501-char description should be rejected with 400");
    }

    // ============================================
    // ProductType: Enum validation (CONE, FLAVOUR, TOPPING)
    // ============================================

    @Test
    void shouldRejectInvalidProductType() {
        ProductDTO product = new ProductDTO(
                1L, "Invalid Item", BigDecimal.valueOf(2.00), null, null, "INVALID_TYPE"
        );

        List<ProductDTO> products = List.of(product);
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

        HttpEntity<OrderDTO> request = new HttpEntity<>(orderDTO, getHeaders());
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/order",
                request,
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(),
                "INVALID_TYPE should be rejected with 400");
    }

    // ============================================
    // OrderTime: Non-null constraint validation
    // ============================================

    @Test
    void shouldRejectOrderCreationWithNullOrderTime() {
        ProductDTO product = new ProductDTO(
                1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"
        );

        List<ProductDTO> products = List.of(product);
        TreatDTO treat = new TreatDTO(products);
        OrderDTO orderDTO = new OrderDTO(
                0L,
                null,
                BigDecimal.valueOf(2.00),
                BigDecimal.valueOf(2.50),
                15,
                null,
                List.of(treat)
        );

        HttpEntity<OrderDTO> request = new HttpEntity<>(orderDTO, getHeaders());
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/order",
                request,
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(),
                "Null orderTime should be rejected on creation");
    }
}
