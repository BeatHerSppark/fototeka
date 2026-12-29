import { Component, inject, input, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';
import { CartStore } from '@fototeka/core/stores/cart.store';
import { PaymentApiService, PaymentResponse } from '@fototeka/data-access/payment';
import { MkdPipe } from '@fototeka/shared/pipes/mkd.pipe';
import { finalize } from 'rxjs';

/** Stands in for the bank's payment page. It asks for the outcome instead of card details. */
@Component({
  selector: 'app-card-payment-page',
  imports: [RouterLink, MkdPipe],
  templateUrl: './card-payment.page.html',
})
export class CardPaymentPage {
  readonly #paymentApi = inject(PaymentApiService);
  readonly #router = inject(Router);
  readonly #cart = inject(CartStore);

  readonly reference = input.required<string>();

  protected readonly isSubmitting = signal(false);
  protected readonly payment = rxResource({
    params: () => this.reference(),
    stream: ({ params }) => this.#paymentApi.findByReference(params),
  });

  protected complete(approved: boolean): void {
    this.isSubmitting.set(true);
    this.#paymentApi
      .complete(this.reference(), { approved })
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe((payment) => this.#showResult(payment));
  }

  protected retry(): void {
    this.isSubmitting.set(true);
    this.#paymentApi
      .retry(this.reference())
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe((payment) => this.#router.navigate(['/checkout/card', payment.reference], { replaceUrl: true }));
  }

  #showResult(payment: PaymentResponse): void {
    this.payment.set(payment);
    if (payment.status !== 'PAID') return;
    this.#cart.load().subscribe();
    this.#router.navigate(['/order', payment.orderId], { replaceUrl: true });
  }
}
