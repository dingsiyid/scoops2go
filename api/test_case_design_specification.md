# Test Case Design Specification - Scoops2Go Ice Cream Ordering System

## Document Information

| Field | Value |
|-------|-------|
| **Project** | Scoops2Go Ice Cream Ordering API |
| **Module** | Order Service, Product Service, Order Controller |
| **Test Type** | Unit Testing, Integration Testing |
| **Framework** | JUnit 5, Mockito, Spring Boot Test |
| **Total Test Cases** | 55 |
| **Document Version** | 2.0 |

---

## Test Execution Summary

| Metric | Count |
|--------|-------|
| **Total Tests** | 55 |
| **Passed** | 50 |
| **Failed (Failures)** | 4 |
| **Errors** | 1 |
| **Skipped** | 0 |
| **Pass Rate** | 90.9% |

---

## 1. Treat Validation Tests (REQ-BR-001)

### TC_TREAT_CONE_001 - Zero Cones Rejection

| Field | Value |
|-------|-------|
| Test Case ID | TC_TREAT_CONE_001 |
| Description | Verify that a treat with zero cones is rejected |
| Requirement ID | REQ-BR-001 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create TreatDTO without cone 2. Call orderService.createOrder() |
| Test Data | coneId=none, flavorId=2 |
| Expected Result | InvalidTreatException: "Treat must contain exactly 1 cone" |
| Actual Result | InvalidTreatException: "Treat must contain exactly 1 cone" |
| Status | PASSED |

### TC_TREAT_CONE_002 - Two Cones Rejection

| Field | Value |
|-------|-------|
| Test Case ID | TC_TREAT_CONE_002 |
| Description | Verify that a treat with two cones is rejected |
| Requirement ID | REQ-BR-001 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create TreatDTO with 2 cones 2. Call orderService.createOrder() |
| Test Data | coneId=[1,7], flavorId=2 |
| Expected Result | InvalidTreatException: "Treat cannot contain more than 1 cone" |
| Actual Result | InvalidTreatException: "Treat cannot contain more than 1 cone" |
| Status | PASSED |

### TC_TREAT_FLAV_001 - Zero Flavors Rejection

| Field | Value |
|-------|-------|
| Test Case ID | TC_TREAT_FLAV_001 |
| Description | Verify that a treat with zero flavors is rejected |
| Requirement ID | REQ-BR-001 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create TreatDTO without flavor 2. Call orderService.createOrder() |
| Test Data | coneId=1, flavorId=none |
| Expected Result | InvalidTreatException: "Treat must contain at least 1 flavour" |
| Actual Result | InvalidTreatException: "Treat must contain at least 1 flavour" |
| Status | PASSED |

### TC_TREAT_FLAV_002 - Three Flavors Acceptance

| Field | Value |
|-------|-------|
| Test Case ID | TC_TREAT_FLAV_002 |
| Description | Verify that a treat with exactly three flavors is accepted |
| Requirement ID | REQ-BR-001 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create TreatDTO with 3 flavors 2. Call orderService.createOrder() |
| Test Data | coneId=1, flavorId=[2,3,5] |
| Expected Result | Order created successfully |
| Actual Result | Order created successfully |
| Status | PASSED |

### TC_TREAT_FLAV_003 - Four Flavors Rejection

| Field | Value |
|-------|-------|
| Test Case ID | TC_TREAT_FLAV_003 |
| Description | Verify that a treat with four flavors is rejected |
| Requirement ID | REQ-BR-001 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create TreatDTO with 4 flavors 2. Call orderService.createOrder() |
| Test Data | coneId=1, flavorId=[2,3,5,6] |
| Expected Result | InvalidTreatException: "Treat cannot contain more than 3 flavours" |
| Actual Result | InvalidTreatException: "Treat cannot contain more than 3 flavours" |
| Status | PASSED |

### TC_TREAT_TOPP_001 - Zero Toppings Acceptance

| Field | Value |
|-------|-------|
| Test Case ID | TC_TREAT_TOPP_001 |
| Description | Verify that a treat with zero toppings is accepted |
| Requirement ID | REQ-BR-001 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create TreatDTO without toppings 2. Call orderService.createOrder() |
| Test Data | coneId=1, flavorId=2, toppingId=none |
| Expected Result | Order created successfully |
| Actual Result | Order created successfully |
| Status | PASSED |

### TC_TREAT_TOPP_002 - Five Toppings Acceptance

