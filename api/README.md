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
    ├── SecurityTest.java                    # Security tests (SQL injection, XSS, access control)
    ├── PerformanceTest.java                 # Performance tests (response time, concurrency)
    ├── RestApiEndpointTest.java             # REST API endpoint tests
    ├── DataValidationTest.java              # Data field validation tests
    ├── SnykScanTest.java                  # Snyk vulnerability scan tests
    ├── controller/
    │   ├── OrderControllerTest.java        # Order API integration tests
    │   └── ProductControllerTest.java       # Product API integration tests
    ├── service/
    │   ├── OrderServiceTest.java           # Order business logic unit tests
    │   ├── ProductServiceTest.java         # Product business logic unit tests
    │   └── PromotionDataDrivenTest.java   # Promotion code data-driven tests
    └── infrastructure/
        └── StubPaymentGatewayTest.java      # Payment gateway tests
```

---

## Test Coverage Summary

| Metric | Count |
|--------|-------|
| **Total Test Cases** | 100 |
| **Service Layer Tests** | 56 (OrderServiceTest: 42, ProductServiceTest: 4, PromotionDataDrivenTest: 10) |
| **Controller Integration Tests** | 13 (OrderControllerTest: 9, ProductControllerTest: 4) |
| **REST API Endpoint Tests** | 8 (REQ-SI-001 to REQ-SI-005 endpoint validation) |
| **Security Tests** | 6 (SQL injection, XSS, access control) |
| **Performance Tests** | 9 (Response time, concurrency, availability) |
| **Data Validation Tests** | 4 (ProductName, ProductDesc, ProductType, OrderTime) |
| **Infrastructure Tests** | 3 (Payment gateway) |
| **Application Context Tests** | 2 |
| **Snyk Scan Tests** | 3 (Vulnerability scanning, requires SNYK_TOKEN) |

---

## 1. Treat Validation Tests (REQ-BR-001)

Tests for validating custom ice cream treat composition rules.

### Business Rules Tested

| Rule | Valid Range | Test Cases |
|------|-------------|------------|
| Cone | Exactly 1 | TC_TREAT_CONE_001, TC_TREAT_CONE_002 |
| Flavors | 1 to 3 | TC_TREAT_FLAV_001, TC_TREAT_FLAV_002, TC_TREAT_FLAV_003 |
| Toppings | 0 to 5 | TC_TREAT_TOPP_001, TC_TREAT_TOPP_002, TC_TREAT_TOPP_003 |

---

## 2. Basket Validation Tests (REQ-FR-005)

Tests for shopping cart capacity limits.

### Business Rule

- **Maximum treats per order**: 10

---

## 3. Promotion Code Tests (REQ-BR-004 to REQ-BR-008)

Tests for all promotional discount rules.

| Code | Condition | Discount |
|------|-----------|----------|
| LuckyForSome | Subtotal >= £13.00 | 13% off |
| MegaMelt100 | Subtotal > £100.00 (strictly greater) | £20 off |
| Frozen40 | Treats >= 4 AND Subtotal >= £40.00 | 40% off |
| TripleTreat3 | Treats == 3 (exactly 3) | £3 off |
| ScoopThereItIs! | Any order | £1 off |

---

## 4. Delivery Fee Tests (REQ-BR-002, REQ-BR-003)

Tests for delivery pricing and time calculation.

### Delivery Fee Structure

| Component | Amount | Rule |
|-----------|--------|------|
| Base Delivery | £2.50 | Always charged |
| Summer Surcharge | £3.00 | June 1 - September 7 (inclusive) |

### Delivery Time Formula

**Requirement Formula**: `t = 900 + 2100 × ( p/(2×p_Max) + d/(2×d_Max) )` where p_Max=10, d_Max=30km

---

## 5. Security Tests (REQ-SEC-002, REQ-SEC-003)

| Test | Requirement | Status |
|------|------------|--------|
| shouldRejectAccessToOtherUsersOrder | REQ-SEC-002: Prevent unauthorized access | ✅ |
| shouldAllowAccessToOwnOrder | REQ-SEC-002: Allow authorized access | ✅ |
| shouldPreventSQLInjectionInOrderId | REQ-SEC-003: SQL injection prevention | ⚠️ FAIL (code defect) |
| shouldPreventSQLInjectionInPromoCode | REQ-SEC-003: SQL injection prevention | ✅ |
| shouldSanitizeInputInOrderCreation | REQ-SEC-003: XSS prevention | ✅ |
| shouldNotLogRawCardData | REQ-SEC-003: PCI-DSS compliance | ✅ |

---

## 6. Performance Tests (REQ-PER-002, REQ-PER-003)

| Test | Requirement | Status |
|------|------------|--------|
| shouldRespondWithin500ms | REQ-PER-002: GET response ≤500ms | ✅ |
| shouldCalculateDeliveryWithin1Second | REQ-PER-003: Calculation ≤1s | ✅ |
| Concurrency tests | Multiple simultaneous requests | ✅ |
| Availability test | Service availability check | ✅ |

---

## 7. Data Validation Tests (Data Dictionary)

| Field | Constraint | Test |
|-------|------------|------|
| ProductName | Max 100 chars | shouldRejectProductNameExceedingMaxLength |
| ProductDesc | Max 500 chars | shouldRejectProductDescExceedingMaxLength |
| ProductType | Enum (CONE, FLAVOUR, TOPPING) | shouldRejectInvalidProductType |
| OrderTime | Non-null at creation | shouldRejectOrderCreationWithNullOrderTime |

---

## 8. Snyk Security Scan Results

### Backend (API) - Vulnerabilities Found

| Severity | Count | Examples |
|----------|-------|---------|
| Critical | 1 | Improper Certificate Validation |
| High | 10+ | HTTP Request Smuggling, Directory Traversal, Improper Authentication |
| Medium | 4 | Improper Encoding, Open Redirect |

### Backend (API) Vulnerabilities Detail

| Defect ID | Description | Severity | Source | Fix |
|-----------|-------------|----------|--------|------|
| SEC-001 | Improper Certificate Validation (tomcat-embed-core) | Critical | Snyk SCA | Upgrade tomcat-embed-core |
| SEC-002 | HTTP Request Smuggling | High | Snyk SCA | Upgrade Tomcat component |
| SEC-003 | Directory Traversal (spring-webmvc) | High | Snyk SCA | Upgrade Spring Framework |
| SEC-004 | Improper Authentication | High | Snyk SCA | Upgrade Tomcat component |
| SEC-005 | Allocation of Resources Without Limits (jackson-core) | High | Snyk SCA | Upgrade Jackson |
| SEC-006 | Improper Encoding or Escaping of Output | Medium | Snyk SCA | Upgrade Tomcat component |
| SEC-007 | Open Redirect | Medium | Snyk SCA | Upgrade Tomcat component |

### Scan Details
- **Backend**: Tested 50+ dependencies, found 14 vulnerabilities (1 Critical, 10 High, 3 Medium)
- **Frontend**: Tested 25 dependencies, no vulnerabilities found

---

## Test Execution

### Run All Tests (Java 21)

```bash
cd api
$env:JAVA_HOME="C:\Program Files\Java\jdk-21.0.10"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
.\mvnw.cmd test
```

### Run Specific Test Class

```bash
.\mvnw.cmd test -Dtest=OrderServiceTest
```

### Run Snyk Scan Tests (Requires SNYK_TOKEN)

```bash
$env:SNYK_TOKEN="your-token-here"
.\mvnw.cmd test -Dtest=SnykScanTest
```

---

## CI/CD Pipeline

This project uses GitHub Actions for continuous integration:

- **Workflow**: `.github/workflows/ci.yml`
- **Jobs**:
  1. **Build and Test** - Java 21 + Maven (100 tests), Node.js + Vitest (76 tests)
  2. **Snyk Security Scan** - Dependency and code vulnerability scanning

### How to View CI Results
1. Go to the GitHub repository
2. Click on the **Actions** tab
3. You will see two separate job results:
   - **Build and Test** - Shows test results
   - **Snyk Security Scan** - Shows security vulnerability results
4. Click on any job to see detailed logs and results

### CI Status

[![CI Pipeline](https://github.com/dingsiyid/scoops2go/actions/workflows/ci.yml/badge.svg)](https://github.com/dingsiyid/scoops2go/actions/workflows/ci.yml)

---

## Test Results Summary

| Module | Total | Passed | Failed | Errors |
|--------|-------|--------|--------|--------|
| Order Service | 42 | 37 | 4 | 1 |
| REST API Endpoints | 8 | 5 | 3 | 0 |
| Security Tests | 6 | 5 | 1 | 0 |
| Order Controller | 9 | 9 | 0 | 0 |
| Product Controller | 4 | 4 | 0 | 0 |
| Product Service | 4 | 4 | 0 | 0 |
| Promotion Data-Driven | 10 | 10 | 0 | 0 |
| Stub Payment Gateway | 3 | 3 | 0 | 0 |
| Performance Tests | 9 | 9 | 0 | 0 |
| Data Validation | 4 | 4 | 0 | 0 |
| Application Context | 2 | 2 | 0 | 0 |
| Snyk Scan | 3 | 3 | 0 | 0 |
| **Total** | **100** | **91** | **8** | **1** |

**Note on Snyk Scan Tests**:  
 The `SnykScanTest` class contains 3 test methods. Two of these methods are conditionally enabled only when the `SNYK_TOKEN` environment variable is set (using `@EnabledIfEnvironmentVariable`).  
 - **Local execution**: When running tests locally without a Snyk token, these 2 tests are **skipped** (this is intentional and safe).  
 - **CI execution**: In the GitHub Actions pipeline, the `SNYK_TOKEN` secret is injected via the `snyk-scan` job, allowing the full Snyk CLI scan to run and report actual vulnerabilities.  
 Therefore, the "Skipped: 2" count in the local test summary is expected and does not indicate a test failure.

---

## Defects Identified

| Defect ID | Location | Issue |
|-----------|----------|-------|
| DEF-001 | OrderService.validateBasketSize() | Uses `< 10` instead of `<= 10` |
| DEF-002 | OrderService.calcSurcharge() | Uses `isBefore(end)` excludes Sept 7 |
| DEF-003 | OrderService.megaMelt100() | Uses `>= 100` instead of `> 100` |
| DEF-004 | OrderService.frozen40() | Uses threshold 39.99 instead of 40.00 |
| DEF-005 | OrderService.tripleTreat3() | Uses `>= 3` instead of `== 3` |
| DEF-006 | OrderService.calcEstDeliveryMinutes() | Missing distance parameter |
| DEF-007 | OrderController | Product data validation issues |
| DEF-008 | OrderService | SQL injection in order ID parameter |
| DEF-009 | REST API | Product endpoint data issues |

**Note**: Tests are designed based on requirements. Code defects cause test failures, correctly exposing implementation gaps.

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

## Product Reference Data

| ID | Name | Type | Price |
|----|------|------|-------|
| 1 | Waffle Cone | CONE | £2.00 |
| 2 | Vanilla | FLAVOUR | £1.00 |
| 3 | Chocolate | FLAVOUR | £1.00 |
| 5 | Strawberry | FLAVOUR | £1.00 |
| 6 | Mint | FLAVOUR | £1.00 |
| 7 | Sugar Cone | CONE | £2.00 |
| 4 | Sprinkles | TOPPING | £0.50 |
| 8 | Chocolate Chips | TOPPING | £0.50 |
| 9 | Caramel | TOPPING | £0.50 |
| 10 | Nuts | TOPPING | £0.50 |
| 11 | Whipped Cream | TOPPING | £0.50 |
| 12 | Cherry | TOPPING | £0.50 |
