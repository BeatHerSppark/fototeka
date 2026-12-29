import { ConditionGrade } from '@fototeka/data-access/catalog';
import { OrderStatus, ShipmentStatus } from '@fototeka/data-access/order';
import { PaymentMethod, PaymentStatus } from '@fototeka/data-access/payment';

export const CONDITION_LABELS: Record<ConditionGrade, string> = {
  MINT: 'Like new',
  VERY_GOOD: 'Very good',
  GOOD: 'Good',
  DAMAGED: 'Damaged',
  VISIBLY_DAMAGED: 'Visibly damaged',
};

export const ORDER_STATUS_LABELS: Record<OrderStatus, string> = {
  NEW: 'Waiting for payment',
  CONFIRMED: 'Confirmed',
  SHIPPED: 'Shipped',
  DELIVERED: 'Delivered',
  CANCELLED: 'Cancelled',
  RETURNED: 'Returned',
};

export const SHIPMENT_STATUS_LABELS: Record<ShipmentStatus, string> = {
  CREATED: 'Order received',
  PACKED: 'Packed',
  SHIPPED: 'Shipped',
  DELIVERED: 'Delivered',
  FAILED: 'Delivery failed',
  RETURNED: 'Returned',
  CANCELLED: 'Cancelled',
};

export const PAYMENT_METHOD_LABELS: Record<PaymentMethod, string> = { CARD: 'Card', COD: 'Cash on delivery' };

export const PAYMENT_STATUS_LABELS: Record<PaymentStatus, string> = {
  PENDING: 'Not paid yet',
  PAID: 'Paid',
  FAILED: 'Failed',
  REFUNDED: 'Refunded',
};
