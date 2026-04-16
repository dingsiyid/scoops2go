# Scoops2Go Frontend Application

## Overview

This is the Vue 3 frontend application for the Scoops2Go ice cream ordering system.

## Tech Stack

- **Vue 3** - Progressive JavaScript framework
- **Vite** - Next-generation frontend build tool
- **Vue Router** - Official router for Vue.js

## Project Structure

```
app/
├── src/
│   ├── components/       # Reusable Vue components
│   │   ├── Hero.vue     # Landing page hero section
│   │   └── Toasts.vue   # Toast notification system
│   ├── views/           # Page components
│   │   ├── AboutView.vue
│   │   ├── CartView.vue
│   │   ├── NotFoundView.vue
│   │   ├── OrderTrackingView.vue
│   │   └── ScoopsBuilderView.vue
│   ├── services/        # API service modules
│   │   ├── coneService.js
│   │   ├── flavourService.js
│   │   ├── orderService.js
│   │   ├── productService.js
│   │   ├── toppingService.js
│   │   └── toastService.js
│   ├── router/         # Vue Router configuration
│   ├── assets/         # Static assets (CSS, images)
│   ├── App.vue         # Root component
│   ├── api.js          # API base URL configuration
│   └── main.js         # Application entry point
├── tests/              # Test files
│   ├── services/       # Service unit tests
│   │   ├── productService.test.js
│   │   └── orderService.test.js
│   └── ui/             # UI component tests
│       └── component.test.js
├── index.html          # HTML entry point
├── package.json        # Dependencies and scripts
├── vite.config.js      # Vite configuration
└── README.md           # This file
```

## Recommended IDE Setup

[Visual Studio Code](https://code.visualstudio.com/) with [Vue - Official](https://marketplace.visualstudio.com/items?itemName=Vue.volar) extension.

## Project Setup

```sh
npm install
```

## Development

### Compile and Hot-Reload for Development

```sh
npm run dev
```

The application will be available at `http://localhost:5173/` (or next available port).

### Compile and Minify for Production

```sh
npm run build
```

### Preview Production Build

```sh
npm run preview
```

## Testing

### Run Frontend Tests

```sh
npm test
```

### Run Tests in Watch Mode

```sh
npm run test:watch
```

## Frontend Test Coverage

| Test File | Tests | Description |
|-----------|-------|-------------|
| `productService.test.js` | 10 | Product API tests covering REQ-FR, REQ-SI, REQ-SAF |
| `orderService.test.js` | 29 | Order API tests covering REQ-FR, REQ-BR, REQ-UI |
| `component.test.js` | 34 | UI component tests for Hero, Toasts, CartView, ScoopsBuilderView, OrderTrackingView |
| `snykScan.test.js` | 3 | Snyk security scan configuration tests |
| **Total** | **76** | |

### ProductService Tests (10 tests - Requirements Based)
- **REQ-FR-001**: Display three product categories (Cones, Flavours, Toppings)
- **REQ-FR-002**: Display GBP prices
- **REQ-FR-003**: View product descriptions
- **REQ-SI-001**: GET /api/products - JSON array return
- **REQ-SI-002**: GET /api/product/{productId} - Single product with all fields
- **REQ-SAF-001**: Display ingredient list
- **REQ-SAF-002**: Allergen information display
- **REQ-UI-004**: Success feedback messages
- **REQ-UI-005**: Error handling

### OrderService Tests (29 tests - Requirements Based)
- **REQ-FR-005**: Basket with unique order ID (2 tests)
- **REQ-FR-006**: Calculate total cost including delivery (2 tests)
- **REQ-FR-007**: Calculate estimated delivery time (1 test)
- **REQ-FR-008**: Checkout and payment (2 tests)
- **REQ-FR-009**: Estimated delivery time display (1 test)
- **REQ-FR-010**: Search order by unique order ID (2 tests)
- **REQ-FR-011 & REQ-FR-012**: Promotion codes (3 tests)
- **REQ-BR-001**: Treat creation rules (4 tests)
- **REQ-BR-002**: Delivery Fee Summer Surcharge Boundaries (4 tests)
- **REQ-BR-003**: Delivery Time Calculation Formula (4 tests)
- **REQ-FR-011**: Promotion codes Active/Inactive Management (2 tests)
- **REQ-SAF-001 & REQ-SAF-002**: Product ingredients and allergens (1 test)
- **REQ-UI-005**: Error handling (1 test)

### Component Tests (34 tests - UI & Interaction)

#### Basic UI Components
- **Hero.vue**: Branding and title display (1 test)
- **Toasts.vue**: Toast notification system (2 tests)
- **CartView.vue**: Cart display and total calculation (3 tests)
- **ScoopsBuilderView.vue**: Scoops builder component (3 tests)
- **OrderTrackingView.vue**: Order tracking display (3 tests)

#### Additional UI Tests (NEW - Requirements Based)
- **Accessibility (REQ-UI-002)**: TC_UI_A11Y_001 - Keyboard navigation tabindex
- **Error Messaging (REQ-UI-005)**: TC_UI_ERR_001, TC_UI_ERR_002 - Invalid treat and promo errors
- **Allergen Display (REQ-SAF-002)**: TC_UI_SAF_002 - Allergen bold display
- **Branding (REQ-UI-003)**: TC_UI_BRAND_CONSISTENCY - Brand name consistency
- **Order Tracking UI (REQ-FR-009, REQ-FR-010)**: TC_UI_TRACK_001/002/003 - Delivery time and order lookup
- **Usability (REQ-USE-001)**: TC_UI_USE_001 - Checkout button interaction
- **Cart UI (REQ-UI-004)**: TC_UI_005 - Cart totals, TC_UI_SUCCESS_FEEDBACK - Item added popup
- **Seasonal Surcharge (REQ-BR-002)**: TC_UI_SEASONAL_SURCHARGE - Summer surcharge display
- **Promo UI (REQ-FR-012)**: TC_UI_PROMO_APPLY, TC_UI_PROMO_INVALID_MSG - Promo code UI feedback

## Snyk Security Scan Results

### Frontend (App)
- ✅ No vulnerabilities found
- **Scan Details**: Tested 25 dependencies, no vulnerabilities found

### Backend (API) - Summary
- **Critical**: 1 vulnerability
- **High**: 10 vulnerabilities
- **Medium**: 3 vulnerabilities
- **Total**: 14 vulnerabilities

## API Configuration

The frontend connects to the backend API via:

```javascript
BASE_URL = 'http://localhost:8080/api'
```

Ensure the backend API is running at `http://localhost:8080` before starting the frontend.

## Features

### User Interface
- **Hero Section**: Landing page with branding
- **Scoops Builder**: Interactive ice cream customization
- **Shopping Cart**: Order management and checkout
- **Order Tracking**: Order status inquiry

### Services
- **Product Service**: Fetch and manage products
- **Order Service**: Create, update, checkout, and track orders
- **Toast Service**: User notification system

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
