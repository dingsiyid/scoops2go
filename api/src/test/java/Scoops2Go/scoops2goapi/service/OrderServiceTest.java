package Scoops2Go.scoops2goapi.service;

import Scoops2Go.scoops2goapi.dto.CheckoutDTO;
import Scoops2Go.scoops2goapi.dto.OrderDTO;
import Scoops2Go.scoops2goapi.dto.ProductDTO;
import Scoops2Go.scoops2goapi.dto.TreatDTO;
import Scoops2Go.scoops2goapi.exception.*;
import Scoops2Go.scoops2goapi.model.Product;
import Scoops2Go.scoops2goapi.model.Order;
import Scoops2Go.scoops2goapi.model.Treat;
import Scoops2Go.scoops2goapi.model.Cone;
import Scoops2Go.scoops2goapi.model.Flavor;
import Scoops2Go.scoops2goapi.model.Topping;
import Scoops2Go.scoops2goapi.infrastructure.OrderRepository;
import Scoops2Go.scoops2goapi.infrastructure.PaymentGateway;
import Scoops2Go.scoops2goapi.infrastructure.ProductRepository;
import Scoops2Go.scoops2goapi.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderService orderService;

    private Product cone;
    private Product flavor1;
    private Product flavor2;
    private Product flavor3;
    private Product topping1;

    @BeforeEach
    void setUp() {
        cone = new Cone("Waffle Cone", BigDecimal.valueOf(2.00), "A classic waffle cone", List.of("Wheat flour", "sugar"));
        ReflectionTestUtils.setField(cone, "id", 1L);

        flavor1 = new Flavor("Vanilla", BigDecimal.valueOf(1.00), "Classic vanilla", List.of("Milk", "cream"));
        ReflectionTestUtils.setField(flavor1, "id", 2L);

        flavor2 = new Flavor("Chocolate", BigDecimal.valueOf(1.00), "Rich chocolate", List.of("Milk", "cocoa"));
        ReflectionTestUtils.setField(flavor2, "id", 3L);

        flavor3 = new Flavor("Strawberry", BigDecimal.valueOf(1.00), "Fresh strawberry", List.of("Milk", "strawberry"));
        ReflectionTestUtils.setField(flavor3, "id", 5L);

        topping1 = new Topping("Sprinkles", BigDecimal.valueOf(0.50), "Colorful sprinkles", List.of("Sugar", "food coloring"));
        ReflectionTestUtils.setField(topping1, "id", 4L);
    }

    // ============================================
    // REQ-TREAT: Treat Validation (Cone, Flavor, Topping)
    // ============================================

    @Test
    void shouldRejectTreatWithZeroCones() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));

        InvalidTreatException exception = assertThrows(InvalidTreatException.class,
                () -> orderService.createOrder(orderDTO));
        assertEquals("Treat must contain exactly 1 cone", exception.getMessage());
    }

    @Test
    void shouldRejectTreatWithTwoCones() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(7L, "Sugar Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(7L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));

        InvalidTreatException exception = assertThrows(InvalidTreatException.class,
                () -> orderService.createOrder(orderDTO));
        assertEquals("Treat cannot contain more than 1 cone", exception.getMessage());
    }

    @Test
    void shouldRejectTreatWithZeroFlavors() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));

        InvalidTreatException exception = assertThrows(InvalidTreatException.class,
                () -> orderService.createOrder(orderDTO));
        assertEquals("Treat must contain at least 1 flavour", exception.getMessage());
    }

    @Test
    void shouldAcceptTreatWithThreeFlavors() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR"),
                new ProductDTO(3L, "Chocolate", BigDecimal.valueOf(1.00), null, null, "FLAVOR"),
                new ProductDTO(5L, "Strawberry", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));
        when(productRepository.findById(3L)).thenReturn(Optional.of(flavor2));
        when(productRepository.findById(5L)).thenReturn(Optional.of(flavor3));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDTO result = orderService.createOrder(orderDTO);
        assertNotNull(result);
    }

    @Test
    void shouldRejectTreatWithFourFlavors() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR"),
                new ProductDTO(3L, "Chocolate", BigDecimal.valueOf(1.00), null, null, "FLAVOR"),
                new ProductDTO(5L, "Strawberry", BigDecimal.valueOf(1.00), null, null, "FLAVOR"),
                new ProductDTO(6L, "Mint", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));
        when(productRepository.findById(3L)).thenReturn(Optional.of(flavor2));
        when(productRepository.findById(5L)).thenReturn(Optional.of(flavor3));
        when(productRepository.findById(6L)).thenReturn(Optional.of(flavor3));

        InvalidTreatException exception = assertThrows(InvalidTreatException.class,
                () -> orderService.createOrder(orderDTO));
        assertEquals("Treat cannot contain more than 3 flavours", exception.getMessage());
    }

    @Test
    void shouldRejectTreatWithSixToppings() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR"),
                new ProductDTO(4L, "Sprinkles", BigDecimal.valueOf(0.50), null, null, "TOPPING"),
                new ProductDTO(8L, "Chocolate Chips", BigDecimal.valueOf(0.50), null, null, "TOPPING"),
                new ProductDTO(9L, "Caramel", BigDecimal.valueOf(0.50), null, null, "TOPPING"),
                new ProductDTO(10L, "Nuts", BigDecimal.valueOf(0.50), null, null, "TOPPING"),
                new ProductDTO(11L, "Whipped Cream", BigDecimal.valueOf(0.50), null, null, "TOPPING"),
                new ProductDTO(12L, "Cherry", BigDecimal.valueOf(0.50), null, null, "TOPPING")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));
        when(productRepository.findById(4L)).thenReturn(Optional.of(topping1));
        when(productRepository.findById(8L)).thenReturn(Optional.of(topping1));
        when(productRepository.findById(9L)).thenReturn(Optional.of(topping1));
        when(productRepository.findById(10L)).thenReturn(Optional.of(topping1));
        when(productRepository.findById(11L)).thenReturn(Optional.of(topping1));
        when(productRepository.findById(12L)).thenReturn(Optional.of(topping1));

        InvalidTreatException exception = assertThrows(InvalidTreatException.class,
                () -> orderService.createOrder(orderDTO));
        assertEquals("Treat cannot contain more than 5 toppings", exception.getMessage());
    }

    @Test
    void shouldAcceptTreatWithFiveToppings() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR"),
                new ProductDTO(4L, "Sprinkles", BigDecimal.valueOf(0.50), null, null, "TOPPING"),
                new ProductDTO(8L, "Chocolate Chips", BigDecimal.valueOf(0.50), null, null, "TOPPING"),
                new ProductDTO(9L, "Caramel", BigDecimal.valueOf(0.50), null, null, "TOPPING"),
                new ProductDTO(10L, "Nuts", BigDecimal.valueOf(0.50), null, null, "TOPPING"),
                new ProductDTO(11L, "Whipped Cream", BigDecimal.valueOf(0.50), null, null, "TOPPING")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));
        when(productRepository.findById(4L)).thenReturn(Optional.of(topping1));
        when(productRepository.findById(8L)).thenReturn(Optional.of(topping1));
        when(productRepository.findById(9L)).thenReturn(Optional.of(topping1));
        when(productRepository.findById(10L)).thenReturn(Optional.of(topping1));
        when(productRepository.findById(11L)).thenReturn(Optional.of(topping1));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDTO result = orderService.createOrder(orderDTO);
        assertNotNull(result);
    }

    @Test
    void shouldAcceptTreatWithZeroToppings() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDTO result = orderService.createOrder(orderDTO);
        assertNotNull(result);
    }

    // ============================================
    // REQ-BASKET: Basket Validation (1-10 treats) per REQ-FR-005
    // ============================================

    @Test
    void shouldAcceptOrderWithTenTreats() {
        List<TreatDTO> treats = new java.util.ArrayList<>();
        for (int i = 0; i < 10; i++) {
            treats.add(new TreatDTO(List.of(
                    new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                    new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
            )));
        }

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, treats
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDTO result = orderService.createOrder(orderDTO);
        assertNotNull(result);
    }

    @Test
    void shouldRejectEleventhTreat() {
        List<TreatDTO> treats = new java.util.ArrayList<>();
        for (int i = 0; i < 11; i++) {
            treats.add(new TreatDTO(List.of(
                    new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                    new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
            )));
        }

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, treats
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));

        InvalidBasketException exception = assertThrows(InvalidBasketException.class,
                () -> orderService.createOrder(orderDTO));
        assertEquals("Invalid basket size: 11", exception.getMessage());
    }

    @Test
    void shouldAcceptOrderWithOneTreat() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDTO result = orderService.createOrder(orderDTO);
        assertNotNull(result);
    }

    // ============================================
    // REQ-PROMO: Promotion Code Tests
    // ============================================

    @Test
    void shouldRejectLuckyForSomeWhenBelowMinimum() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(12.99), BigDecimal.valueOf(2.50), 25, null);
        assertThrows(InvalidPromotionException.class,
                () -> orderService.applyPromotion(order, "LuckyForSome"));
    }

    @Test
    void shouldApplyLuckyForSomeWhenAtMinimum() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(13.00), BigDecimal.valueOf(2.50), 25, null);
        orderService.applyPromotion(order, "LuckyForSome");
        assertEquals(0, BigDecimal.valueOf(11.31).compareTo(order.getOrderTotal()));
    }

    @Test
    void shouldRejectMegaMelt100WhenAtOrBelowMinimum() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(100.00), BigDecimal.valueOf(2.50), 30, null);
        assertThrows(InvalidPromotionException.class,
                () -> orderService.applyPromotion(order, "MegaMelt100"));
    }

    @Test
    void shouldApplyMegaMelt100WhenAboveMinimum() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(100.01), BigDecimal.valueOf(2.50), 30, null);
        orderService.applyPromotion(order, "MegaMelt100");
        assertEquals(0, BigDecimal.valueOf(80.01).compareTo(order.getOrderTotal()));
    }

    @Test
    void shouldRejectFrozen40WhenTreatsBelowMinimum() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(45.00), BigDecimal.valueOf(2.50), 30, null);
        for (int i = 0; i < 3; i++) {
            Treat treat = new Treat();
            treat.setProducts(List.of(cone, flavor1));
            order.addTreat(treat);
        }
        assertThrows(InvalidPromotionException.class,
                () -> orderService.applyPromotion(order, "Frozen40"));
    }

    @Test
    void shouldRejectFrozen40WhenTotalBelowMinimum() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(39.99), BigDecimal.valueOf(2.50), 30, null);
        for (int i = 0; i < 4; i++) {
            Treat treat = new Treat();
            treat.setProducts(List.of(cone, flavor1));
            order.addTreat(treat);
        }
        assertThrows(InvalidPromotionException.class,
                () -> orderService.applyPromotion(order, "Frozen40"));
    }

    @Test
    void shouldApplyFrozen40WhenTotalAtExactlyFortyGBP() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(40.00), BigDecimal.valueOf(2.50), 30, null);
        for (int i = 0; i < 4; i++) {
            Treat treat = new Treat();
            treat.setProducts(List.of(cone, flavor1));
            order.addTreat(treat);
        }
        orderService.applyPromotion(order, "Frozen40");
        assertEquals(0, BigDecimal.valueOf(24.00).compareTo(order.getOrderTotal()));
    }

    @Test
    void shouldApplyFrozen40WhenBothConditionsMet() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(45.00), BigDecimal.valueOf(2.50), 30, null);
        for (int i = 0; i < 4; i++) {
            Treat treat = new Treat();
            treat.setProducts(List.of(cone, flavor1));
            order.addTreat(treat);
        }
        orderService.applyPromotion(order, "Frozen40");
        assertEquals(0, BigDecimal.valueOf(27.00).compareTo(order.getOrderTotal()));
    }

    @Test
    void shouldRejectTripleTreat3WhenTreatsBelowMinimum() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(15.00), BigDecimal.valueOf(2.50), 25, null);
        for (int i = 0; i < 2; i++) {
            Treat treat = new Treat();
            treat.setProducts(List.of(cone, flavor1));
            order.addTreat(treat);
        }
        assertThrows(InvalidPromotionException.class,
                () -> orderService.applyPromotion(order, "TripleTreat3"));
    }

    @Test
    void shouldApplyTripleTreat3WhenAtMinimum() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(15.00), BigDecimal.valueOf(2.50), 25, null);
        for (int i = 0; i < 3; i++) {
            Treat treat = new Treat();
            treat.setProducts(List.of(cone, flavor1));
            order.addTreat(treat);
        }
        orderService.applyPromotion(order, "TripleTreat3");
        assertEquals(0, BigDecimal.valueOf(12.00).compareTo(order.getOrderTotal()));
    }

    @Test
    void shouldRejectInvalidPromotionCode() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(20.00), BigDecimal.valueOf(2.50), 25, null);
        assertThrows(InvalidPromotionException.class,
                () -> orderService.applyPromotion(order, "INVALID_CODE"));
    }

    @Test
    void shouldApplyScoopThereItIsOnAnyOrder() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(15.00), BigDecimal.valueOf(2.50), 25, null);
        order.addTreat(new Treat());
        orderService.applyPromotion(order, "ScoopThereItIs!");
        assertEquals(0, BigDecimal.valueOf(14.00).compareTo(order.getOrderTotal()));
    }

    // ============================================
    // REQ-DELIVERY: Delivery Fee and Time Tests
    // ============================================

    @Test
    void shouldNotApplySurchargeBeforeSummer() {
        LocalDateTime may31 = LocalDateTime.of(2024, 5, 31, 12, 0);
        BigDecimal surcharge = orderService.calcSurcharge(may31);
        assertEquals(0, BigDecimal.valueOf(0.00).compareTo(surcharge));
    }

    @Test
    void shouldApplySurchargeOnJune1() {
        LocalDateTime june1 = LocalDateTime.of(2024, 6, 1, 12, 0);
        BigDecimal surcharge = orderService.calcSurcharge(june1);
        assertEquals(0, BigDecimal.valueOf(3.00).compareTo(surcharge));
    }

    @Test
    void shouldApplySurchargeOnSeptember7() {
        LocalDateTime sept7 = LocalDateTime.of(2024, 9, 7, 12, 0);
        BigDecimal surcharge = orderService.calcSurcharge(sept7);
        assertEquals(0, BigDecimal.valueOf(3.00).compareTo(surcharge));
    }

    @Test
    void shouldNotApplySurchargeAfterSummer() {
        LocalDateTime sept8 = LocalDateTime.of(2024, 9, 8, 12, 0);
        BigDecimal surcharge = orderService.calcSurcharge(sept8);
        assertEquals(0, BigDecimal.valueOf(0.00).compareTo(surcharge));
    }

    @ParameterizedTest
    @CsvSource({
            "1, 2, 23",   // 20 + 1*2 + 2*0.4 = 22.8 → ceil → 23
            "2, 4, 26",   // 20 + 2*2 + 4*0.4 = 25.6 → ceil → 26
            "3, 6, 29",   // 20 + 3*2 + 6*0.4 = 28.4 → ceil → 29
            "5, 10, 34"   // 20 + 5*2 + 10*0.4 = 34
    })
    void shouldCalculateDeliveryMinutesPerFormula(int treatCount, int productCount, int expectedMinutes) {
        int result = orderService.calcEstDeliveryMinutes(treatCount, productCount);
        assertEquals(expectedMinutes, result);
    }

    // ============================================
    // Order Lifecycle Tests
    // ============================================

    @Test
    void shouldCreateOrderSuccessfully() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.now(), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            ReflectionTestUtils.setField(o, "id", 1L);
            return o;
        });

        OrderDTO result = orderService.createOrder(orderDTO);

        assertNotNull(result);
        assertTrue(result.orderId() > 0);
    }

    @Test
    void shouldGetOrderById() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(10.00), BigDecimal.valueOf(2.50), 25, null);
        ReflectionTestUtils.setField(order, "id", 1L);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderDTO result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.orderId());
    }

    @Test
    void shouldThrowWhenOrderNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrderById(999L));
    }

    @Test
    void shouldDeleteOrder() {
        when(orderRepository.existsById(1L)).thenReturn(true);
        doNothing().when(orderRepository).deleteById(1L);

        assertDoesNotThrow(() -> orderService.deleteOrder(1L));
        verify(orderRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeletingNonExistentOrder() {
        when(orderRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.deleteOrder(999L));
    }

    @Test
    void shouldProcessCheckoutSuccessfully() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(10.00), BigDecimal.valueOf(2.50), 25, null);
        ReflectionTestUtils.setField(order, "id", 1L);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(paymentGateway.processPayment(any(OrderDTO.class)))
                .thenReturn(new Scoops2Go.scoops2goapi.dto.PaymentDTO(true, "tx123", "Payment successful"));

        CheckoutDTO result = orderService.checkoutOrder(1L);

        assertNotNull(result);
        assertTrue(result.paid());
        assertEquals("tx123", result.transactionId());
    }

    // ============================================
    // REQ-BR-002: Basket Total Price Calculation
    // Total = Sum of products + 2.50 delivery + 3.00 seasonal surcharge (June 1 - Sept 7)
    // ============================================

    @Test
    void shouldCalculateTotalWithStandardDeliveryOutsideSummer() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.of(2024, 5, 15, 12, 0), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDTO result = orderService.createOrder(orderDTO);

        assertEquals(0, BigDecimal.valueOf(2.50).compareTo(result.deliveryCost()));
        assertEquals(0, BigDecimal.valueOf(5.50).compareTo(result.orderTotal()));
    }

    @Test
    void shouldCalculateTotalWithSeasonalSurchargeDuringSummer() {
        TreatDTO treatDTO = new TreatDTO(List.of(
                new ProductDTO(1L, "Waffle Cone", BigDecimal.valueOf(2.00), null, null, "CONE"),
                new ProductDTO(2L, "Vanilla", BigDecimal.valueOf(1.00), null, null, "FLAVOR")
        ));

        OrderDTO orderDTO = new OrderDTO(
                0, LocalDateTime.of(2024, 7, 15, 12, 0), BigDecimal.ZERO, BigDecimal.ZERO, 0, null, List.of(treatDTO)
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(cone));
        when(productRepository.findById(2L)).thenReturn(Optional.of(flavor1));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDTO result = orderService.createOrder(orderDTO);

        assertEquals(0, BigDecimal.valueOf(5.50).compareTo(result.deliveryCost()));
        assertEquals(0, BigDecimal.valueOf(8.50).compareTo(result.orderTotal()));
    }

    // ============================================
    // REQ-FR-009: Estimated Delivery Time = Order Time + Delivery Minutes
    // ============================================

    @Test
    void shouldCalculateEstimatedDeliveryTime() {
        LocalDateTime orderTime = LocalDateTime.of(2024, 6, 15, 14, 30);

        LocalDateTime result = orderService.calcEstimatedDeliveryTime(orderTime, 25);

        assertEquals(LocalDateTime.of(2024, 6, 15, 14, 55), result);
    }

    // ============================================
    // REQ-BR-007: TripleTreat3 - Exactly 3 treats required
    // ============================================

    @Test
    void shouldRejectTripleTreat3WhenMoreThanThreeTreats() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(15.00), BigDecimal.valueOf(2.50), 25, null);
        for (int i = 0; i < 4; i++) {
            Treat treat = new Treat();
            treat.setProducts(List.of(cone, flavor1));
            order.addTreat(treat);
        }
        assertThrows(InvalidPromotionException.class,
                () -> orderService.applyPromotion(order, "TripleTreat3"));
    }

    @Test
    void shouldApplyTripleTreat3WhenExactlyThreeTreats() {
        Order order = new Order(LocalDateTime.now(), BigDecimal.valueOf(15.00), BigDecimal.valueOf(2.50), 25, null);
        for (int i = 0; i < 3; i++) {
            Treat treat = new Treat();
            treat.setProducts(List.of(cone, flavor1));
            order.addTreat(treat);
        }
        orderService.applyPromotion(order, "TripleTreat3");
        assertEquals(0, BigDecimal.valueOf(12.00).compareTo(order.getOrderTotal()));
    }
}