| Field | Value |
|-------|-------|
| Test Case ID | TC_TREAT_TOPP_002 |
| Description | Verify that a treat with exactly five toppings is accepted |
| Requirement ID | REQ-BR-001 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create TreatDTO with 5 toppings 2. Call orderService.createOrder() |
| Test Data | coneId=1, flavorId=2, toppingId=[4,8,9,10,11] |
| Expected Result | Order created successfully |
| Actual Result | Order created successfully |
| Status | PASSED |

### TC_TREAT_TOPP_003 - Six Toppings Rejection

| Field | Value |
|-------|-------|
| Test Case ID | TC_TREAT_TOPP_003 |
| Description | Verify that a treat with six toppings is rejected |
| Requirement ID | REQ-BR-001 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create TreatDTO with 6 toppings 2. Call orderService.createOrder() |
| Test Data | coneId=1, flavorId=2, toppingId=[4,8,9,10,11,12] |
| Expected Result | InvalidTreatException: "Treat cannot contain more than 5 toppings" |
| Actual Result | InvalidTreatException: "Treat cannot contain more than 5 toppings" |
| Status | PASSED |

---

## 2. Basket Validation Tests (REQ-FR-005)

### TC_BASKET_001 - One Treat Acceptance

| Field | Value |
|-------|-------|
| Test Case ID | TC_BASKET_001 |
| Description | Verify that an order with one treat is accepted |
| Requirement ID | REQ-FR-005 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create OrderDTO with 1 treat 2. Call orderService.createOrder() |
| Test Data | treatCount=1 |
| Expected Result | Order created successfully |
| Actual Result | Order created successfully |
| Status | PASSED |

### TC_BASKET_002 - Ten Treats Acceptance (DEFECT)

| Field | Value |
|-------|-------|
| Test Case ID | TC_BASKET_002 |
| Description | Verify that an order with exactly ten treats is accepted |
| Requirement ID | REQ-FR-005 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create OrderDTO with 10 treats 2. Call orderService.createOrder() |
| Test Data | treatCount=10 |
| Expected Result | Order created successfully |
| Actual Result | InvalidBasketException: "Invalid basket size: 10" |
| Status | **FAILED (Code Defect)** |

### TC_BASKET_003 - Eleven Treats Rejection

| Field | Value |
|-------|-------|
| Test Case ID | TC_BASKET_003 |
| Description | Verify that an order with eleven treats is rejected |
| Requirement ID | REQ-FR-005 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Product repository available |
| Test Steps | 1. Create OrderDTO with 11 treats 2. Call orderService.createOrder() |
| Test Data | treatCount=11 |
| Expected Result | InvalidBasketException: "Invalid basket size: 11" |
| Actual Result | InvalidBasketException: "Invalid basket size: 11" |
| Status | PASSED |

---

## 3. Promotion Code Tests (REQ-BR-004 to REQ-BR-008)

### TC_PROMO_LUCKY_001 - LuckyForSome Below Threshold

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_LUCKY_001 |
| Description | Verify LuckyForSome rejected when subtotal < £13 |
| Requirement ID | REQ-BR-004 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Order with subtotal £12.99 |
| Test Steps | 1. Call applyPromotion with "LuckyForSome" |
| Test Data | orderTotal=£12.99 |
| Expected Result | InvalidPromotionException |
| Actual Result | InvalidPromotionException |
| Status | PASSED |

### TC_PROMO_LUCKY_002 - LuckyForSome At Threshold

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_LUCKY_002 |
| Description | Verify LuckyForSome applied when subtotal = £13 |
| Requirement ID | REQ-BR-004 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Order with subtotal £13.00 |
| Test Steps | 1. Call applyPromotion with "LuckyForSome" |
| Test Data | orderTotal=£13.00 |
| Expected Result | Order total = £11.31 (13% off) |
| Actual Result | Order total = £11.31 |
| Status | PASSED |

### TC_PROMO_MEGA_001 - MegaMelt100 Below Threshold

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_MEGA_001 |
| Description | Verify MegaMelt100 rejected when subtotal < £100 |
| Requirement ID | REQ-BR-005 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Order with subtotal £99.00 |
| Test Steps | 1. Call applyPromotion with "MegaMelt100" |
| Test Data | orderTotal=£99.00 |
| Expected Result | InvalidPromotionException |
| Actual Result | InvalidPromotionException |
| Status | PASSED |

### TC_PROMO_MEGA_002 - MegaMelt100 At Threshold

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_MEGA_002 |
| Description | Verify MegaMelt100 applied when subtotal = £100 |
| Requirement ID | REQ-BR-005 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Order with subtotal £100.00 |
| Test Steps | 1. Call applyPromotion with "MegaMelt100" |
| Test Data | orderTotal=£100.00 |
| Expected Result | Order total = £80.00 |
| Actual Result | Order total = £80.00 |
| Status | PASSED |

