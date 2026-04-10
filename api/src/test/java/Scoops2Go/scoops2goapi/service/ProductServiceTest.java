package Scoops2Go.scoops2goapi.service;

import Scoops2Go.scoops2goapi.dto.ProductDTO;
import Scoops2Go.scoops2goapi.exception.ResourceNotFoundException;
import Scoops2Go.scoops2goapi.model.Cone;
import Scoops2Go.scoops2goapi.model.Flavor;
import Scoops2Go.scoops2goapi.model.Product;
import Scoops2Go.scoops2goapi.model.Topping;
import Scoops2Go.scoops2goapi.infrastructure.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product cone;
    private Product flavor;
    private Product topping;

    @BeforeEach
    void setUp() {
        cone = new Cone("Waffle Cone", BigDecimal.valueOf(2.00), "A classic waffle cone", List.of("Wheat flour", "sugar"));
        ReflectionTestUtils.setField(cone, "id", 1L);

        flavor = new Flavor("Vanilla", BigDecimal.valueOf(1.00), "Classic vanilla", List.of("Milk", "cream"));
        ReflectionTestUtils.setField(flavor, "id", 2L);

        topping = new Topping("Sprinkles", BigDecimal.valueOf(0.50), "Colorful sprinkles", List.of("Sugar", "food coloring"));
        ReflectionTestUtils.setField(topping, "id", 4L);
    }

    // ============================================
    // II. Component Tests - ProductService
    // ============================================

    @Test
    void shouldGetProductByIdWhenExists() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));

        ProductDTO result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.productId());
        assertEquals("Waffle Cone", result.productName());
        assertEquals(BigDecimal.valueOf(2.00), result.price());
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenProductNotExists() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.getProductById(999L));
    }

    @Test
    void shouldGetProductsWhenDataExists() {
        when(productRepository.findAll()).thenReturn(List.of(cone, flavor, topping));

        List<ProductDTO> result = productService.getProducts();

        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    void shouldReturnEmptyListWhenNoData() {
        when(productRepository.findAll()).thenReturn(List.of());

        List<ProductDTO> result = productService.getProducts();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}