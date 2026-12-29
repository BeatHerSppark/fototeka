import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { CompletePaymentRequest, PaymentResponse } from './interfaces';

@Injectable({ providedIn: 'root' })
export class PaymentApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/payments';

  findByReference(reference: string): Observable<PaymentResponse> {
    return this.#http.get<PaymentResponse>(`${this.#path}/${reference}`);
  }

  complete(reference: string, request: CompletePaymentRequest): Observable<PaymentResponse> {
    return this.#http.post<PaymentResponse>(`${this.#path}/${reference}/complete`, request);
  }

  retry(reference: string): Observable<PaymentResponse> {
    return this.#http.post<PaymentResponse>(`${this.#path}/${reference}/retry`, {});
  }
}
