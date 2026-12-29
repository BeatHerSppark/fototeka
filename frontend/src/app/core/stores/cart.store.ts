import { computed, inject } from '@angular/core';
import { CartApiService, CartResponse } from '@fototeka/data-access/cart';
import { patchState, signalStore, withComputed, withMethods, withState } from '@ngrx/signals';
import { finalize, Observable, tap } from 'rxjs';

interface CartState extends CartResponse {
  isLoaded: boolean;
  isBusy: boolean;
}

const EMPTY_CART: CartState = { items: [], itemsTotal: 0, shippingCost: 0, total: 0, isLoaded: false, isBusy: false };

export const CartStore = signalStore(
  { providedIn: 'root' },
  withState(EMPTY_CART),
  withComputed(({ items }) => ({
    count: computed(() => items().reduce((sum, item) => sum + item.quantity, 0)),
    isEmpty: computed(() => items().length === 0),
    hasDevice: computed(() => items().some((item) => item.article.type === 'DEVICE')),
    savings: computed(() =>
      items().reduce((sum, { article, unitPrice, quantity }) => sum + (article.price - unitPrice) * quantity, 0),
    ),
  })),
  withMethods((store, api = inject(CartApiService)) => {
    /** The server's answer always replaces the whole cart, so prices never drift. */
    const sync = (request: Observable<CartResponse>) => {
      patchState(store, { isBusy: true });
      return request.pipe(
        tap((cart) => patchState(store, { ...cart, isLoaded: true })),
        finalize(() => patchState(store, { isBusy: false })),
      );
    };
    return {
      load: () => sync(api.find()),
      merge: () => sync(api.merge()),
      add: (articleId: number, isUpsell = false) => sync(api.addItem({ articleId, quantity: 1, isUpsell })),
      updateQuantity: (articleId: number, quantity: number) => sync(api.updateItem(articleId, { quantity })),
      remove: (articleId: number) => sync(api.removeItem(articleId)),
      contains: (articleId: number) => store.items().some((item) => item.article.id === articleId),
    };
  }),
);
