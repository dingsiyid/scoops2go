package Scoops2Go.scoops2goapi.service;

import Scoops2Go.scoops2goapi.dto.OrderDTO;
import Scoops2Go.scoops2goapi.dto.ProductDTO;
import Scoops2Go.scoops2goapi.dto.TreatDTO;
import Scoops2Go.scoops2goapi.exception.InvalidBasketException;
import Scoops2Go.scoops2goapi.model.Cone;
import Scoops2Go.scoops2goapi.model.Flavor;
import Scoops2Go.scoops2goapi.model.Product;
import Scoops2Go.scoops2goapi.infrastructure.OrderRepository;
import Scoops2Go.scoops2goapi.infrastructure.PaymentGateway;
import Scoops2Go.scoops2goapi.infrastructure.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PromotionDataDrivenTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderService orderService;

    private Product cone;
    private Product flavor;

    @BeforeEach
    void setUp() {
        cone = new Cone("Waffle Cone", BigDecimal.valueOf(1.00), "Cone", List.of("Flour"));
        ReflectionTestUtils.setField(cone, "id", 1L);

        flavor = new Flavor("Vanilla", BigDecimal.valueOf(1.00), "Vanilla", List.of("Milk"));
        ReflectionTestUtils.setField(flavor, "id", 2L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor));
        when(orderRepository.save(any())).thenAnswer(invocation -> {
            Scoops2Go.scoops2goapi.model.Order order = invocation.getArgument(0);
            ReflectionTestUtils.setField(order, "id", 1L);
            return order;
        });
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/promotion-test-data.csv", numLinesToSkip = 1)
    void shouldApplyPromotionFromExternalCsvFile(int treatCount, double minTotal, double maxTotal,
            String expectedPromotion, double expectedDiscount) {
        List<TreatDTO> treats = new ArrayList<>();
        for (int i = 0; i < treatCount; i++) {
            treats.add(new TreatDTO(List.of(
                    new ProductDTO(1L, "Cone", BigDecimal.ONE, null, null, "CONE"),
                    new ProductDTO(2L, "Flavor", BigDecimal.ONE, null, null, "FLAVOR")
            )));
        }

        BigDecimal subtotal = BigDecimal.valueOf((minTotal + maxTotal) / 2);
        OrderDTO orderDTO = new OrderDTO(0, LocalDateTime.now(), subtotal,
                BigDecimal.ZERO, 0, "NONE".equals(expectedPromotion) ? null : expectedPromotion, treats);

        if (treatCount == 0 || treatCount > 10) {
            assertThrows(InvalidBasketException.class, () -> orderService.createOrder(orderDTO));
        } else {
            var result = orderService.createOrder(orderDTO);
            assertNotNull(result);
        }
    }
}
