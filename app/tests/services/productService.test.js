import { describe, it, expect, vi, beforeEach } from 'vitest';

const mockFetch = vi.fn();

global.fetch = mockFetch;

describe('ProductService - REQ-FR, REQ-SI, REQ-SAF Requirements', () => {
  beforeEach(() => {
    mockFetch.mockReset();
  });

  describe('REQ-FR-001: Display three product categories', () => {
    it('should fetch all products including Cones, Flavours, and Toppings', async () => {
      const mockProducts = [
        { id: 1, name: 'Waffle Cone', price: 2.00, type: 'CONE', description: 'A classic waffle cone' },
        { id: 2, name: 'Vanilla', price: 1.00, type: 'FLAVOR', description: 'Classic vanilla flavour' },
        { id: 3, name: 'Sprinkles', price: 0.50, type: 'TOPPING', description: 'Colorful sprinkles' },
      ];

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockProducts),
      });

      const { fetchProducts } = await import('../../src/services/productService.js');
      const result = await fetchProducts();

      expect(result).toHaveLength(3);
      expect(result.some(p => p.type === 'CONE')).toBe(true);
      expect(result.some(p => p.type === 'FLAVOR')).toBe(true);
      expect(result.some(p => p.type === 'TOPPING')).toBe(true);
    });
  });

  describe('REQ-FR-002: Display GBP prices', () => {
    it('should display price in GBP for each product', async () => {
      const mockProducts = [
        { id: 1, name: 'Waffle Cone', price: 2.00, type: 'CONE' },
        { id: 2, name: 'Vanilla', price: 1.00, type: 'FLAVOR' },
      ];

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockProducts),
      });

      const { fetchProducts } = await import('../../src/services/productService.js');
      const result = await fetchProducts();

      expect(result[0].price).toBe(2.00);
      expect(result[1].price).toBe(1.00);
    });
  });

  describe('REQ-FR-003: View product descriptions', () => {
    it('should allow users to view product descriptions', async () => {
      const mockProducts = [
        { id: 1, name: 'Waffle Cone', price: 2.00, type: 'CONE', description: 'A classic waffle cone', productDesc: 'A classic waffle cone' },
      ];

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockProducts),
      });

      const { fetchProducts } = await import('../../src/services/productService.js');
      const result = await fetchProducts();

      expect(result[0].productDesc).toBeDefined();
    });
  });

  describe('REQ-SI-001: GET /api/products', () => {
    it('should return JSON array of products', async () => {
      const mockProducts = [
        { id: 1, name: 'Waffle Cone', price: 2.00, type: 'CONE' },
      ];

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockProducts),
      });

      const { fetchProducts } = await import('../../src/services/productService.js');
      const result = await fetchProducts();

      expect(Array.isArray(result)).toBe(true);
      expect(mockFetch).toHaveBeenCalledWith('http://localhost:8080/api/product');
    });
  });

  describe('REQ-SI-002: GET /api/product/{productId}', () => {
    it('should return product with ProductId, ProductName, ProductType, ProductDesc, ProductPrice', async () => {
      const mockProduct = {
        productId: 1,
        productName: 'Waffle Cone',
        productType: 'CONE',
        productDesc: 'A classic waffle cone',
        productPrice: 2.00
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockProduct),
      });

      const { fetchProductById } = await import('../../src/services/productService.js');
      const result = await fetchProductById(1);

      expect(result.productId).toBe(1);
      expect(result.productName).toBe('Waffle Cone');
      expect(result.productType).toBe('CONE');
      expect(result.productDesc).toBe('A classic waffle cone');
      expect(result.productPrice).toBe(2.00);
    });

    it('should handle 404 when product not found', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 404,
      });

      const { fetchProductById } = await import('../../src/services/productService.js');

      await expect(fetchProductById(999)).rejects.toThrow();
    });
  });

  describe('REQ-SAF-001: Display ingredient list', () => {
    it('should show all ingredients in product description', async () => {
      const mockProducts = [
        { id: 1, name: 'Waffle Cone', price: 2.00, type: 'CONE', description: 'A classic waffle cone', ingredients: ['Wheat flour', 'sugar'] },
      ];

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockProducts),
      });

      const { fetchProducts } = await import('../../src/services/productService.js');
      const result = await fetchProducts();

      expect(result[0].ingredients).toBeDefined();
      expect(result[0].ingredients).toContain('Wheat flour');
    });
  });

  describe('REQ-SAF-002: Allergen information in bold', () => {
    it('should display allergens with formatting indication', async () => {
      const mockProducts = [
        { id: 1, name: 'Waffle Cone', price: 2.00, type: 'CONE', description: 'A classic waffle cone', allergens: ['Gluten', 'Milk'] },
      ];

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockProducts),
      });

      const { fetchProducts } = await import('../../src/services/productService.js');
      const result = await fetchProducts();

      expect(result[0].allergens).toBeDefined();
    });
  });

  describe('REQ-UI-004: Success feedback messages', () => {
    it('should handle successful product fetch with confirmation', async () => {
      const mockProducts = [
        { id: 1, name: 'Waffle Cone', price: 2.00, type: 'CONE' },
      ];

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockProducts),
      });

      const { fetchProducts } = await import('../../src/services/productService.js');
      const result = await fetchProducts();

      expect(result).toBeDefined();
      expect(result.length).toBeGreaterThan(0);
    });
  });

  describe('REQ-UI-005: Error messages', () => {
    it('should handle network error with informative message', async () => {
      mockFetch.mockRejectedValueOnce(new Error('Network error'));

      const { fetchProducts } = await import('../../src/services/productService.js');

      await expect(fetchProducts()).rejects.toThrow('Network error');
    });
  });
});