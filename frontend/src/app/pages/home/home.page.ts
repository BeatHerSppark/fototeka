import { Component, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { BrowserStorageService } from '@fototeka/core/services/browser-storage.service';
import { CatalogApiService } from '@fototeka/data-access/catalog';
import { ProductCardComponent } from '@fototeka/shared/components/product-card/product-card.component';
import { ProductGridSkeletonComponent } from '@fototeka/shared/components/product-grid-skeleton/product-grid-skeleton.component';

@Component({
  selector: 'app-home-page',
  imports: [RouterLink, ProductCardComponent, ProductGridSkeletonComponent],
  templateUrl: './home.page.html',
})
export class HomePage {
  readonly #catalogApi = inject(CatalogApiService);
  readonly #isBrowser = inject(BrowserStorageService).isBrowser;

  /** Not loaded at build time: the prerendered page must not freeze the stock. */
  protected readonly newest = rxResource({
    params: () => (this.#isBrowser ? { sort: 'NEWEST' } : undefined),
    stream: ({ params }) => this.#catalogApi.search(params),
  });

  protected readonly categories = [
    { name: 'Digital cameras', slug: 'digital-cameras', image: '/images/products/616-1.jpg' },
    { name: 'Film cameras', slug: 'film-cameras', image: '/images/products/528-1.jpg' },
    { name: 'Camcorders', slug: 'camcorders', image: '/images/products/312-1.jpg' },
  ];
}
