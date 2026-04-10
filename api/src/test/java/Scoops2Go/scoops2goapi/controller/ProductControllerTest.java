package Scoops2Go.scoops2goapi.controller;

import Scoops2Go.scoops2goapi.model.*;
import Scoops2Go.scoops2goapi.infrastructure.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    // ============================================
    // Integration Tests - ProductController
    // ============================================

    @Test
    void shouldGetAllProducts() throws Exception {
        Product cone = new Cone("Waffle Cone", BigDecimal.valueOf(2.00), "A classic waffle cone", List.of("Wheat flour", "sugar"));
        Product flavor = new Flavor("Vanilla", BigDecimal.valueOf(1.00), "Classic vanilla", List.of("Milk", "cream"));
        Product topping = new Topping("Sprinkles", BigDecimal.valueOf(0.50), "Colorful sprinkles", List.of("Sugar", "food coloring"));

        productRepository.save(cone);
        productRepository.save(flavor);
        productRepository.save(topping);

        mockMvc.perform(get("/api/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].productName").value("Waffle Cone"))
                .andExpect(jsonPath("$[1].productName").value("Vanilla"))
                .andExpect(jsonPath("$[2].productName").value("Sprinkles"));
    }

    @Test
    void shouldReturnEmptyListWhenNoProducts() throws Exception {
        mockMvc.perform(get("/api/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldGetProductById() throws Exception {
        Product cone = new Cone("Waffle Cone", BigDecimal.valueOf(2.00), "A classic waffle cone", List.of("Wheat flour", "sugar"));
        Product savedCone = productRepository.save(cone);

        mockMvc.perform(get("/api/product/" + savedCone.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("Waffle Cone"))
                .andExpect(jsonPath("$.price").value(2.00));
    }

    @Test
    void shouldReturn404WhenProductNotFound() throws Exception {
        mockMvc.perform(get("/api/product/999"))
                .andExpect(status().isNotFound());
    }
}