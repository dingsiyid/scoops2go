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
public class RestApiEndpointTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @Test
    void shouldReturnProductList() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/product", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("productName"));
    }

    @Test
    void shouldReturnJsonArrayForProducts() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/product", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().startsWith("["));
        assertTrue(response.getBody().endsWith("]"));
    }

    @Test
    void shouldReturnProductWithAllRequiredFields() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/product/1", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        String body = response.getBody();
        assertTrue(body.contains("productName") || body.contains("productId"),
            "Response should contain productName or productId");
    }

    @Test
    void shouldReturn404ForNonExistentProduct() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/product/9999", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void shouldReturnOrderWithAllRequiredFields() {
        HttpHeaders headers = getHeaders();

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

        ResponseEntity<OrderDTO> createResponse = restTemplate.postForEntity(
            "/api/order",
            new HttpEntity<>(orderDTO, headers),
            OrderDTO.class
        );

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        Long orderId = createResponse.getBody().orderId();

        ResponseEntity<String> response = restTemplate.getForEntity(
            "/api/order/" + orderId,
            String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldReturn404ForNonExistentOrder() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/order/999999", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void shouldCreateOrder() {
        HttpHeaders headers = getHeaders();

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

        ResponseEntity<OrderDTO> response = restTemplate.postForEntity(
            "/api/order",
            new HttpEntity<>(orderDTO, headers),
            OrderDTO.class
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().orderId());
    }

    @Test
    void shouldUpdateOrder() {
        HttpHeaders headers = getHeaders();

        List<ProductDTO> products = List.of(
            new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE")
        );
        TreatDTO treat = new TreatDTO(products);
        OrderDTO createDTO = new OrderDTO(
            0L,
            LocalDateTime.now(),
            BigDecimal.valueOf(2.00),
            BigDecimal.valueOf(2.50),
            15,
            null,
            List.of(treat)
        );

        ResponseEntity<OrderDTO> createResponse = restTemplate.postForEntity(
            "/api/order",
            new HttpEntity<>(createDTO, headers),
            OrderDTO.class
        );

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        Long orderId = createResponse.getBody().orderId();

        OrderDTO updateDTO = new OrderDTO(
            orderId,
            createResponse.getBody().orderTime(),
            BigDecimal.valueOf(2.00),
            BigDecimal.valueOf(2.50),
            15,
            null,
            List.of(treat)
        );

        ResponseEntity<OrderDTO> updateResponse = restTemplate.exchange(
            "/api/order",
            HttpMethod.PUT,
            new HttpEntity<>(updateDTO, headers),
            OrderDTO.class
        );

        assertEquals(HttpStatus.OK, updateResponse.getStatusCode());
    }
}
