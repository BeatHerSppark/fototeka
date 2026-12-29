import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { ToastService } from '@fototeka/core/services/toast.service';
import { AdminCatalogApiService } from '@fototeka/data-access/admin';
import { ArticleSummaryResponse, CatalogApiService } from '@fototeka/data-access/catalog';

@Component({
  selector: 'app-admin-products-page',
  imports: [RouterLink],
  templateUrl: './admin-products.page.html',
})
export class AdminProductsPage {
  readonly #catalogApi = inject(CatalogApiService);
  readonly #adminApi = inject(AdminCatalogApiService);
  readonly #toast = inject(ToastService);

  protected readonly page = signal(0);
  protected readonly products = rxResource({
    params: () => ({ page: this.page(), sort: 'NEWEST' }),
    stream: ({ params }) => this.#catalogApi.search(params),
  });

  protected savePrice(article: ArticleSummaryResponse, price: string, salePrice: string): void {
    this.#adminApi
      .updatePrice(article.id, { price: Number(price), salePrice: salePrice ? Number(salePrice) : null })
      .subscribe(() => this.#toast.info(`${article.title}: price saved.`));
  }
}
