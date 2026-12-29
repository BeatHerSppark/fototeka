import { inject } from '@angular/core';
import { BrowserStorageService } from '@fototeka/core/services/browser-storage.service';
import { CheckoutRequest, OrderResponse } from '@fototeka/data-access/order';
import { patchState, signalStore, withMethods, withState } from '@ngrx/signals';

export type DeliveryDetails = Omit<CheckoutRequest, 'paymentMethod' | 'expectedTotal'>;

interface CheckoutState {
  delivery: DeliveryDetails | null;
  /** The e-mail proves to the server that a guest's order is theirs. */
  guestOrders: Record<number, string>;
}

const STORAGE_KEY = 'fototeka.checkout';

/** What the customer entered on the way to the order. Kept until the tab is closed. */
export const CheckoutStore = signalStore(
  { providedIn: 'root' },
  withState<CheckoutState>(
    () => inject(BrowserStorageService).read<CheckoutState>(STORAGE_KEY, 'session') ?? { delivery: null, guestOrders: {} },
  ),
  withMethods((store, storage = inject(BrowserStorageService)) => {
    const save = (change: Partial<CheckoutState>) => {
      patchState(store, change);
      storage.write(STORAGE_KEY, { delivery: store.delivery(), guestOrders: store.guestOrders() }, 'session');
    };
    return {
      setDelivery: (delivery: DeliveryDetails) => save({ delivery }),
      rememberOrder: (order: OrderResponse) =>
        save({ guestOrders: { ...store.guestOrders(), [order.id]: order.customerEmail } }),
    };
  }),
);
