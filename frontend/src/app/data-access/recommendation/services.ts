import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { RecommendationResponse, RecordDisplayRequest } from './interfaces';

@Injectable({ providedIn: 'root' })
export class RecommendationApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/recommendations';

  findByModel(model: string): Observable<RecommendationResponse[]> {
    return this.#http.get<RecommendationResponse[]>(this.#path, { params: { model } });
  }

  recordDisplay(request: RecordDisplayRequest): Observable<void> {
    return this.#http.post<void>(`${this.#path}/displays`, request);
  }
}
