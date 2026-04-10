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
│   └── services/       # Service unit tests
│       └── productService.test.js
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
| `productService.test.js` | 10 | Service layer API tests |

### ProductService Tests (3 tests)
- `should fetch all products` - Tests GET /api/product
- `should fetch product by id` - Tests GET /api/product/{id}
- `should handle fetch error` - Tests error handling

### OrderService Tests (7 tests)
- `should create an order` - Tests POST /api/order
- `should get an order by id` - Tests GET /api/order/{id}
- `should checkout an order` - Tests POST /api/order/{id}/checkout
- `should handle create order error` - Tests error handling
- `should clear an order` - Tests DELETE /api/order/{id}
- `should search order by order number` - Tests order search
- `should update an order` - Tests PUT /api/order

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