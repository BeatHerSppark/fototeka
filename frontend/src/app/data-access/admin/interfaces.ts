import { ConditionGrade } from '@fototeka/data-access/catalog';
import { ShipmentStatus } from '@fototeka/data-access/order';
import { RecommendationType } from '@fototeka/data-access/recommendation';

export interface PublishDeviceRequest {
  categorySlug: string;
  brand: string;
  model: string;
  description: string;
  conditionGrade: ConditionGrade;
  damageNotes: string | null;
  price: number;
  salePrice: number | null;
  receivedAt: string | null;
  imageUrls: string[];
}

export interface UpdatePriceRequest {
  price: number;
  salePrice: number | null;
}

export interface UpdateShipmentRequest {
  status: ShipmentStatus;
}

export interface UpdateRecommendationRequest {
  discountPct: number;
  active: boolean;
}

export interface RecommendationRuleResponse {
  id: number;
  sourceModel: string;
  accessory: string;
  type: RecommendationType;
  score: number;
  discountPct: number;
  displayCount: number;
  addCount: number;
  active: boolean;
}

export interface MonthlySales {
  month: string;
  orders: number;
  revenue: number;
  averageOrderValue: number;
  ordersWithRecommendation: number;
  recommendationRevenue: number;
}

export interface Punctuality {
  onTime: number;
  total: number;
}

export interface RecommendationPerformance {
  sourceModel: string;
  accessory: string;
  displayCount: number;
  addCount: number;
}

export interface AccessoryStock {
  title: string;
  quantity: number;
  soldLast30Days: number;
}

export interface ReportsResponse {
  monthlySales: MonthlySales[];
  publishedWithin24Hours: Punctuality;
  sameDayShipping: Punctuality;
  recommendations: RecommendationPerformance[];
  accessoryStock: AccessoryStock[];
}
