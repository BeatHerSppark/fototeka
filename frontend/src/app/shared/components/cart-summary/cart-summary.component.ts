import { Component, inject } from '@angular/core';
import { CartStore } from '@fototeka/core/stores/cart.store';
import { MkdPipe } from '@fototeka/shared/pipes/mkd.pipe';

/** Totals of the current cart. The action button goes inside. */
@Component({
  selector: 'app-cart-summary',
  imports: [MkdPipe],
  templateUrl: './cart-summary.component.html',
})
export class CartSummaryComponent {
  protected readonly cart = inject(CartStore);
}
