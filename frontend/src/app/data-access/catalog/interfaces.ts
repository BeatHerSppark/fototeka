export type ArticleType = 'DEVICE' | 'ACCESSORY';
export type ArticleStatus = 'IN_STOCK' | 'RESERVED' | 'SOLD';
export type ConditionGrade = 'MINT' | 'VERY_GOOD' | 'GOOD' | 'DAMAGED' | 'VISIBLY_DAMAGED';
export type ArticleSort = 'NEWEST' | 'PRICE_ASC' | 'PRICE_DESC' | 'NAME';

export interface ArticleSearchParams {
  category?: string;
  brand?: string;
  condition?: string;
  minPrice?: string;
  maxPrice?: string;
  search?: string;
  sort?: string;
  page?: number;
}

export interface ArticleSummaryResponse {
  id: number;
  title: string;
  brand: string;
  type: ArticleType;
  status: ArticleStatus;
  conditionGrade: ConditionGrade | null;
  price: number;
  salePrice: number | null;
  seoUrl: string;
  imageUrl: string | null;
}

export interface CategoryResponse {
  name: string;
  slug: string;
}

export interface ArticleResponse {
  id: number;
  title: string;
  brand: string;
  model: string;
  category: CategoryResponse;
  description: string;
  type: ArticleType;
  status: ArticleStatus;
  conditionGrade: ConditionGrade | null;
  damageNotes: string | null;
  price: number;
  salePrice: number | null;
  quantity: number;
  warrantyDays: number;
  seoUrl: string;
  imageUrls: string[];
}

export interface CatalogFiltersResponse {
  categories: CategoryResponse[];
  brands: string[];
}
