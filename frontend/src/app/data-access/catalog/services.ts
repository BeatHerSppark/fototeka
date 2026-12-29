import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { PageResponse, toParams } from '@fototeka/data-access/common';
import { Observable } from 'rxjs';
import { ArticleResponse, ArticleSearchParams, ArticleSummaryResponse, CatalogFiltersResponse } from './interfaces';

@Injectable({ providedIn: 'root' })
export class CatalogApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/catalog';

  search(params: ArticleSearchParams): Observable<PageResponse<ArticleSummaryResponse>> {
    return this.#http.get<PageResponse<ArticleSummaryResponse>>(`${this.#path}/articles`, {
      params: toParams({ ...params }),
    });
  }

  findBySeoUrl(seoUrl: string): Observable<ArticleResponse> {
    return this.#http.get<ArticleResponse>(`${this.#path}/articles/${seoUrl}`);
  }

  findFilters(): Observable<CatalogFiltersResponse> {
    return this.#http.get<CatalogFiltersResponse>(`${this.#path}/filters`);
  }
}
