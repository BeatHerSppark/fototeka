import { Component, computed, effect, inject, input, linkedSignal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Title } from '@angular/platform-browser';
import { Router, RouterLink } from '@angular/router';
import { CartStore } from '@fototeka/core/stores/cart.store';
import { CatalogApiService } from '@fototeka/data-access/catalog';
import { RecommendationApiService } from '@fototeka/data-access/recommendation';
import { PriceComponent } from '@fototeka/shared/components/price/price.component';
import { CONDITION_LABELS } from '@fototeka/shared/utils/labels';
import { of } from 'rxjs';

@Component({
  selector: 'app-product-page',
  imports: [RouterLink, PriceComponent],
  templateUrl: './product.page.html',
})
export class ProductPage {
  readonly #catalogApi = inject(CatalogApiService);
  readonly #recommendationApi = inject(RecommendationApiService);
  readonly #router = inject(Router);
  protected readonly cart = inject(CartStore);

  readonly seoUrl = input.required<string>();

  protected readonly article = rxResource({
    params: () => this.seoUrl(),
    stream: ({ params }) => this.#catalogApi.findBySeoUrl(params),
  });
  protected readonly recommendations = rxResource({
    params: () => (this.article.hasValue() ? this.article.value() : undefined),
    stream: ({ params }) => (params.type === 'DEVICE' ? this.#recommendationApi.findByModel(params.model) : of([])),
  });

  protected readonly selectedImage = linkedSignal(() => (this.article.hasValue() ? this.article.value().imageUrls[0] : undefined));
  protected readonly condition = computed(() => {
    const grade = this.article.hasValue() ? this.article.value().conditionGrade : null;
    return grade ? CONDITION_LABELS[grade] : null;
  });
  protected readonly isInCart = computed(() => this.article.hasValue() && this.cart.contains(this.article.value().id));

  constructor() {
    const title = inject(Title);
    effect(() => {
      if (this.article.hasValue()) title.setTitle(`${this.article.value().title} | Fototeka`);
    });
  }

  protected addToCart(articleId: number): void {
    this.cart.add(articleId).subscribe({
      next: () => this.#router.navigateByUrl('/cart'),
      // Somebody was faster: show the current state.
      error: () => this.article.reload(),
    });
  }
}
