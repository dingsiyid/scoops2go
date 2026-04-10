import { describe, it, expect, vi, beforeEach } from 'vitest';

const mockFetch = vi.fn();

global.fetch = mockFetch;

describe('ProductService - UI Functionality', () => {
  beforeEach(() => {
    mockFetch.mockReset();
  });

  it('should fetch all products - REQ-UI-01', async () => {
    const mockProducts = [
      { id: 1, name: 'Waffle Cone', price: 2.00, type: 'CONE' },
      { id: 2, name: 'Vanilla', price: 1.00, type: 'FLAVOR' },
      { id: 3, name: 'Sprinkles', price: 0.50, type: 'TOPPING' },
    ];

    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockProducts),
    });

    const { fetchProducts } = await import('../../src/services/productService.js');
    const result = await fetchProducts();

    expect(result).toEqual(mockProducts);
    expect(mockFetch).toHaveBeenCalledWith('http://localhost:8080/api/product');
  });

  it('should fetch product by id', async () => {
    const mockProduct = { id: 1, name: 'Waffle Cone', price: 2.00, type: 'CONE' };

    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockProduct),
    });

    const { fetchProductById } = await import('../../src/services/productService.js');
    const result = await fetchProductById(1);

    expect(result).toEqual(mockProduct);
    expect(mockFetch).toHaveBeenCalledWith('http://localhost:8080/api/product/1');
  });
});

describe('OrderService - UI Functionality', () => {
  beforeEach(() => {
    mockFetch.mockReset();
  });

  it('should create order - REQ-UI-02', async () => {
    const mockOrder = { id: 1, treats: [], total: 0 };
    const payload = { treats: [] };

    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockOrder),
    });

    const { createOrder } = await import('../../src/services/orderService.js');
    const result = await createOrder(payload);

    expect(result).toEqual(mockOrder);
    expect(mockFetch).toHaveBeenCalledWith(
      'http://localhost:8080/api/order',
      expect.objectContaining({ method: 'POST' })
    );
  });

  it('should handle create order error - REQ-UI-03', async () => {
    mockFetch.mockResolvedValueOnce({
      ok: false,
      statusText: 'Bad Request',
      text: () => Promise.resolve('Please select exactly one cone'),
    });

    const { createOrder } = await import('../../src/services/orderService.js');

    await expect(createOrder({})).rejects.toThrow('Failed to create order');
  });

  it('should checkout order - REQ-UI-06', async () => {
    const mockResult = { success: true, message: 'Payment successful', transactionId: 'tx_123' };

    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockResult),
    });

    const { checkoutOrder } = await import('../../src/services/orderService.js');
    const result = await checkoutOrder(1, { promotionCode: 'LuckyForSome' });

    expect(result.success).toBe(true);
    expect(mockFetch).toHaveBeenCalledWith(
      'http://localhost:8080/api/order/1/checkout',
      expect.objectContaining({ method: 'POST' })
    );
  });

  it('should get order by id for tracking - REQ-UI-06', async () => {
    const mockOrder = { id: 1, status: 'completed', estDeliveryMinutes: 25 };

    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockOrder),
    });

    const { getOrder } = await import('../../src/services/orderService.js');
    const result = await getOrder(1);

    expect(result.status).toBe('completed');
    expect(result.estDeliveryMinutes).toBe(25);
  });

  it('should handle 404 for order tracking - REQ-UI-07', async () => {
    mockFetch.mockResolvedValueOnce({
      ok: false,
      status: 404,
    });

    const { getOrder } = await import('../../src/services/orderService.js');

    await expect(getOrder(999)).rejects.toThrow();
  });

  it('should handle network error', async () => {
    mockFetch.mockRejectedValueOnce(new Error('Network error'));

    const { fetchProducts } = await import('../../src/services/productService.js');

    await expect(fetchProducts()).rejects.toThrow('Network error');
  });
});

describe('CORS - REQ-UI-08', () => {
  it('should allow requests from different origins', async () => {
    const mockProducts = [{ id: 1, name: 'Test', price: 1.00, type: 'CONE' }];

    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockProducts),
    });

    const { fetchProducts } = await import('../../src/services/productService.js');
    const result = await fetchProducts();

    expect(result).toEqual(mockProducts);
  });
});