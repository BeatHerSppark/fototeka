import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { AdminOrderApiService } from '@fototeka/data-access/admin';
import { ShipmentStatus } from '@fototeka/data-access/order';
import { MkdPipe } from '@fototeka/shared/pipes/mkd.pipe';
import { StoreDatePipe } from '@fototeka/shared/pipes/store-date.pipe';
import { ORDER_STATUS_LABELS, PAYMENT_METHOD_LABELS, PAYMENT_STATUS_LABELS, SHIPMENT_STATUS_LABELS } from '@fototeka/shared/utils/labels';

@Component({
  selector: 'app-admin-orders-page',
  imports: [MkdPipe, StoreDatePipe],
  templateUrl: './admin-orders.page.html',
})
export class AdminOrdersPage {
  readonly #orderApi = inject(AdminOrderApiService);

  protected readonly orderStatuses = ORDER_STATUS_LABELS;
  protected readonly shipmentStatuses = SHIPMENT_STATUS_LABELS;
  protected readonly paymentMethods = PAYMENT_METHOD_LABELS;
  protected readonly paymentStatuses = PAYMENT_STATUS_LABELS;
  protected readonly actions: Record<ShipmentStatus, string> = {
    CREATED: '',
    PACKED: 'Mark as packed',
    SHIPPED: 'Hand to courier',
    DELIVERED: 'Mark as delivered',
    FAILED: 'Delivery failed',
    RETURNED: 'Return to stock',
    CANCELLED: 'Cancel order',
  };

  protected readonly page = signal(0);
  protected readonly orders = rxResource({
    params: () => this.page(),
    stream: ({ params }) => this.#orderApi.findPage(params),
  });

  protected move(orderId: number, status: ShipmentStatus): void {
    this.#orderApi.updateShipment(orderId, { status }).subscribe({
      next: (updated) =>
        this.orders.update((page) => page && { ...page, items: page.items.map((order) => (order.id === orderId ? updated : order)) }),
      error: () => this.orders.reload(),
    });
  }
}
