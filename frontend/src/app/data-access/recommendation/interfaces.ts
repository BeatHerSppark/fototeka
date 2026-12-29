import { ArticleSummaryResponse } from '@fototeka/data-access/catalog';

export type RecommendationType = 'COMPATIBLE' | 'BOUGHT_TOGETHER';

export interface RecordDisplayRequest {
  recommendationIds: number[];
}

export interface RecommendationResponse {
  id: number;
  sourceModel: string;
  type: RecommendationType;
  accessory: ArticleSummaryResponse;
  discountPct: number;
  discountedPrice: number;
}
