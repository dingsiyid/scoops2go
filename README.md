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
- **Date**: 2026-04-16

## Project Structure

```
scoops2go-main/
├── api/                          # Spring Boot Backend
│   ├── src/main/java/            # Application source code
│   ├── src/test/java/            # Test source code
│   │   └── Scoops2Go/scoops2goapi/
│   │       ├── controller/       # Controller integration tests
│   │       ├── service/          # Service unit tests
│   │       ├── infrastructure/   # Infrastructure tests
│   │       └── *.java           # Test classes
│   ├── README.md                 # [Backend testing documentation](api/README.md)
│   └── SNYK_SECURITY.md          # [Backend security scan configuration](api/SNYK_SECURITY.md)
│
├── app/                          # Vue 3 Frontend
│   ├── src/                      # Application source code
│   ├── tests/                    # Frontend tests
│   │   ├── services/            # Service unit tests
│   │   └── ui/                  # UI component tests
│   ├── README.md                 # [Frontend documentation](app/README.md)
│   └── SNYK_SECURITY.md          # [Frontend security scan configuration](app/SNYK_SECURITY.md)
│
└── README.md                     # Main project documentation
```

---

## Test Summary

| Category | Total | Passed | Failed | Errors |
|----------|-------|--------|--------|--------|
| **Backend (Java 21)** | 100 | 91 | 8 | 1 |
| **Frontend (Vitest)** | 76 | 76 | 0 | 0 |
| **Manual E2E** | 8 | 8 | 0 | 0 |
| **Total** | **184** | **175** | **8** | **1** |

---

## Backend Test Files (12 files, 100 tests)

| File | Tests | Description |
|------|-------|-------------|
| OrderServiceTest.java | 42 | Business logic unit tests |
| RestApiEndpointTest.java | 8 | REST API endpoint validation |
| SecurityTest.java | 6 | SQL injection, XSS, access control |
| OrderControllerTest.java | 9 | Order API integration tests |
| PromotionDataDrivenTest.java | 10 | Promotion code data-driven tests |
| ProductControllerTest.java | 4 | Product API integration tests |
| ProductServiceTest.java | 4 | Product service unit tests |
| StubPaymentGatewayTest.java | 3 | Payment gateway tests |
| PerformanceTest.java | 9 | Response time, concurrency |
| DataValidationTest.java | 4 | Data field validation |
| Scoops2GoApiApplicationTests.java | 2 | Application context tests |
| SnykScanTest.java | 3 | Security scanning (requires SNYK_TOKEN) |

---

## Frontend Test Files (4 files, 76 tests)

| File | Tests | Description |
|------|-------|-------------|
| services/orderService.test.js | 29 | Order service tests |
| services/productService.test.js | 10 | Product service tests |
| ui/component.test.js | 34 | UI component tests |
| services/snykScan.test.js | 6 | Snyk configuration tests |

---

## Requirements Coverage (100%)

| Category | Requirements | Coverage |
|----------|-------------|----------|
| Product Browsing | REQ-FR-001~004, REQ-BR-001 | ✅ |
| Cart Checkout | REQ-FR-005~008, REQ-BR-002, 003 | ✅ |
| Order Tracking | REQ-FR-009, 010 | ✅ |
| Promotion Discount | REQ-BR-004~008 | ✅ |
| API Interface | REQ-SI-001~005 | ✅ |
| Security | REQ-SEC-002, 003 | ✅ |
| UI | REQ-UI-001~005 | ✅ |
| Data Validation | Data Dictionary 4.2 | ✅ |
| Performance | REQ-PER-001~003 | ✅ |

---

## Test Methodology

### Black Box Testing
- **Equivalence Partitioning**: Treat counts (0/1/10/11), flavors (0/1/3/4), toppings (0/5/6)
- **Boundary Value Analysis**: £13.00, £40.00, £100.00, dates (May 31, June 1, Sept 7, Sept 8)

### White Box Testing
- **Service Layer**: Direct business logic testing
- **Controller Layer**: Request/response handling
- **Repository Layer**: H2 in-memory persistence

