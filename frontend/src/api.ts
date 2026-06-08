import type { AuthResponse, Dashboard, Order, PaymentMethod, Product, User } from './types';

const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api';

async function request<T>(path: string, options: RequestInit = {}, token?: string): Promise<T> {
  const headers = new Headers(options.headers);
  headers.set('Content-Type', 'application/json');
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers
  });

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    throw new Error(data?.message ?? 'Request failed');
  }
  return data as T;
}

export const api = {
  login(username: string, password: string) {
    return request<AuthResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    });
  },
  register(username: string, password: string, name: string, hasShippingSubscription: boolean) {
    return request<AuthResponse>('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ username, password, name, hasShippingSubscription })
    });
  },
  me(token: string) {
    return request<User>('/users/me', {}, token);
  },
  products() {
    return request<Product[]>('/products');
  },
  recommendations(productId: string) {
    return request<Product[]>(`/products/${productId}/recommendations`);
  },
  buyNow(token: string, productId: string, paymentMethod: PaymentMethod) {
    return request<Order>('/orders/buy-now', {
      method: 'POST',
      body: JSON.stringify({ productId, paymentMethod })
    }, token);
  },
  dashboard(token: string) {
    return request<Dashboard>('/admin/dashboard', {}, token);
  },
  fraudOrders(token: string) {
    return request<Order[]>('/admin/orders/fraud', {}, token);
  },
  approveOrder(token: string, orderId: string) {
    return request<Order>(`/admin/orders/${orderId}/approve`, { method: 'PATCH' }, token);
  },
  cancelOrder(token: string, orderId: string) {
    return request<Order>(`/admin/orders/${orderId}/cancel`, { method: 'PATCH' }, token);
  }
};
