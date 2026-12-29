import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { RecommendationResponse } from '@fototeka/data-access/recommendation';
import { Observable } from 'rxjs';
import { AddCartItemRequest, CartResponse, UpdateCartItemRequest } from './interfaces';

@Injectable({ providedIn: 'root' })
export class CartApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/cart';

  find(): Observable<CartResponse> {
    return this.#http.get<CartResponse>(this.#path);
  }

  addItem(request: AddCartItemRequest): Observable<CartResponse> {
    return this.#http.post<CartResponse>(`${this.#path}/items`, request);
  }

  updateItem(articleId: number, request: UpdateCartItemRequest): Observable<CartResponse> {
    return this.#http.put<CartResponse>(`${this.#path}/items/${articleId}`, request);
  }

  removeItem(articleId: number): Observable<CartResponse> {
    return this.#http.delete<CartResponse>(`${this.#path}/items/${articleId}`);
  }

  merge(): Observable<CartResponse> {
    return this.#http.post<CartResponse>(`${this.#path}/merge`, {});
  }

  findRecommendations(): Observable<RecommendationResponse[]> {
    return this.#http.get<RecommendationResponse[]>(`${this.#path}/recommendations`);
  }
}
