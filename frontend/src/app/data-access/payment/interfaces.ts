export type PaymentMethod = 'CARD' | 'COD';
export type PaymentStatus = 'PENDING' | 'PAID' | 'FAILED' | 'REFUNDED';

export interface CompletePaymentRequest {
  approved: boolean;
}

export interface PaymentResponse {
  reference: string;
  orderId: number;
  amount: number;
  status: PaymentStatus;
}
