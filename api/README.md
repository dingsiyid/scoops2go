# Scoops2Go API Testing Documentation

[![CI Pipeline](https://github.com/dingsiyid/scoops2go/actions/workflows/ci.yml/badge.svg)](https://github.com/dingsiyid/scoops2go/actions/workflows/ci.yml)

## Overview

This document describes the testing implementation for the Scoops2Go REST API backend built with Spring Boot. The system is an ice cream ordering platform where customers can create custom treats, manage orders, and apply promotional discounts.

## Tech Stack

| Component | Technology | Version |
|-----------|------------|---------|
| Framework | Spring Boot | 3.5.5 |
| Language | Java | 21 |
| Testing | JUnit 5 | - |
| Mocking | Mockito | - |
| API Testing | Spring Boot Test + TestRestTemplate | - |
| Database | H2 In-Memory | - |
| Build Tool | Maven | - |

## Test Structure

```
src/test/java/
└── Scoops2Go/scoops2goapi/
    ├── Scoops2GoApiApplicationTests.java    # Application context tests
    ├── controller/
    │   ├── OrderControllerTest.java         # Order API integration tests
    │   └── ProductControllerTest.java       # Product API integration tests
    ├── service/
    │   ├── OrderServiceTest.java            # Order business logic unit tests
    │   └── ProductServiceTest.java          # Product business logic unit tests
    └── infrastructure/
        └── StubPaymentGatewayTest.java       # Payment gateway tests
```

---

## Test Coverage Summary

| Metric | Count |
|--------|-------|
| **Total Test Cases** | 72 |
| **Service Layer Tests** | 56 (OrderServiceTest: 42, ProductServiceTest: 4, PromotionDataDrivenTest: 10) |
| **Controller Integration Tests** | 11 |
| **Infrastructure Tests** | 3 |
| **Application Context Tests** | 2 |

---

## 1. Treat Validation Tests (REQ-BR-001)

Tests for validating custom ice cream treat composition rules.

### Business Rules Tested

| Rule | Valid Range | Test Cases |
|------|-------------|------------|
| Cone | Exactly 1 | TC_TREAT_CONE_001, TC_TREAT_CONE_002 |
| Flavors | 1 to 3 | TC_TREAT_FLAV_001, TC_TREAT_FLAV_002, TC_TREAT_FLAV_003 |
| Toppings | 0 to 5 | TC_TREAT_TOPP_001, TC_TREAT_TOPP_002, TC_TREAT_TOPP_003 |

### Test Cases

| Test ID | Description | Technique | Status |
|---------|-------------|-----------|--------|
| TC_TREAT_CONE_001 | Zero cones rejection | BVA Lower | PASSED |
| TC_TREAT_CONE_002 | Two cones rejection | BVA Upper | PASSED |
| TC_TREAT_FLAV_001 | Zero flavors rejection | BVA Lower | PASSED |
| TC_TREAT_FLAV_002 | Three flavors acceptance | BVA Upper | PASSED |
| TC_TREAT_FLAV_003 | Four flavors rejection | BVA Upper+1 | PASSED |
| TC_TREAT_TOPP_001 | Zero toppings acceptance | BVA Lower | PASSED |
| TC_TREAT_TOPP_002 | Five toppings acceptance | BVA Upper | PASSED |
| TC_TREAT_TOPP_003 | Six toppings rejection | BVA Upper+1 | PASSED |

### Example Test

```java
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
```

---

## 2. Basket Validation Tests (REQ-FR-005)

Tests for shopping cart capacity limits.

### Business Rule

- **Maximum treats per order**: 10

### Test Cases

| Test ID | Treat Count | Expected | Technique | Status |
|---------|-------------|----------|-----------|--------|
| TC_BASKET_001 | 1 | Accept | BVA Lower | PASSED |
| TC_BASKET_002 | 10 | Accept | BVA Upper | **FAILED** |
| TC_BASKET_003 | 11 | Reject | BVA Upper+1 | PASSED |

**Note**: TC_BASKET_002 fails because code uses `< 10` instead of `<= 10`

---

## 3. Promotion Code Tests (REQ-BR-004 to REQ-BR-008)

Tests for all promotional discount rules.

### Promotion Codes

| Code | Condition | Discount | Test Cases |
|------|-----------|----------|------------|
| LuckyForSome | Subtotal >= £13.00 | 13% off | TC_PROMO_LUCKY_001, TC_PROMO_LUCKY_002 |
| MegaMelt100 | Subtotal > £100.00 (strictly greater) | £20 off | TC_PROMO_MEGA_001, TC_PROMO_MEGA_002 |
| Frozen40 | Treats >= 4 AND Subtotal >= £40.00 | 40% off | TC_PROMO_FROZ_001, TC_PROMO_FROZ_002, TC_PROMO_FROZ_003 |
| TripleTreat3 | Treats == 3 (exactly 3) | £3 off | TC_PROMO_TRIP_001, TC_PROMO_TRIP_002 |
| ScoopThereItIs! | Any order | £1 off | TC_PROMO_SCOOP_001 |
| INVALID_CODE | Invalid code | Reject | TC_PROMO_INVALID_001 |

### Test Matrix (Frozen40 Decision Table)

| Treats | Total | Expected Result | Status |
|--------|-------|-----------------|--------|
| < 4 | Any | Reject | PASSED |
| >= 4 | < £40 | Reject | PASSED |
| >= 4 | >= £40 | Accept (40% off) | PASSED |

---

## 4. Delivery Fee Tests (REQ-BR-002, REQ-BR-003)

Tests for delivery pricing and time calculation.

### Delivery Fee Structure

| Component | Amount | Rule |
|-----------|--------|------|
| Base Delivery | £2.50 | Always charged |
| Summer Surcharge | £3.00 | June 1 - September 7 (inclusive) |

### Summer Surcharge Tests

| Test ID | Date | Expected Surcharge | Actual | Status |
|---------|------|-------------------|--------|--------|
| TC_DELIV_FEE_001 | May 31, 2024 | £0.00 | £0.00 | PASSED |
| TC_DELIV_FEE_002 | June 1, 2024 | £3.00 | £3.00 | PASSED |
| TC_DELIV_FEE_003 | Sept 7, 2024 | £3.00 | £0.00 | **FAILED** |
| TC_DELIV_FEE_004 | Sept 8, 2024 | £0.00 | £0.00 | PASSED |

**Note**: TC_DELIV_FEE_003 fails because code uses `isBefore(end)` which excludes September 7

### Delivery Time Formula

**Requirement Formula**: `t = 900 + 2100 × ( p/(2×p_Max) + d/(2×d_Max) )` where p_Max=10, d_Max=30km

**Note**: The current code implementation uses `20 + (treatCount * 2) + (productCount * 0.4)` without the distance parameter. This is a code implementation defect - the test data reflects the requirement formula.

| Test ID | Treats | Products | Expected (Requirement) | Actual (Code) | Status |
|---------|--------|----------|------------------------|--------------|--------|
| TC_DELIV_TIME_001 | 1 | 2 | 17.33 → 18 (with d=0) | 23 | CODE DEFECT |
| TC_DELIV_TIME_002 | 2 | 4 | 19.67 → 21 (with d=0) | 26 | CODE DEFECT |
| TC_DELIV_TIME_003 | 3 | 6 | 22.00 → 22 (with d=0) | 29 | CODE DEFECT |

---

## 5. Order Lifecycle Tests

### API Endpoints Tested

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| POST | /api/order | Create order | PASSED |
| GET | /api/order/{id} | Get order by ID | PASSED |
| PUT | /api/order | Update order | PASSED |
| POST | /api/order/{id}/checkout | Checkout | PASSED |
| DELETE | /api/order/{id} | Delete order | PASSED |

### Test Scenarios

| Test ID | Scenario | Expected | Status |
|---------|----------|----------|--------|
| shouldCreateOrderAndReturn201 | Create with valid treat | 201, orderId > 0 | PASSED |
| shouldReturnEmptyOrderWithDeliveryFee | Empty basket | deliveryCost=£2.50 | PASSED |
| shouldGetOrderById | Get existing order | 200, matching ID | PASSED |
| shouldReturn404ForNonExistentOrder | Get non-existent | 404 | PASSED |
| shouldUpdateOrder | Update existing | 200 | PASSED |
| shouldCheckoutOrderSuccessfully | Full checkout | 200, paid=true | PASSED |
| shouldDeleteOrderAndReturn204 | Delete and verify | 204, then 404 | PASSED |

---

## Test Techniques Applied

| Technique | Description | Usage |
|-----------|-------------|-------|
| **Boundary Value Analysis (BVA)** | Test values at edges of valid ranges | Treat composition, basket size, promo thresholds |
| **Equivalence Partitioning** | Group inputs into valid/invalid classes | Flavor count (0, 1-3, 4+), topping count (0, 1-5, 6+) |
| **Decision Table** | Test multiple condition combinations | Frozen40 promo (treats + total) |
| **Positive Testing** | Valid inputs should succeed | Order creation, checkout |
| **Negative Testing** | Invalid inputs should fail | Invalid promos, non-existent orders |

---

## Test Execution

### Run All Tests

```bash
cd api
.\mvnw.cmd test
```

### Run Specific Test Class

```bash
.\mvnw.cmd test -Dtest=OrderServiceTest
```

### Run Specific Test Method

```bash
.\mvnw.cmd test -Dtest=OrderServiceTest#shouldCreateOrderSuccessfully
```

### Run with Clean Build

```bash
.\mvnw.cmd clean test
```

---

## CI/CD Pipeline

This project uses GitHub Actions for continuous integration:

- **Workflow**: `.github/workflows/ci.yml`
- **Trigger**: Push and pull requests to main/master/develop branches
- **Jobs**: backend-test, frontend-test, e2e-test, build-check

### CI Status

[![CI Pipeline](https://github.com/dingsiyid/scoops2go/actions/workflows/ci.yml/badge.svg)](https://github.com/dingsiyid/scoops2go/actions/workflows/ci.yml)

---

## Test Results Summary

| Module | Total | Passed | Failed | Pass Rate |
|--------|-------|--------|--------|-----------|
| Order Service (Treat, Basket, Promo, Delivery) | 42 | 37 | 5 | 88.1% |
| Order Controller (API Integration) | 7 | 7 | 0 | 100% |
| Product Service | 4 | 4 | 0 | 100% |
| Product Controller | 4 | 4 | 0 | 100% |
| Payment Gateway | 3 | 3 | 0 | 100% |
| Application Context | 2 | 2 | 0 | 100% |
| Promotion Data-Driven (CSV) | 10 | 10 | 0 | 100% |
| **Total** | **72** | **67** | **5** | **93.1%** |

---

## Defects Identified

Based on requirements-based testing (tests designed from requirements, not code):

| Defect ID | Location | Issue | Status |
|-----------|----------|-------|--------|
| DEF-001 | OrderService.validateBasketSize() | Uses `< 10` instead of `<= 10` (10 treats rejected) | ⚠️ CODE DEFECT |
| DEF-002 | OrderService.calcSurcharge() | Uses `isBefore(end)` which excludes Sept 7 | ⚠️ CODE DEFECT |
| DEF-003 | OrderService.megaMelt100() | Uses `>= 100` instead of `> 100` (should be strictly greater) | ⚠️ CODE DEFECT |
| DEF-004 | OrderService.frozen40() | Uses threshold 39.99 instead of 40.00 | ⚠️ CODE DEFECT |
| DEF-005 | OrderService.tripleTreat3() | Uses `>= 3` instead of `== 3` (should be exactly 3 treats) | ⚠️ CODE DEFECT |
| DEF-006 | OrderService.calcEstDeliveryMinutes() | Missing distance parameter in formula | ⚠️ CODE DEFECT |

**Note**: Tests are designed based on requirements. Code defects will cause test failures, correctly exposing the mismatch between implementation and requirements.

---

## Configuration

| Property | Value |
|----------|-------|
| Java Version | 21 |
| Spring Boot Version | 3.5.5 |
| Database | H2 in-memory |
| Testing Framework | JUnit 5 |
| Mocking Framework | Mockito |

---

## Test Reports

- **Location**: `target/surefire-reports/`
- **Format**: XML and text files
- **Coverage**: Detailed test results per class

---

## Key Testing Principles

1. **AAA Pattern**: Arrange-Act-Assert structure in every test
2. **Test Independence**: Each test cleans up after itself
3. **Comprehensive Coverage**: All business rules and endpoints tested
4. **Boundary Testing**: Edge cases for all validation rules
5. **Exception Handling**: Proper error handling for invalid inputs

---

## Product Reference Data

| ID | Name | Type | Price |
|----|------|------|-------|
| 1 | Waffle Cone | CONE | £2.00 |
| 2 | Vanilla | FLAVOR | £1.00 |
| 3 | Chocolate | FLAVOR | £1.00 |
| 5 | Strawberry | FLAVOR | £1.00 |
| 6 | Mint | FLAVOR | £1.00 |
| 7 | Sugar Cone | CONE | £2.00 |
| 4 | Sprinkles | TOPPING | £0.50 |
| 8 | Chocolate Chips | TOPPING | £0.50 |
| 9 | Caramel | TOPPING | £0.50 |
| 10 | Nuts | TOPPING | £0.50 |
| 11 | Whipped Cream | TOPPING | £0.50 |
| 12 | Cherry | TOPPING | £0.50 |

---