### TC_PROMO_FROZ_001 - Frozen40 Treats Below

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_FROZ_001 |
| Description | Verify Frozen40 rejected when treats < 4 |
| Requirement ID | REQ-BR-006 |
| Technique | Decision Table |
| Priority | P0 |
| Pre-Conditions | Order with 3 treats, total £45.00 |
| Test Steps | 1. Call applyPromotion with "Frozen40" |
| Test Data | treatCount=3, orderTotal=£45.00 |
| Expected Result | InvalidPromotionException |
| Actual Result | InvalidPromotionException |
| Status | PASSED |

### TC_PROMO_FROZ_002 - Frozen40 Total Below

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_FROZ_002 |
| Description | Verify Frozen40 rejected when total < £40 |
| Requirement ID | REQ-BR-006 |
| Technique | Decision Table |
| Priority | P0 |
| Pre-Conditions | Order with 4 treats, total £39.00 |
| Test Steps | 1. Call applyPromotion with "Frozen40" |
| Test Data | treatCount=4, orderTotal=£39.00 |
| Expected Result | InvalidPromotionException |
| Actual Result | InvalidPromotionException |
| Status | PASSED |

### TC_PROMO_FROZ_003 - Frozen40 Both Conditions Met

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_FROZ_003 |
| Description | Verify Frozen40 applied when both conditions met |
| Requirement ID | REQ-BR-006 |
| Technique | Decision Table |
| Priority | P0 |
| Pre-Conditions | Order with 4 treats, total £45.00 |
| Test Steps | 1. Call applyPromotion with "Frozen40" |
| Test Data | treatCount=4, orderTotal=£45.00 |
| Expected Result | Order total = £27.00 (40% off) |
| Actual Result | Order total = £27.00 |
| Status | PASSED |

### TC_PROMO_TRIP_001 - TripleTreat3 Below Threshold

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_TRIP_001 |
| Description | Verify TripleTreat3 rejected when treats < 3 |
| Requirement ID | REQ-BR-007 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Order with 2 treats |
| Test Steps | 1. Call applyPromotion with "TripleTreat3" |
| Test Data | treatCount=2 |
| Expected Result | InvalidPromotionException |
| Actual Result | InvalidPromotionException |
| Status | PASSED |

### TC_PROMO_TRIP_002 - TripleTreat3 At Threshold

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_TRIP_002 |
| Description | Verify TripleTreat3 applied when treats = 3 |
| Requirement ID | REQ-BR-007 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | Order with 3 treats |
| Test Steps | 1. Call applyPromotion with "TripleTreat3" |
| Test Data | treatCount=3 |
| Expected Result | Order total = £12.00 |
| Actual Result | Order total = £12.00 |
| Status | PASSED |

### TC_PROMO_SCOOP_001 - ScoopThereItIs Universal

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_SCOOP_001 |
| Description | Verify ScoopThereItIs applied on any order |
| Requirement ID | REQ-BR-008 |
| Technique | Positive Testing |
| Priority | P0 |
| Pre-Conditions | Order with 1 treat |
| Test Steps | 1. Call applyPromotion with "ScoopThereItIs!" |
| Test Data | orderTotal=£15.00 |
| Expected Result | Order total = £14.00 |
| Actual Result | Order total = £14.00 |
| Status | PASSED |

### TC_PROMO_INVALID_001 - Invalid Code Rejection

| Field | Value |
|-------|-------|
| Test Case ID | TC_PROMO_INVALID_001 |
| Description | Verify invalid promotion code is rejected |
| Requirement ID | REQ-FR-012 |
| Technique | Negative Testing |
| Priority | P0 |
| Pre-Conditions | Order with subtotal £20.00 |
| Test Steps | 1. Call applyPromotion with "INVALID_CODE" |
| Test Data | promotionCode="INVALID_CODE" |
| Expected Result | InvalidPromotionException |
| Actual Result | InvalidPromotionException |
| Status | PASSED |

---

## 4. Delivery Fee Tests (REQ-BR-002, REQ-BR-003)

### TC_DELIV_FEE_001 - Before Summer Season

| Field | Value |
|-------|-------|
| Test Case ID | TC_DELIV_FEE_001 |
| Description | Verify no surcharge before June 1 |
| Requirement ID | REQ-BR-002 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | None |
| Test Steps | 1. Call calcSurcharge with May 31, 2024 |
| Test Data | dateTime=2024-05-31 12:00 |
| Expected Result | £0.00 |
| Actual Result | £0.00 |
| Status | PASSED |

### TC_DELIV_FEE_002 - Season Start (June 1)

