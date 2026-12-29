import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { CartStore } from '@fototeka/core/stores/cart.store';
import { CheckoutStore, DeliveryDetails } from '@fototeka/core/stores/checkout.store';
import { OrderApiService } from '@fototeka/data-access/order';
import { PaymentMethod } from '@fototeka/data-access/payment';
import { CartSummaryComponent } from '@fototeka/shared/components/cart-summary/cart-summary.component';
import { CheckoutStepsComponent } from '@fototeka/shared/components/checkout-steps/checkout-steps.component';
import { EmptyCartComponent } from '@fototeka/shared/components/empty-cart/empty-cart.component';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-payment-page',
  imports: [RouterLink, CartSummaryComponent, CheckoutStepsComponent, EmptyCartComponent],
  templateUrl: './payment.page.html',
})
export class PaymentPage {
  readonly #orderApi = inject(OrderApiService);
  readonly #router = inject(Router);
  readonly #checkout = inject(CheckoutStore);
  protected readonly cart = inject(CartStore);
  protected readonly delivery = this.#checkout.delivery;

  protected readonly method = signal<PaymentMethod>('CARD');
  protected readonly isSubmitting = signal(false);
  protected readonly methods: { value: PaymentMethod; title: string; description: string }[] = [
    { value: 'CARD', title: 'Card', description: 'You continue to the bank’s page. In this demo the bank is simulated.' },
    { value: 'COD', title: 'Cash on delivery', description: 'You pay the courier when the parcel arrives.' },
  ];

  protected placeOrder(delivery: DeliveryDetails): void {
    this.isSubmitting.set(true);
    this.#orderApi
      .checkout({ ...delivery, paymentMethod: this.method(), expectedTotal: this.cart.total() })
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: (order) => {
          this.#checkout.rememberOrder(order);
          this.cart.load().subscribe();
          const reference = order.payment?.method === 'CARD' ? order.payment.reference : null;
          this.#router.navigate(reference ? ['/checkout/card', reference] : ['/order', order.id]);
        },
        // The cart may have changed, so show what is in it now.
        error: () => this.cart.load().subscribe(),
      });
  }
}