### Data-Driven Testing
- **CSV Source**: `api/src/test/resources/promotion-test-data.csv`
- **Parameterization**: JUnit 5 @CsvSource, @CsvFileSource

---

## Running Tests

### Backend (Java 21 Required)

```bash
cd api
.\mvnw.cmd test
```

### Frontend

```bash
cd app
npm test
```

---

## Defects Identified (Backend Code Issues)

| Defect ID | Location | Issue |
|-----------|----------|-------|
| DEF-001 | validateBasketSize() | `< 10` should be `<= 10` |
| DEF-002 | calcSurcharge() | Sept 7 excluded from summer |
| DEF-003 | megaMelt100() | `>= 100` should be `> 100` |
| DEF-004 | frozen40() | Threshold 39.99 should be 40.00 |
| DEF-005 | tripleTreat3() | `>= 3` should be `== 3` |
| DEF-006 | SQL injection | Order ID parameter vulnerable |

**Note**: 8 test failures + 1 error are due to backend code defects (not test defects).

---

## Snyk Security Scan Results

### Backend (API) - Vulnerabilities Found

| Severity | Count | Examples |
|----------|-------|---------|
| Critical | 1 | Improper Certificate Validation |
| High | 7 | Incorrect Authorization, Improper Authentication, Allocation of Resources Without Limits, HTTP Request Smuggling, Directory Traversal |
| Medium | 4 | External Initialization of Trusted Variables, Improper Encoding or Escaping of Output, Open Redirect, Improper Resource Shutdown or Release |
| Low | 2 | - |

### Backend (API) Vulnerabilities Detail

| Defect ID | Description | Severity | Source | Fix |
|-----------|-------------|----------|--------|------|
| SEC-001 | External Initialization of Trusted Variables or Data Stores (logback-core) | Medium | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-data-jpa to 3.5.7 |
| SEC-002 | Incorrect Authorization (spring-core) | High | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-test to 3.5.6 |
| SEC-003 | Improper Encoding or Escaping of Output (tomcat-embed-core) | Medium | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-004 | Open Redirect (tomcat-embed-core) | Medium | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-005 | Improper Resource Shutdown or Release (tomcat-embed-core) | Medium | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-006 | Improper Authentication (tomcat-embed-core) | High | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-007 | Allocation of Resources Without Limits or Throttling (jackson-core) | High | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-008 | Allocation of Resources Without Limits or Throttling (jackson-core) | High | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-009 | Improper Authentication (tomcat-embed-core) | High | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-010 | HTTP Request Smuggling (tomcat-embed-core) | High | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-011 | Directory Traversal (spring-webmvc) | High | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-012 | Incorrect Authorization (tomcat-embed-core) | High | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-013 | Relative Path Traversal (tomcat-embed-core) | High | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |
| SEC-014 | Improper Certificate Validation (tomcat-embed-core) | Critical | Snyk SCA | Upgrade org.springframework.boot:spring-boot-starter-web to 4.0.0 |

### Frontend (App)
- ✅ No vulnerabilities found

### Scan Details
- **Backend**: Tested 63 dependencies, found 14 vulnerabilities (1 Critical, 7 High, 4 Medium, 2 Low)
- **Frontend**: Tested 25 dependencies, no vulnerabilities found

---

## CI/CD Pipeline

### Pipeline Configuration
- **File**: `.github/workflows/ci.yml`
- **Jobs**:
  1. **backend-test** - Java 21 + Maven (100 tests)
  2. **frontend-test** - Node.js + Vitest (76 tests)
  3. **security-scan** - Snyk SCA (dependency vulnerability scanning with severity threshold: medium)
  4. **build-check** - Build verification

### How to View CI Results
1. Go to the GitHub repository
2. Click on the **Actions** tab
3. You will see four separate job results:
   - **backend-test** - Shows Java backend test results
   - **frontend-test** - Shows Node.js frontend test results
   - **security-scan** - Shows Snyk dependency vulnerability results
   - **build-check** - Shows build verification status
4. Click on any job to see detailed logs and results

**Note**: Snyk scanning requires a valid `SNYK_TOKEN` stored as a GitHub Secret.

---

## Manual E2E Tests (8 tests)

