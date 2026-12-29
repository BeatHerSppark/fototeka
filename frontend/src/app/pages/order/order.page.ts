import { Component, computed, inject, input, numberAttribute } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { AuthStore } from '@fototeka/core/stores/auth.store';
import { CheckoutStore } from '@fototeka/core/stores/checkout.store';
import { OrderApiService, ShipmentStatus } from '@fototeka/data-access/order';
import { MkdPipe } from '@fototeka/shared/pipes/mkd.pipe';
import { StoreDatePipe } from '@fototeka/shared/pipes/store-date.pipe';
import { PAYMENT_METHOD_LABELS, PAYMENT_STATUS_LABELS, SHIPMENT_STATUS_LABELS } from '@fototeka/shared/utils/labels';

const USUAL_STEPS: ShipmentStatus[] = ['CREATED', 'PACKED', 'SHIPPED', 'DELIVERED'];

/** The confirmation after checkout, and the tracking page later. */
@Component({
  selector: 'app-order-page',
  imports: [RouterLink, MkdPipe, StoreDatePipe],
  templateUrl: './order.page.html',
})
export class OrderPage {
  readonly #orderApi = inject(OrderApiService);
  readonly #checkout = inject(CheckoutStore);
  readonly #auth = inject(AuthStore);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly paymentMethods = PAYMENT_METHOD_LABELS;
  protected readonly paymentStatuses = PAYMENT_STATUS_LABELS;

  protected readonly order = rxResource({
    params: () => ({ orderId: this.id(), email: this.#checkout.guestOrders()[this.id()] }),
    stream: ({ params }) =>
      params.email || !this.#auth.isSignedIn()
        ? this.#orderApi.lookup({ orderId: params.orderId, email: params.email ?? '-' })
        : this.#orderApi.findById(params.orderId),
  });

  protected readonly steps = computed(() => {
    if (!this.order.hasValue()) return [];
    const status = this.order.value().shipment.status;
    const reached = USUAL_STEPS.indexOf(status);
    // Failed, returned and cancelled shipments leave the usual path.
    if (reached < 0) return [{ label: SHIPMENT_STATUS_LABELS[status], isDone: true }];
    return USUAL_STEPS.map((step, index) => ({ label: SHIPMENT_STATUS_LABELS[step], isDone: index <= reached }));
  });
}
