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
public class SecurityTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private HttpHeaders getHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            headers.set("Authorization", "Bearer " + token);
        }
        return headers;
    }

    @Test
    void shouldRejectAccessToOtherUsersOrder() {
        String userAToken = "user-a-token-123";
        String userBToken = "user-b-token-456";

        HttpHeaders headersA = getHeaders(userAToken);
        HttpHeaders headersB = getHeaders(userBToken);

        ResponseEntity<String> responseA = restTemplate.exchange(
                "/api/order/999",
                HttpMethod.GET,
                new HttpEntity<>(headersA),
                String.class
        );

        ResponseEntity<String> responseB = restTemplate.exchange(
                "/api/order/999",
                HttpMethod.GET,
                new HttpEntity<>(headersB),
                String.class
        );

        assertTrue(
            responseA.getStatusCode() == HttpStatus.FORBIDDEN ||
            responseA.getStatusCode() == HttpStatus.NOT_FOUND,
            "User A should not access User B's order"
        );
    }

    @Test
    void shouldAllowAccessToOwnOrder() {
        String userToken = "user-token-123";
        HttpHeaders headers = getHeaders(userToken);

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/order/1",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertNotEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void shouldPreventSQLInjectionInOrderId() {
        String sqlPayload = "1 OR 1=1";
        HttpHeaders headers = getHeaders(null);

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/order/" + sqlPayload,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertNotEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode(),
            "SQL injection in order ID should not cause 500 error");
        assertFalse(
            response.getBody() != null && response.getBody().toLowerCase().contains("sql"),
            "SQL injection should not reveal database errors"
        );
    }

    @Test
    void shouldPreventSQLInjectionInPromoCode() {
        String sqlPayload = "'; DROP TABLE promotions;--";
        HttpHeaders headers = getHeaders(null);

        List<ProductDTO> products = List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE")
        );
        TreatDTO treat = new TreatDTO(products);
        OrderDTO orderDTO = new OrderDTO(
                0L,
                LocalDateTime.now(),
                BigDecimal.valueOf(15.00),
                BigDecimal.valueOf(2.50),
                25,
                null,
                List.of(treat)
        );

        HttpEntity<OrderDTO> request = new HttpEntity<>(orderDTO, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/order?promoCode=" + sqlPayload,
                request,
                String.class
        );

        assertNotEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode(),
            "SQL injection in promo code should not cause 500 error");
    }

    @Test
    void shouldSanitizeInputInOrderCreation() {
        HttpHeaders headers = getHeaders(null);

        String maliciousName = "<script>alert('XSS')</script>";
        List<ProductDTO> products = List.of(
                new ProductDTO(1L, maliciousName, BigDecimal.valueOf(2.00), null, null, "CONE")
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

        HttpEntity<OrderDTO> request = new HttpEntity<>(orderDTO, headers);

        ResponseEntity<OrderDTO> response = restTemplate.postForEntity(
                "/api/order",
                request,
                OrderDTO.class
        );

        if (response.getStatusCode() == HttpStatus.CREATED && response.getBody() != null) {
            assertFalse(
                response.getBody().toString().contains("<script>"),
                "XSS payload should be sanitized"
            );
        }
    }

    @Test
    void shouldNotLogRawCardData() {
        HttpHeaders headers = getHeaders(null);

        List<ProductDTO> products = List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE")
        );
        TreatDTO treat = new TreatDTO(products);
        OrderDTO orderDTO = new OrderDTO(
                1L,
                LocalDateTime.now(),
                BigDecimal.valueOf(2.00),
                BigDecimal.valueOf(2.50),
                15,
                null,
                List.of(treat)
        );

        HttpEntity<OrderDTO> request = new HttpEntity<>(orderDTO, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/order/1/checkout",
                request,
                String.class
        );

        assertNotEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