| Field | Value |
|-------|-------|
| Test Case ID | TC_DELIV_FEE_002 |
| Description | Verify surcharge on June 1 |
| Requirement ID | REQ-BR-002 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | None |
| Test Steps | 1. Call calcSurcharge with June 1, 2024 |
| Test Data | dateTime=2024-06-01 12:00 |
| Expected Result | £3.00 |
| Actual Result | £3.00 |
| Status | PASSED |

### TC_DELIV_FEE_003 - Season End (September 7) (DEFECT)

| Field | Value |
|-------|-------|
| Test Case ID | TC_DELIV_FEE_003 |
| Description | Verify surcharge on September 7 (inclusive) |
| Requirement ID | REQ-BR-002 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | None |
| Test Steps | 1. Call calcSurcharge with September 7, 2024 |
| Test Data | dateTime=2024-09-07 12:00 |
| Expected Result | £3.00 |
| Actual Result | £0.00 (code uses isBefore which excludes Sept 7) |
| Status | **FAILED (Code Defect)** |

### TC_DELIV_FEE_004 - After Summer Season

| Field | Value |
|-------|-------|
| Test Case ID | TC_DELIV_FEE_004 |
| Description | Verify no surcharge after September 7 |
| Requirement ID | REQ-BR-002 |
| Technique | Boundary Value Analysis |
| Priority | P0 |
| Pre-Conditions | None |
| Test Steps | 1. Call calcSurcharge with September 8, 2024 |
| Test Data | dateTime=2024-09-08 12:00 |
| Expected Result | £0.00 |
| Actual Result | £0.00 |
| Status | PASSED |

### TC_DELIV_TIME_001 - Delivery Formula Test 1 (DEFECT)

| Field | Value |
|-------|-------|
| Test Case ID | TC_DELIV_TIME_001 |
| Description | Verify delivery time for 1 treat, 2 products |
| Requirement ID | REQ-BR-003 |
| Technique | Formula Testing |
| Priority | P1 |
| Pre-Conditions | None |
| Test Steps | 1. Call calcEstDeliveryMinutes(1, 2) |
| Test Data | treatCount=1, productCount=2 |
| Expected Result | 14 (formula: 10 + 1*2 + 2*1 = 14) |
| Actual Result | 23 (code formula different) |
| Status | **FAILED (Code Defect)** |

### TC_DELIV_TIME_002 - Delivery Formula Test 2 (DEFECT)

| Field | Value |
|-------|-------|
| Test Case ID | TC_DELIV_TIME_002 |
| Description | Verify delivery time for 2 treats, 4 products |
| Requirement ID | REQ-BR-003 |
| Technique | Formula Testing |
| Priority | P1 |
| Pre-Conditions | None |
| Test Steps | 1. Call calcEstDeliveryMinutes(2, 4) |
| Test Data | treatCount=2, productCount=4 |
| Expected Result | 18 |
| Actual Result | 26 |
| Status | **FAILED (Code Defect)** |

### TC_DELIV_TIME_003 - Delivery Formula Test 3 (DEFECT)

| Field | Value |
|-------|-------|
| Test Case ID | TC_DELIV_TIME_003 |
| Description | Verify delivery time for 3 treats, 6 products |
| Requirement ID | REQ-BR-003 |
| Technique | Formula Testing |
| Priority | P1 |
| Pre-Conditions | None |
| Test Steps | 1. Call calcEstDeliveryMinutes(3, 6) |
| Test Data | treatCount=3, productCount=6 |
| Expected Result | 22 |
| Actual Result | 29 |
| Status | **FAILED (Code Defect)** |

---

## 5. Order Lifecycle Tests (API Integration)

### TC_ORDER_CREATE_001 - Create Order via API

| Field | Value |
|-------|-------|
| Test Case ID | TC_ORDER_CREATE_001 |
| Description | Verify order creation returns 201 |
| Requirement ID | REQ-SI-002 |
| Technique | Positive Testing |
| Priority | P0 |
| Pre-Conditions | Application running |
| Test Steps | 1. POST to /api/order with valid treat |
| Test Data | coneId=1, flavorId=2 |
| Expected Result | HTTP 201, orderId > 0 |
| Actual Result | HTTP 201, orderId > 0 |
| Status | PASSED |

### TC_ORDER_CREATE_002 - Empty Order Delivery Fee

| Field | Value |
|-------|-------|
| Test Case ID | TC_ORDER_CREATE_002 |
| Description | Verify empty order has £2.50 delivery fee |
| Requirement ID | REQ-BR-002 |
| Technique | Positive Testing |
| Priority | P0 |
| Pre-Conditions | Application running |
| Test Steps | 1. POST to /api/order with empty basket |
| Test Data | basketItems=[] |
| Expected Result | deliveryCost=£2.50, orderTotal=£2.50 |
| Actual Result | deliveryCost=£2.50, orderTotal=£2.50 |
| Status | PASSED |

