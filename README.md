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

### Backend Tests (55 test cases)
- **Location**: `api/src/test/java/`
- **Test Classes**:
  - `OrderServiceTest.java` (35 tests) - Unit tests for order business logic
  - `ProductServiceTest.java` (4 tests) - Unit tests for product service
  - `OrderControllerTest.java` (7 tests) - Integration tests for order endpoints
  - `ProductControllerTest.java` (4 tests) - Integration tests for product endpoints
  - `StubPaymentGatewayTest.java` (3 tests) - Infrastructure tests
  - `Scoops2GoApiApplicationTests.java` (2 tests) - Application context tests

### Frontend Tests (9 test cases)
- **Location**: `app/tests/services/`
- **Test Classes**:
  - `productService.test.js` (9 tests) - Service layer tests using Vitest

### Test Coverage

| Category | Test Count | Description |
|----------|------------|-------------|
| Service Layer | 39 | Business logic and validation |
| Controller Layer | 11 | API endpoint integration |
| Infrastructure | 3 | Payment gateway and data access |
| Application | 2 | Context loading and startup |
| Frontend Services | 9 | API service mocking |
| **Total** | **64** | **55 passed, 5 failed, 9.1% failure due to code defects** |

## Test Methodology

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

The app will start at `http://localhost:5174/`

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
| Delivery time calculation | Formula: base + treatCount*2 + productCount*1 |

### Promotion Codes

| Code | Condition | Discount | Test Coverage |
|------|-----------|----------|---------------|
| LuckyForSome | Subtotal >= £13.00 | 13% off | Threshold testing at £12.99, £13.00 |
| MegaMelt100 | Subtotal >= £100.00 | £20 off | Threshold testing at £99.00, £100.00 |
| Frozen40 | Treats >= 4 AND Subtotal >= £40 | 40% off (not 60%) | Combined condition testing |
| TripleTreat3 | Treats >= 3 | £3 off | Treat count testing at 2, 3 treats |
| ScoopThereItIs! | Any order | £1 off | Basic discount application |

### API Endpoints

| Endpoint | Method | Test Coverage |
|----------|--------|---------------|
| `/api/order` | POST | Create order with valid/invalid data |
| `/api/order/{id}` | GET | Order retrieval, 404 handling |
| `/api/order` | PUT | Order update |
| `/api/order/{id}/checkout` | POST | Payment processing |
| `/api/order/{id}` | DELETE | Order deletion |
| `/api/product` | GET | All products, empty list |
| `/api/product/{id}` | GET | Single product, 404 handling |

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

This project uses GitHub Actions for continuous integration:

- **Location**: `.github/workflows/ci.yml`
- **Trigger**: On push and pull request to main/master/develop branches

#### Pipeline Stages

| Stage | Description | Status Badge |
|-------|-------------|-------------|
| backend-test | Java 21 + Maven tests | ✅ |
| frontend-test | Node.js 20 + npm tests | ✅ |
| e2e-test | End-to-end verification | ✅ |
| build-check | Build verification | ✅ |

#### Running CI Locally

Before pushing, run tests locally:
```bash
# Backend tests
cd api && ./mvnw.cmd test

# Frontend tests
cd app && npm test
```

## Defects Identified

Based on requirements-based testing, the following code defects were found:

| Defect ID | Location | Issue | Severity |
|-----------|----------|-------|----------|
| DEF-001 | OrderService (basket validation) | 10 treats rejected, should accept (code uses < 10) | High |
| DEF-002 | OrderService (surcharge date) | September 7 excluded, should include (code uses isBefore) | High |
| DEF-003 | OrderService (delivery formula) | Formula mismatch: expected 14, actual 23 | Medium |
| DEF-004 | OrderService (delivery formula) | Formula mismatch: expected 18, actual 26 | Medium |
| DEF-005 | OrderService (delivery formula) | Formula mismatch: expected 22, actual 29 | Medium |

**Total**: 5 defects found, 50 tests passing, 5 tests failing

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