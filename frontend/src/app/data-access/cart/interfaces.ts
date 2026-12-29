import { ArticleSummaryResponse } from '@fototeka/data-access/catalog';

export interface AddCartItemRequest {
  articleId: number;
  quantity: number;
  isUpsell: boolean;
}

export interface UpdateCartItemRequest {
  quantity: number;
}

export interface CartItemResponse {
  article: ArticleSummaryResponse;
  quantity: number;
  availableQuantity: number;
  isUpsell: boolean;
  discountPct: number;
  unitPrice: number;
  lineTotal: number;
  reservedUntil: string | null;
}

export interface CartResponse {
  items: CartItemResponse[];
  itemsTotal: number;
  shippingCost: number;
  total: number;
}