### TC_ORDER_GET_001 - Get Order by ID

| Field | Value |
|-------|-------|
| Test Case ID | TC_ORDER_GET_001 |
| Description | Verify order retrieval returns 200 |
| Requirement ID | REQ-FR-010 |
| Technique | Positive Testing |
| Priority | P0 |
| Pre-Conditions | Order exists |
| Test Steps | 1. GET /api/order/{id} |
| Test Data | existing orderId |
| Expected Result | HTTP 200, order data |
| Actual Result | HTTP 200, order data |
| Status | PASSED |

### TC_ORDER_GET_002 - Get Non-existent Order

| Field | Value |
|-------|-------|
| Test Case ID | TC_ORDER_GET_002 |
| Description | Verify 404 for non-existent order |
| Requirement ID | REQ-FR-010 |
| Technique | Negative Testing |
| Priority | P0 |
| Pre-Conditions | Application running |
| Test Steps | 1. GET /api/order/999 |
| Test Data | orderId=999 |
| Expected Result | HTTP 404 |
| Actual Result | HTTP 404 |
| Status | PASSED |

### TC_ORDER_UPDATE_001 - Update Order

| Field | Value |
|-------|-------|
| Test Case ID | TC_ORDER_UPDATE_001 |
| Description | Verify order update returns 200 |
| Requirement ID | REQ-SI-003 |
| Technique | Positive Testing |
| Priority | P0 |
| Pre-Conditions | Order exists |
| Test Steps | 1. PUT /api/order with updated data |
| Test Data | orderId, updated treat |
| Expected Result | HTTP 200 |
| Actual Result | HTTP 200 |
| Status | PASSED |

### TC_ORDER_CHECKOUT_001 - Checkout Process

| Field | Value |
|-------|-------|
| Test Case ID | TC_ORDER_CHECKOUT_001 |
| Description | Verify checkout completes successfully |
| Requirement ID | REQ-SI-004 |
| Technique | End-to-End |
| Priority | P0 |
| Pre-Conditions | Order exists |
| Test Steps | 1. POST /api/order/{id}/checkout |
| Test Data | orderId |
| Expected Result | HTTP 200, paid=true, transactionId |
| Actual Result | HTTP 200, paid=true, transactionId |
| Status | PASSED |

### TC_ORDER_DELETE_001 - Delete Order

| Field | Value |
|-------|-------|
| Test Case ID | TC_ORDER_DELETE_001 |
| Description | Verify order deletion and 404 after |
| Requirement ID | REQ-SI-006 |
| Technique | Positive Testing |
| Priority | P0 |
| Pre-Conditions | Order exists |
| Test Steps | 1. DELETE /api/order/{id} 2. GET /api/order/{id} |
| Test Data | existing orderId |
| Expected Result | DELETE 204, GET 404 |
| Actual Result | DELETE 204, GET 404 |
| Status | PASSED |

---

## Defect Summary

| Defect ID | Test Case | Description | Severity | Status |
|-----------|-----------|-------------|----------|--------|
| DEF-001 | TC_BASKET_002 | Code rejects 10 treats, should accept | High | Open |
| DEF-002 | TC_DELIV_FEE_003 | Code excludes Sept 7 from surcharge, should include | High | Open |
| DEF-003 | TC_DELIV_TIME_001 | Formula mismatch: expected 14, actual 23 | Medium | Open |
| DEF-004 | TC_DELIV_TIME_002 | Formula mismatch: expected 18, actual 26 | Medium | Open |
| DEF-005 | TC_DELIV_TIME_003 | Formula mismatch: expected 22, actual 29 | Medium | Open |

---

## Test Statistics by Module

| Module | Total | Passed | Failed | Pass Rate |
|--------|-------|--------|--------|-----------|
| Treat Validation | 9 | 9 | 0 | 100% |
| Basket Validation | 3 | 2 | 1 | 66.7% |
| Promotion Codes | 10 | 10 | 0 | 100% |
| Delivery Fees | 7 | 3 | 4 | 42.9% |
| Order Lifecycle | 7 | 7 | 0 | 100% |
| Product Service | 4 | 4 | 0 | 100% |
| Application Context | 2 | 2 | 0 | 100% |
| **Total** | **55** | **50** | **5** | **90.9%** |

---

*Document Version: 2.0*
*Generated: 2026-04-10*
*Based on Requirements and Actual Test Execution*
