# Software Testing & Quality Assurance CW2 - Scoops2Go

[![CI Pipeline](https://github.com/dingsiyid/scoops2go/actions/workflows/ci.yml/badge.svg)](https://github.com/dingsiyid/scoops2go/actions/workflows/ci.yml)

## Project Overview

This repository contains the Scoops2Go ice cream ordering system with comprehensive test suite implementation. The system consists of:
- **Backend API**: Spring Boot 3.5.5 with JPA and H2 database
- **Frontend App**: Vue 3 with Vite

## Student Information

- **Name**: Siyi Ding
- **Student ID**: 21906039
- **Module**: Software Testing and Quality Assurance 2
- **Date**: 2026-04-09

## Project Structure

```
scoops2go-main/
├── api/                          # Spring Boot Backend
│   ├── src/main/java/            # Application source code
│   ├── src/test/java/            # Test source code
│   │   └── Scoops2Go/scoops2goapi/
│   │       ├── controller/       # Controller integration tests
│   │       ├── service/          # Service unit tests
│   │       └── infrastructure/   # Infrastructure tests
│   └── README.md                 # Backend testing documentation
│
├── app/                          # Vue 3 Frontend
│   ├── src/                      # Application source code
│   ├── tests/                    # Frontend tests
│   │   └── services/             # Service unit tests
│   └── README.md                 # Frontend documentation
```

## Summary of Work

### Test Case Design
- **Location**: `Siyi_Ding_21906039_Test_Cases.xlsx`
- **Content**: Comprehensive test case design covering all business rules, boundary conditions, and API endpoints

### Backend Tests (72 test cases)

**Updated test count**: 72 tests (including PromotionDataDrivenTest with external CSV data source)

- **Test Classes**:
  - `OrderServiceTest.java` (42 tests) - Unit tests for order business logic
  - `ProductServiceTest.java` (4 tests) - Unit tests for product service
  - `OrderControllerTest.java` (7 tests) - Integration tests for order endpoints
  - `ProductControllerTest.java` (4 tests) - Integration tests for product endpoints
  - `StubPaymentGatewayTest.java` (3 tests) - Payment gateway tests
  - `Scoops2GoApiApplicationTests.java` (2 tests) - Application context tests
  - `PromotionDataDrivenTest.java` (10 tests) - **External CSV data-driven tests using `@CsvFileSource`**

### External CSV Data-Driven Testing
- **CSV File Location**: `api/src/test/resources/promotion-test-data.csv`
- **Format**: `treatCount,minTotal,maxTotal,expectedPromotion,expectedDiscount`
- **Test Method**: `@CsvFileSource(resources = "/promotion-test-data.csv", numLinesToSkip = 1)`
- **Coverage**: Promotion code application based on treat count and order total thresholds

### Frontend Tests (73 test cases)
- **Location**: `app/tests/services/` and `app/tests/ui/`
- **Test Classes**:
  - `productService.test.js` (10 tests) - Product API service tests using Vitest
  - `orderService.test.js` (29 tests) - Order API service tests covering REQ-FR requirements
  - `component.test.js` (34 tests) - UI component tests for Hero, Toasts, CartView, ScoopsBuilderView, OrderTrackingView

### Test Coverage

| Category | Test Count | Description |
|----------|------------|-------------|
| Service Layer | 56 | Business logic and validation (Backend), including CSV data-driven |
| Controller Layer | 11 | API endpoint integration |
| Infrastructure | 3 | Payment gateway and data access |
| Application | 2 | Context loading and startup |
| Frontend Services | 39 | API service mocking (orderService + productService) |
| UI Components | 34 | Vue component rendering and interaction |
| **Total** | **145** | **Comprehensive requirements-based test coverage** |

## Test Methodology

### Data-Driven Testing (CSV)
- **Location**: `api/src/test/resources/promotion-test-data.csv`
- **PromotionDataDrivenTest**: 10 parameterized tests using CSV data source
- Tests promotion code application based on treat count and order total

### Black Box Testing Techniques Applied

#### Equivalence Partitioning
Used to divide input data into partitions of equivalent data from which test cases can be derived:

| Input Domain | Partitions | Example |
|-------------|------------|---------|
| Treats per Order | 0, 1-10, 11+ | Valid: 1-10 treats; Invalid: 0, 11+ |
| Flavors per Treat | 0, 1-3, 4+ | Valid: 1-3 flavors; Invalid: 0, 4+ |
| Toppings per Treat | 0, 1-5, 6+ | Valid: 0-5 toppings; Invalid: 6+ |
| Order Total | <13, >=13, >=40, >=100 | Different discount thresholds |

#### Boundary Value Analysis
Critical for numeric validations:

| Boundary | Test Values |
|----------|-------------|
| Min treats (1) | 0, 1, 2 |
| Max treats (10) | 9, 10, 11 |
| Min flavors (1) | 0, 1, 2 |
| Max flavors (3) | 2, 3, 4 |
| Max toppings (5) | 4, 5, 6 |
| LuckyForSome threshold | 12.99, 13.00, 13.01 |
| MegaMelt100 threshold | 99.00, 100.00, 100.01 |
| Frozen40 threshold | 3 treats, 4 treats, £39, £40, £45 |

### White Box Testing Applied

- **Service Layer**: Direct testing of business logic with mocked dependencies
- **Controller Layer**: Testing of request/response handling with TestRestTemplate
- **Repository Layer**: Testing with H2 in-memory database (Fake)

## Test Frameworks Used

**Backend (Java)**:
- JUnit 5 - Unit and integration testing
- Mockito - Mocking dependencies
- Spring Boot Test - Integration testing
- TestRestTemplate - REST API testing

**Frontend (JavaScript)**:
- Vitest 3.x - Unit testing
- @vue/test-utils - Vue component testing

## Test Doubles Applied

| Type | Usage in This Project |
|------|---------------------|
| **Mock** | OrderRepository, ProductRepository, PaymentGateway |
| **Stub** | Repository return values, time-based calculations |
| **Spy** | Method call monitoring in OrderService |
| **Fake** | H2 in-memory database for persistence |

## Test Independence & Cleanup

Each test is designed to be independent:
- `@AfterEach` methods clean up test data
- Fresh mocks created for each test via `@BeforeEach`
- Unique identifiers used to prevent data collision
- Database state reset between tests

## Running the Application

### Prerequisites

- **Java 21** (or JDK 21)
- **Node.js** (for frontend)
- **Maven** (for backend, included as wrapper)

### Start Backend API

```bash
cd api
# Using Java 21
#$env:JAVA_HOME="D:\Program Files\JetBrains\IntelliJ IDEA 2025.2.1\jbr"; $env:PATH="$env:JAVA_HOME\bin;$env:PATH"
.\mvnw.cmd spring-boot:run
```

The API will start at `http://localhost:8080`

### Start Frontend App

```bash
cd app
npm install
npm run dev
```

The app will start at `http://localhost:5173/`

### Run Tests

**Backend Tests**:
```bash
cd api
.\mvnw.cmd test
```

**Frontend Tests**:
```bash
cd app
npm test
```

## Key Features Tested

### Business Rules

| Rule | Test Coverage |
|------|---------------|
| Order creation and validation | 35 tests |
| Basket size validation (max 10 treats) | Boundary testing at 1, 10, 11 treats |
| Treat validation (1 cone, 1-3 flavors, 0-5 toppings) | Equivalence partition testing |
| Price calculation with BigDecimal precision | Precision to 2 decimal places |
| Summer surcharge (June 1 - September 7 inclusive) | Date boundary testing at May 31, June 1, Sept 7, Sept 8 |
| Delivery time calculation | Formula: 15 + 35*(treatCount/20 + productCount/60) |

### Promotion Codes

| Code | Condition | Discount | Test Coverage |
|------|-----------|----------|---------------|
| LuckyForSome | Subtotal >= £13.00 | 13% off | Threshold testing at £12.99, £13.00 |
| MegaMelt100 | Subtotal > £100.00 (strictly greater) | £20 off | Threshold testing at £100.00, £100.01 |
| Frozen40 | Treats >= 4 AND Subtotal >= £40.00 | 40% off | Combined condition testing |
| TripleTreat3 | Treats == 3 (exactly 3 treats) | £3 off | Treat count testing at 2, 3, 4 treats |
| ScoopThereItIs! | Any order | £1 off | Basic discount application |

### API Endpoints

| Endpoint | Method | Test Coverage |
|----------|--------|---------------|
| `/api/orders` | POST | Create order with valid/invalid data |
| `/api/orders/{id}` | GET | Order retrieval, 404 handling |
| `/api/orders` | PUT | Order update |
| `/api/orders/{id}/checkout` | POST | Payment processing |
| `/api/orders/{id}` | DELETE | Order deletion |
| `/api/products` | GET | All products, empty list |
| `/api/products/{id}` | GET | Single product, 404 handling |

### Exception Handling

| Exception | HTTP Status | Test Coverage |
|-----------|-------------|---------------|
| InvalidBasketException | 400 | Max treats exceeded |
| InvalidTreatException | 400 | Invalid treat configuration |
| InvalidPromotionException | 400 | Invalid promotion code |
| PaymentFailedException | 402 | Payment failure |
| ResourceNotFoundException | 404 | Non-existent resource |

## Test Reports

### Backend Reports
- **Location**: `api/target/surefire-reports/`
- **Format**: XML and text files
- **Coverage**: Detailed test results per class

### Frontend Reports
- **Location**: Terminal output (Vitest)
- **Format**: Standard output with colored test results

## CI/CD Pipeline

### GitHub Actions Configuration

This project uses GitHub Actions for continuous integration with comprehensive test execution:

- **Location**: `.github/workflows/ci.yml`
- **Trigger**: On push and pull request to main/develop branches

#### Pipeline Stages

| Stage | Description | Status Badge |
|-------|-------------|-------------|
| backend-test | Java 21 + Maven tests (all 72 tests) | ✅ |
| frontend-test | Node.js 20 + npm tests (all 73 tests) | ✅ |
| security-scan | Snyk SAST + SCA security scanning | ✅ |
| build-check | Build verification after tests pass | ✅ |

#### CI Pipeline Features

- **Parallel Execution**: Backend and frontend tests run in parallel jobs
- **Test Failure Blocking**: `continue-on-error: false` ensures failed tests block merge
- **NPM Caching**: Reduces build time by caching node_modules
- **Maven Caching**: Reduces build time by caching .m2 repository
- **Security Scanning**: Snyk integration for vulnerability detection

#### Running CI Locally

Before pushing, run tests locally:
```bash
# Backend tests (Java 21 required)
cd api && ./mvnw.cmd clean test

# Frontend tests
cd app && npm test
```

## Test Results

### Backend Test Results (Updated: 2026-04-15)

| Metric | Count |
|--------|-------|
| Total Tests | 72 |
| Passed | 67 |
| Failed | 4 |
| Errors | 1 |
| Skipped | 0 |

### Frontend Test Results (Updated: 2026-04-15)

| Metric | Count |
|--------|-------|
| Total Tests | 73 |
| Passed | 73 |
| Failed | 0 |
| Skipped | 0 |

### Combined Test Summary

| Category | Total | Passed | Failed |
|----------|-------|--------|--------|
| Backend | 72 | 67 | 5 |
| Frontend | 73 | 73 | 0 |
| **Total** | **145** | **140** | **5** |

### Failed Tests Analysis (Backend)

| Test Name | Issue | Root Cause |
|-----------|-------|------------|
| `shouldAcceptOrderWithTenTreats` | ERROR: Invalid basket size: 10 | Code validates basket size < 10 instead of <= 10 |
| `shouldApplySurchargeOnSeptember7` | Expected 0, got 1 | Code excludes September 7 from surcharge period |
| `shouldRejectMegaMelt100WhenAtOrBelowMinimum` | No exception thrown | Code uses >= 100 instead of > 100 |
| `shouldRejectFrozen40WhenTotalBelowMinimum` | No exception thrown | Code threshold is 39.99 instead of 40.00 |
| `shouldRejectTripleTreat3WhenMoreThanThreeTreats` | No exception thrown | Code uses >= 3 instead of == 3 |

**Note**: All 5 test failures are due to code defects (not test defects). The tests correctly reflect the business requirements.

## Defects Identified

Based on requirements-based testing, the following code defects were identified:

| Defect ID | Location | Issue | Status |
|-----------|----------|-------|--------|
| DEF-001 | OrderService.validateBasketSize() | 10 treats rejected, should accept (< 10 → <= 10) | ❌ UNFIXED |
| DEF-002 | OrderService.calcSurcharge() | September 7 excluded (!isAfter instead of isBefore) | ❌ UNFIXED |
| DEF-003 | OrderService.megaMelt100() | Should be strictly > 100, not >= 100 | ❌ UNFIXED |
| DEF-004 | OrderService.frozen40() | Threshold was 39.99, should be 40.00 | ❌ UNFIXED |
| DEF-005 | OrderService.tripleTreat3() | Should be exactly 3 treats, not >= 3 | ❌ UNFIXED |
| DEF-006 | OrderService.calcEstDeliveryMinutes() | Missing distance parameter | ⚠️ PENDING |

## Assessment Notes

This implementation follows:
- **AAA Pattern** (Arrange-Act-Assert) for all test cases
- **Mockito** for dependency isolation
- **Test Independence** - Each test cleans up after itself
- **Comprehensive Coverage** - All business rules and endpoints tested
- **Boundary Value Analysis** - Critical numeric boundaries tested
- **Equivalence Partitioning** - Input domains systematically covered
- **Decision Table Testing** - For multi-condition promotion codes like Frozen40
- **Requirements-Based Testing** - Tests designed from requirements, not implementation

**Note**: 5 tests fail due to code defects (not test defects). The tests correctly reflect the requirements.