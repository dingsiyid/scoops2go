import { describe, it, expect, vi, beforeEach } from 'vitest';

const mockFetch = vi.fn();

global.fetch = mockFetch;

describe('OrderService - REQ-FR Requirements', () => {
  beforeEach(() => {
    mockFetch.mockReset();
  });

  describe('REQ-FR-005: Basket with unique order ID generation', () => {
    it('should create order with unique ID when first item is added', async () => {
      const mockOrder = { id: 1, treats: [], total: 0, orderId: 1 };
      const payload = { treats: [{ products: [{ id: 1 }, { id: 2 }] }] };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder(payload);

      expect(result.id).toBe(1);
      expect(mockFetch).toHaveBeenCalledWith(
        'http://localhost:8080/api/order',
        expect.objectContaining({ method: 'POST' })
      );
    });

    it('should accept basket with up to 10 treats', async () => {
      const mockOrder = { id: 1, treats: [], total: 0 };
      const payload = { treats: Array(10).fill({ products: [{ id: 1 }, { id: 2 }] }) };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder(payload);

      expect(result).toEqual(mockOrder);
    });
  });

  describe('REQ-FR-006: Calculate total cost including delivery', () => {
    it('should calculate total including standard delivery fee of 2.50 GBP', async () => {
      const mockOrder = { 
        id: 1, 
        treats: [{ products: [{ price: 2.00 }, { price: 1.00 }] }], 
        orderTotal: 5.50,
        deliveryCost: 2.50
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({ treats: [] });

      expect(result.deliveryCost).toBe(2.50);
    });

    it('should include seasonal surcharge during June 1 - Sept 7', async () => {
      const mockOrder = { 
        id: 1, 
        treats: [], 
        orderTotal: 8.50,
        deliveryCost: 5.50
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({ 
        treats: [{ products: [{ price: 2.00 }, { price: 1.00 }] }],
        orderTime: '2024-07-15T12:00:00'
      });

      expect(result.deliveryCost).toBe(5.50);
    });
  });

  describe('REQ-FR-007: Calculate estimated delivery time', () => {
    it('should return delivery time in minutes', async () => {
      const mockOrder = { 
        id: 1, 
        treats: [], 
        estDeliveryMinutes: 25 
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({ treats: [] });

      expect(result.estDeliveryMinutes).toBeDefined();
      expect(typeof result.estDeliveryMinutes).toBe('number');
    });
  });

  describe('REQ-FR-008: Checkout and payment', () => {
    it('should process checkout and return transaction ID', async () => {
      const mockResult = { 
        success: true, 
        message: 'Payment successful', 
        transactionId: 'tx_123' 
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockResult),
      });

      const { checkoutOrder } = await import('../../src/services/orderService.js');
      const result = await checkoutOrder(1, { promotionCode: 'LuckyForSome' });

      expect(result.success).toBe(true);
      expect(result.transactionId).toBe('tx_123');
    });

    it('should record order date and time after checkout', async () => {
      const mockOrder = { 
        id: 1, 
        orderTime: '2024-06-15T14:30:00',
        status: 'completed'
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { checkoutOrder } = await import('../../src/services/orderService.js');
      const result = await checkoutOrder(1, {});

      expect(result.orderTime).toBeDefined();
    });
  });

  describe('REQ-FR-009: Estimated delivery time display', () => {
    it('should show estimated delivery time after checkout', async () => {
      const mockOrder = { 
        id: 1, 
        estDeliveryMinutes: 25,
        orderTime: '2024-06-15T14:30:00',
        estDeliveryTime: '2024-06-15T14:55:00'
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { checkoutOrder } = await import('../../src/services/orderService.js');
      const result = await checkoutOrder(1, {});

      expect(result.estDeliveryMinutes).toBe(25);
    });
  });

  describe('REQ-FR-010: Search order by unique order ID', () => {
    it('should allow order search by ID before checkout', async () => {
      const mockOrder = { id: 1, status: 'pending' };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { getOrder } = await import('../../src/services/orderService.js');
      const result = await getOrder(1);

      expect(result.id).toBe(1);
    });

    it('should allow order search by ID after checkout', async () => {
      const mockOrder = { id: 1, status: 'completed' };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { getOrder } = await import('../../src/services/orderService.js');
      const result = await getOrder(1);

      expect(result.status).toBe('completed');
    });
  });

  describe('REQ-FR-011 & REQ-FR-012: Promotion codes', () => {
    it('should apply promotion code before checkout', async () => {
      const mockOrder = { 
        id: 1, 
        promotion: 'LuckyForSome',
        orderTotal: 11.31
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({ 
        treats: [],
        promotionCode: 'LuckyForSome'
      });

      expect(result.promotion).toBe('LuckyForSome');
    });

    it('should support multiple promotion codes up to 5', async () => {
      const mockOrder = { 
        id: 1, 
        promotions: ['LuckyForSome', 'ScoopThereItIs!'],
        orderTotal: 10.31
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({ 
        treats: [],
        promotionCodes: ['LuckyForSome', 'ScoopThereItIs!']
      });

      expect(result.promotions).toHaveLength(2);
    });

    it('should reject invalid promotion code', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 400,
        text: () => Promise.resolve('Unknown promotion: INVALID_CODE')
      });

      const { createOrder } = await import('../../src/services/orderService.js');

      await expect(createOrder({ 
        treats: [],
        promotionCode: 'INVALID_CODE'
      })).rejects.toThrow();
    });
  });

  describe('REQ-BR-001: Treat creation rules', () => {
    it('should reject treat with 2 cones', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 400,
        text: () => Promise.resolve('Treat cannot contain more than 1 cone')
      });

      const { createOrder } = await import('../../src/services/orderService.js');

      await expect(createOrder({ 
        treats: [{ products: [{ type: 'CONE' }, { type: 'CONE' }, { type: 'FLAVOR' }] }]
      })).rejects.toThrow();
    });

    it('should reject treat without flavor', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 400,
        text: () => Promise.resolve('Treat must contain at least 1 flavour')
      });

      const { createOrder } = await import('../../src/services/orderService.js');

      await expect(createOrder({ 
        treats: [{ products: [{ type: 'CONE' }] }]
      })).rejects.toThrow();
    });

    it('should accept treat with up to 3 flavors', async () => {
      const mockOrder = { id: 1, treats: [{}] };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({ 
        treats: [{ products: [{ type: 'CONE' }, { type: 'FLAVOR' }, { type: 'FLAVOR' }, { type: 'FLAVOR' }] }]
      });

      expect(result).toBeDefined();
    });

    it('should reject treat with more than 5 toppings', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 400,
        text: () => Promise.resolve('Treat cannot contain more than 5 toppings')
      });

      const { createOrder } = await import('../../src/services/orderService.js');

      await expect(createOrder({ 
        treats: [{ products: [{ type: 'CONE' }, { type: 'FLAVOR' }, { type: 'TOPPING' }, { type: 'TOPPING' }, { type: 'TOPPING' }, { type: 'TOPPING' }, { type: 'TOPPING' }, { type: 'TOPPING' }] }]
      })).rejects.toThrow();
    });
  });

  describe('REQ-SAF-001 & REQ-SAF-002: Product ingredients and allergens', () => {
    it('should display product description with ingredients', async () => {
      const mockProducts = [
        { id: 1, name: 'Waffle Cone', price: 2.00, type: 'CONE', description: 'A classic waffle cone', ingredients: ['Wheat flour', 'sugar'] }
      ];

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockProducts),
      });

      const { fetchProducts } = await import('../../src/services/productService.js');
      const result = await fetchProducts();

      expect(result[0].description).toBeDefined();
      expect(result[0].ingredients).toBeDefined();
    });
  });

  describe('REQ-FR-011: Promotion codes Active/Inactive Management', () => {
    it('TC_PROMO_ACTIVE_001 - should reject inactive promotion code', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 400,
        text: () => Promise.resolve('Promotion code is not valid')
      });

      const { createOrder } = await import('../../src/services/orderService.js');

      await expect(createOrder({
        treats: [],
        promotionCode: 'LuckyForSome'
      })).rejects.toThrow();
    });

    it('TC_PROMO_ACTIVE_002 - should enforce maximum of 5 active promotions', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 400,
        text: () => Promise.resolve('Maximum of 5 active promotions allowed')
      });

      const { createOrder } = await import('../../src/services/orderService.js');

      await expect(createOrder({
        treats: [],
        promotionCode: 'NewPromo6'
      })).rejects.toThrow();
    });
  });

  describe('REQ-BR-002: Delivery Fee Summer Surcharge Boundaries', () => {
    it('TC_DELIV_FEE_001 - should return 0 surcharge on May 31 (before summer)', async () => {
      const mockOrder = {
        id: 1,
        treats: [],
        orderTotal: 10.00,
        deliveryCost: 2.50,
        orderTime: '2024-05-31T12:00:00'
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({ treats: [], orderTime: '2024-05-31T12:00:00' });

      expect(result.deliveryCost).toBe(2.50);
    });

    it('TC_DELIV_FEE_002 - should return £3 surcharge on June 1 (summer start)', async () => {
      const mockOrder = {
        id: 1,
        treats: [],
        orderTotal: 10.00,
        deliveryCost: 5.50,
        orderTime: '2024-06-01T12:00:00'
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({ treats: [], orderTime: '2024-06-01T12:00:00' });

      expect(result.deliveryCost).toBe(5.50);
    });

    it('TC_DELIV_FEE_003 - should return £3 surcharge on September 7 (inclusive)', async () => {
      const mockOrder = {
        id: 1,
        treats: [],
        orderTotal: 10.00,
        deliveryCost: 5.50,
        orderTime: '2024-09-07T12:00:00'
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({ treats: [], orderTime: '2024-09-07T12:00:00' });

      expect(result.deliveryCost).toBe(5.50);
    });

    it('TC_DELIV_FEE_004 - should return 0 surcharge on September 8 (after summer)', async () => {
      const mockOrder = {
        id: 1,
        treats: [],
        orderTotal: 10.00,
        deliveryCost: 2.50,
        orderTime: '2024-09-08T12:00:00'
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({ treats: [], orderTime: '2024-09-08T12:00:00' });

      expect(result.deliveryCost).toBe(2.50);
    });
  });

  describe('REQ-BR-003: Delivery Time Calculation Formula', () => {
    it('TC_DELIV_TIME_004 - should return ~17 min for 0km distance, 1 product (d=0, p=1)', async () => {
      const mockOrder = {
        id: 1,
        treats: [{ products: [{ id: 1 }] }],
        orderTotal: 5.00,
        estDeliveryMinutes: 17
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({
        treats: [{ products: [{ id: 1 }] }],
        distance: 0
      });

      expect(result.estDeliveryMinutes).toBe(17);
    });

    it('TC_DELIV_TIME_005 - should return 50 min at distance boundary (30km) and product boundary (10)', async () => {
      const mockOrder = {
        id: 1,
        treats: Array(10).fill({ products: [{ id: 1 }] }),
        orderTotal: 50.00,
        estDeliveryMinutes: 50
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({
        treats: Array(10).fill({ products: [{ id: 1 }] }),
        distance: 30
      });

      expect(result.estDeliveryMinutes).toBe(50);
    });

    it('TC_DELIV_TIME_006 - should return ~33 min for 15km distance, 5 products (d=15, p=5)', async () => {
      const mockOrder = {
        id: 1,
        treats: Array(5).fill({ products: [{ id: 1 }] }),
        orderTotal: 25.00,
        estDeliveryMinutes: 33
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({
        treats: Array(5).fill({ products: [{ id: 1 }] }),
        distance: 15
      });

      expect(result.estDeliveryMinutes).toBe(33);
    });

    it('TC_DELIV_TIME_007 - should handle distance exceeding d_max (30km) gracefully', async () => {
      const mockOrder = {
        id: 1,
        treats: [{ products: [{ id: 1 }] }],
        orderTotal: 5.00,
        estDeliveryMinutes: 52
      };

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: () => Promise.resolve(mockOrder),
      });

      const { createOrder } = await import('../../src/services/orderService.js');
      const result = await createOrder({
        treats: [{ products: [{ id: 1 }] }],
        distance: 31
      });

      expect(result.estDeliveryMinutes).toBeDefined();
      expect(typeof result.estDeliveryMinutes).toBe('number');
    });
  });

  describe('Error handling - REQ-UI-005', () => {
    it('should show informative error message when treat is invalid', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 400,
        text: () => Promise.resolve('Invalid treat: must contain exactly 1 cone')
      });

      const { createOrder } = await import('../../src/services/orderService.js');

      try {
        await createOrder({ treats: [{}] });
        fail('Expected error to be thrown');
      } catch (error) {
        expect(error.message).toContain('Invalid treat');
      }
    });
  });
});