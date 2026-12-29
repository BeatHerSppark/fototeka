import { Component, computed, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { CartStore } from '@fototeka/core/stores/cart.store';
import { CartApiService } from '@fototeka/data-access/cart';
import { RecommendationApiService, RecommendationResponse } from '@fototeka/data-access/recommendation';
import { CartSummaryComponent } from '@fototeka/shared/components/cart-summary/cart-summary.component';
import { CheckoutStepsComponent } from '@fototeka/shared/components/checkout-steps/checkout-steps.component';
import { PriceComponent } from '@fototeka/shared/components/price/price.component';
import { tap } from 'rxjs';

@Component({
  selector: 'app-recommendations-page',
  imports: [RouterLink, CartSummaryComponent, CheckoutStepsComponent, PriceComponent],
  templateUrl: './recommendations.page.html',
})
export class RecommendationsPage {
  readonly #cartApi = inject(CartApiService);
  readonly #recommendationApi = inject(RecommendationApiService);
  protected readonly cart = inject(CartStore);

  /** Loaded once: an accepted recommendation stays visible, marked as added. */
  protected readonly recommendations = rxResource({
    stream: () => this.#cartApi.findRecommendations().pipe(tap((shown) => this.#recordDisplay(shown))),
  });
  protected readonly hasAccepted = computed(() => this.cart.items().some((item) => item.isUpsell));

  protected add(recommendation: RecommendationResponse): void {
    this.cart.add(recommendation.accessory.id, true).subscribe();
  }

  #recordDisplay(shown: RecommendationResponse[]): void {
    if (shown.length === 0) return;
    this.#recommendationApi.recordDisplay({ recommendationIds: shown.map((recommendation) => recommendation.id) }).subscribe();
  }
}
