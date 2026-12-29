import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AddressResponse, CheckoutRequest, OrderLookupRequest, OrderResponse } from './interfaces';

@Injectable({ providedIn: 'root' })
export class OrderApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/orders';

  checkout(request: CheckoutRequest): Observable<OrderResponse> {
    return this.#http.post<OrderResponse>(this.#path, request);
  }

  lookup(request: OrderLookupRequest): Observable<OrderResponse> {
    return this.#http.post<OrderResponse>(`${this.#path}/lookup`, request);
  }

  findMine(): Observable<OrderResponse[]> {
    return this.#http.get<OrderResponse[]>(this.#path);
  }

  findById(id: number): Observable<OrderResponse> {
    return this.#http.get<OrderResponse>(`${this.#path}/${id}`);
  }

  findLastAddress(): Observable<AddressResponse | null> {
    return this.#http.get<AddressResponse | null>(`${this.#path}/last-address`);
  }
}
