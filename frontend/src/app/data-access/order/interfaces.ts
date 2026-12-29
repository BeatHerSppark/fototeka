import { PaymentMethod, PaymentStatus } from '@fototeka/data-access/payment';

export type OrderStatus = 'NEW' | 'CONFIRMED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED' | 'RETURNED';
export type ShipmentStatus = 'CREATED' | 'PACKED' | 'SHIPPED' | 'DELIVERED' | 'FAILED' | 'RETURNED' | 'CANCELLED';

export interface CheckoutRequest {
  customerName: string;
  customerEmail: string;
  phone: string;
  address: string;
  city: string;
  postalCode: string;
  paymentMethod: PaymentMethod;
  expectedTotal: number;
}

export interface OrderLookupRequest {
  orderId: number;
  email: string;
}

export interface OrderItemResponse {
  title: string;
  imageUrl: string | null;
  quantity: number;
  unitPrice: number;
  isUpsell: boolean;
}

export interface OrderPaymentResponse {
  method: PaymentMethod;
  status: PaymentStatus;
  reference: string | null;
  invoiceNo: string | null;
}

export interface ShipmentResponse {
  status: ShipmentStatus;
  nextStatuses: ShipmentStatus[];
  phone: string;
  address: string;
  city: string;
  postalCode: string;
  waybillNo: string | null;
  expectedShipDate: string;
  expectedDeliveryDate: string;
  shippedAt: string | null;
  deliveredAt: string | null;
}

export interface OrderResponse {
  id: number;
  status: OrderStatus;
  customerName: string;
  customerEmail: string;
  items: OrderItemResponse[];
  itemsTotal: number;
  shippingCost: number;
  total: number;
  createdAt: string;
  payment: OrderPaymentResponse | null;
  shipment: ShipmentResponse;
}

export interface AddressResponse {
  phone: string;
  address: string;
  city: string;
  postalCode: string;
}
