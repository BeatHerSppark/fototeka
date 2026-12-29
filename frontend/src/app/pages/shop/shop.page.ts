import { Component, computed, inject, input } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { CatalogApiService } from '@fototeka/data-access/catalog';
import { ProductCardComponent } from '@fototeka/shared/components/product-card/product-card.component';
import { ProductGridSkeletonComponent } from '@fototeka/shared/components/product-grid-skeleton/product-grid-skeleton.component';
import { CONDITION_LABELS } from '@fototeka/shared/utils/labels';

/** All filters live in the URL, so a search can be shared and the back button works. */
@Component({
  selector: 'app-shop-page',
  imports: [ProductCardComponent, ProductGridSkeletonComponent],
  templateUrl: './shop.page.html',
})
export class ShopPage {
  readonly #catalogApi = inject(CatalogApiService);
  readonly #router = inject(Router);

  readonly category = input<string>();
  readonly brand = input<string>();
  readonly condition = input<string>();
  readonly maxPrice = input<string>();
  readonly search = input<string>();
  readonly sort = input<string>();
  readonly page = input<string>();

  protected readonly conditions = Object.entries(CONDITION_LABELS);
  protected readonly priceLimits = [3000, 5000, 8000, 12000];
  protected readonly sortOptions = [
    { value: 'NEWEST', label: 'Newest' },
    { value: 'PRICE_ASC', label: 'Price, low to high' },
    { value: 'PRICE_DESC', label: 'Price, high to low' },
    { value: 'NAME', label: 'Name' },
  ];

  protected readonly filters = rxResource({ stream: () => this.#catalogApi.findFilters() });
  protected readonly results = rxResource({
    params: () => ({
      category: this.category(),
      brand: this.brand(),
      condition: this.condition(),
      maxPrice: this.maxPrice(),
      search: this.search(),
      sort: this.sort(),
      page: Number(this.page() ?? 1) - 1,
    }),
    stream: ({ params }) => this.#catalogApi.search(params),
  });

  protected readonly title = computed(() => {
    if (this.search()) return `Results for “${this.search()}”`;
    const categories = this.filters.hasValue() ? this.filters.value().categories : [];
    return categories.find((category) => category.slug === this.category())?.name ?? 'Everything';
  });
  protected readonly hasFilters = computed(() =>
    [this.category(), this.brand(), this.condition(), this.maxPrice(), this.search()].some(Boolean),
  );

  /** A changed filter starts again from the first page. */
  protected setFilter(name: string, value: string): void {
    this.#navigate({ [name]: value || null, page: null });
  }

  protected goToPage(page: number): void {
    this.#navigate({ page: page + 1 });
  }

  protected clearFilters(): void {
    this.#router.navigate(['/shop']);
  }

  #navigate(queryParams: Record<string, string | number | null>): void {
    this.#router.navigate(['/shop'], { queryParams, queryParamsHandling: 'merge' });
  }
}
