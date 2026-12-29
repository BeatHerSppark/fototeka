import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-empty-cart',
  imports: [RouterLink],
  template: `
    <div class="panel py-14 text-center">
      <p class="text-lg font-semibold">Your cart is empty</p>
      <p class="mt-2 text-muted">Cameras are held for 15 minutes. If yours is gone from the cart, it may be back in the shop.</p>
      <a routerLink="/shop" class="btn-primary mt-6">Browse the shop</a>
    </div>
  `,
})
export class EmptyCartComponent {}
