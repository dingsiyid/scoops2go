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
│   └── README.md                 # Backend testing documentation
│
├── app/                          # Vue 3 Frontend
│   ├── src/                      # Application source code
│   ├── tests/                    # Frontend tests
│   │   ├── services/            # Service unit tests
│   │   └── ui/                  # UI component tests
│   └── README.md                 # Frontend documentation
│
└── README.md                     # Main project documentation
```

---

## Test Summary

| Category | Total | Passed | Failed | Errors |
|----------|-------|--------|--------|--------|
| **Backend (Java 21)** | 100 | 91 | 8 | 1 |
| **Frontend (Vitest)** | 76 | 76 | 0 | 0 |
| **Total** | **176** | **167** | **8** | **1** |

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
$env:JAVA_HOME="C:\Program Files\Java\jdk-21.0.10"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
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

### Frontend (App)
- ✅ No vulnerabilities found

### Scan Details
- **Backend**: Tested 50+ dependencies, found 14 vulnerabilities (1 Critical, 10 High, 3 Medium)
- **Frontend**: Tested 25 dependencies, no vulnerabilities found

---

## CI/CD Pipeline

### Pipeline Configuration
- **File**: `.github/workflows/ci.yml`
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

**Note**: Snyk scanning requires a valid `SNYK_TOKEN` stored as a GitHub Secret.

---

## CI/CD Pipeline Status

| Stage | Description | Status |
|-------|-------------|--------|
| backend-test | Java 21 + Maven (100 tests) | ✅ |
| frontend-test | Node.js + Vitest (76 tests) | ✅ |
| security-scan | Snyk SAST + SCA | ✅ |
| build-check | Build verification | ✅ |
