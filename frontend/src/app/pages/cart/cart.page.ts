import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CartStore } from '@fototeka/core/stores/cart.store';
import { CartSummaryComponent } from '@fototeka/shared/components/cart-summary/cart-summary.component';
import { CheckoutStepsComponent } from '@fototeka/shared/components/checkout-steps/checkout-steps.component';
import { EmptyCartComponent } from '@fototeka/shared/components/empty-cart/empty-cart.component';
import { PriceComponent } from '@fototeka/shared/components/price/price.component';
import { ReservationTimerComponent } from '@fototeka/shared/components/reservation-timer/reservation-timer.component';
import { CONDITION_LABELS } from '@fototeka/shared/utils/labels';

@Component({
  selector: 'app-cart-page',
  imports: [RouterLink, CartSummaryComponent, CheckoutStepsComponent, EmptyCartComponent, PriceComponent, ReservationTimerComponent],
  templateUrl: './cart.page.html',
})
export class CartPage {
  protected readonly cart = inject(CartStore);
  protected readonly conditionLabels = CONDITION_LABELS;

  protected updateQuantity(articleId: number, quantity: number): void {
    this.cart.updateQuantity(articleId, quantity).subscribe();
  }

  protected remove(articleId: number): void {
    this.cart.remove(articleId).subscribe();
  }

  protected reload(): void {
    this.cart.load().subscribe();
  }
}