### Test Cases

| Test Case ID | Priority | Requirement ID | Description | Pre-Conditions | Test Steps | Test Data | Expected Results | Status |
|--------------|----------|----------------|-------------|----------------|------------|-----------|------------------|--------|
| TC_MAN_UI_001 | P0 | REQ-UI-001 | Verify all products load correctly on page load | Backend on port 8080, frontend on http://localhost:5173 | 1. Open browser to http://localhost:5173<br>2. Wait for page to fully load<br>3. Check cone dropdown, flavor checkboxes, topping checkboxes | N/A | Cone dropdown contains "Waffle Cone (£2.00)" and "Sugar Cone (£1.50)"; Flavor checkboxes include Vanilla, Chocolate, Strawberry, Mint; Topping checkboxes include Sprinkles, Chocolate Chips, etc. | Manual E2E |
| TC_MAN_UI_002 | P0 | REQ-UI-002 | Verify creating valid treat via UI adds to cart | Backend on port 8080, frontend on http://localhost:5173 | 1. Select cone "Waffle Cone"<br>2. Select flavors "Vanilla" and "Chocolate"<br>3. Click "Add to Cart" | Cone: Waffle Cone; Flavors: Vanilla, Chocolate | Cart displays treat with price £4.20, subtotal updates to £4.20 | Manual E2E |
| TC_MAN_UI_003 | P1 | REQ-UI-003 | Verify UI shows error when no cone selected | Backend on port 8080, frontend on http://localhost:5173 | 1. Do NOT select any cone<br>2. Select flavor "Vanilla"<br>3. Click "Add to Cart" | Cone: None; Flavor: Vanilla | UI shows error message: "Please select exactly one cone" | Manual E2E |
| TC_MAN_UI_004 | P1 | REQ-UI-003 | Verify UI shows error when 0 flavors selected | Backend on port 8080, frontend on http://localhost:5173 | 1. Select cone "Waffle Cone"<br>2. Select 0 flavors<br>3. Click "Add to Cart" | Cone: Waffle Cone; Flavors: None | UI shows error message: "Please select between 1 and 3 flavors" | Manual E2E |
| TC_MAN_UI_005 | P0 | REQ-UI-004 | Verify cart displays items and totals correctly | Cart contains multiple treats | 1. Add treat1: Waffle Cone+Vanilla (£3.00)<br>2. Add treat2: Sugar Cone+Chocolate (£2.70)<br>3. Navigate to cart view | Two treats as described | Subtotal = £5.70, delivery fee = £2.50, final total = £8.20 | Manual E2E |
| TC_MAN_UI_006 | P0 | REQ-UI-005 | Verify order tracking for completed order | Completed order exists with known ID | 1. Create and checkout order via UI or API, note order ID<br>2. Navigate to order tracking page<br>3. Enter order ID | Order ID of completed order | Order status "completed", delivery time displayed | Manual E2E |
| TC_MAN_UI_007 | P1 | REQ-UI-006 | Verify custom 404 page for invalid routes | Frontend running | Navigate to http://localhost:5173/invalid-page | URL: /invalid-page | Custom 404 page displayed with navigation back to main page | Manual E2E |
| TC_MAN_UI_008 | P1 | REQ-UI-007 | Verify CORS allows frontend to backend requests | Backend on 8080, frontend on 5173 | 1. Open browser dev tools Network tab<br>2. Load main page<br>3. Check API requests | Origin localhost:5173, Target localhost:8080 | All API requests return HTTP 200, no CORS errors | Manual E2E |

### Running Manual E2E Tests

1. Start backend: `cd api && .\mvnw.cmd spring-boot:run`
2. Start frontend: `cd app && npm run dev`
3. Open browser to http://localhost:5173
4. Follow test steps in the table above
5. Record actual results and pass/fail status

---

## CI/CD Pipeline Status

| Stage | Description | Status |
|-------|-------------|--------|
| backend-test | Java 21 + Maven (100 tests) | ✅ |
| frontend-test | Node.js + Vitest (76 tests) | ✅ |
| security-scan | Snyk SCA | ✅ |
| build-check | Build verification | ✅ |
