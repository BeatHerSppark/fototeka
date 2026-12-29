import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ArticleResponse } from '@fototeka/data-access/catalog';
import { PageResponse } from '@fototeka/data-access/common';
import { OrderResponse } from '@fototeka/data-access/order';
import { Observable } from 'rxjs';
import {
  PublishDeviceRequest,
  RecommendationRuleResponse,
  ReportsResponse,
  UpdatePriceRequest,
  UpdateRecommendationRequest,
  UpdateShipmentRequest,
} from './interfaces';

@Injectable({ providedIn: 'root' })
export class AdminCatalogApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/admin/articles';

  publishDevice(request: PublishDeviceRequest): Observable<ArticleResponse> {
    return this.#http.post<ArticleResponse>(this.#path, request);
  }

  updatePrice(id: number, request: UpdatePriceRequest): Observable<ArticleResponse> {
    return this.#http.put<ArticleResponse>(`${this.#path}/${id}/price`, request);
  }
}

@Injectable({ providedIn: 'root' })
export class AdminOrderApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/admin/orders';

  findPage(page: number): Observable<PageResponse<OrderResponse>> {
    return this.#http.get<PageResponse<OrderResponse>>(this.#path, { params: { page } });
  }

  updateShipment(id: number, request: UpdateShipmentRequest): Observable<OrderResponse> {
    return this.#http.put<OrderResponse>(`${this.#path}/${id}/shipment`, request);
  }
}

@Injectable({ providedIn: 'root' })
export class AdminRecommendationApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/admin/recommendations';

  findAll(): Observable<RecommendationRuleResponse[]> {
    return this.#http.get<RecommendationRuleResponse[]>(this.#path);
  }

  update(id: number, request: UpdateRecommendationRequest): Observable<RecommendationRuleResponse> {
    return this.#http.put<RecommendationRuleResponse>(`${this.#path}/${id}`, request);
  }

  compute(): Observable<RecommendationRuleResponse[]> {
    return this.#http.post<RecommendationRuleResponse[]>(`${this.#path}/compute`, {});
  }
}

@Injectable({ providedIn: 'root' })
export class AdminReportApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/admin/reports';

  find(): Observable<ReportsResponse> {
    return this.#http.get<ReportsResponse>(this.#path);
  }
}
