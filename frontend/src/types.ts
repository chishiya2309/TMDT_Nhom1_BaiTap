export type Role = 'BUYER' | 'ADMIN';
export type StoreType = 'FREEMIUM' | 'PREMIUM';
export type ProductOrigin = 'DOMESTIC' | 'INTERNATIONAL';
export type PaymentMethod = 'COD' | 'CARD' | 'BNPL';
export type OrderStatus = 'PENDING_REVIEW' | 'APPROVED' | 'CANCELLED';

export interface User {
  id: string;
  username: string;
  name: string;
  accountAgeDays: number;
  bnplLimit: number;
  hasShippingSubscription: boolean;
  role: Role;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface Product {
  id: string;
  name: string;
  price: number;
  sellerId: string;
  sellerName: string;
  storeType: StoreType;
  origin: ProductOrigin;
  category: string;
  imageUrl: string;
}

export interface Order {
  id: string;
  buyerId: string;
  buyerName: string;
  sellerId: string;
  sellerName: string;
  productId: string;
  productName: string;
  originalPrice: number;
  importTax: number;
  commissionFee: number;
  bnplFee: number;
  shippingFee: number;
  totalAmount: number;
  paymentMethod: PaymentMethod;
  deliveryDays: number;
  isFraud: boolean;
  status: OrderStatus;
  createdAt: string;
}

export interface Dashboard {
  totalCommission: number;
  totalBnplFees: number;
  fraudOrderCount: number;
}
