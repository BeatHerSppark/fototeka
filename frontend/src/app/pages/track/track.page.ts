import { Component, inject, input, OnInit } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { CheckoutStore } from '@fototeka/core/stores/checkout.store';
import { OrderApiService } from '@fototeka/data-access/order';

@Component({
  selector: 'app-track-page',
  imports: [ReactiveFormsModule],
  template: `
    <div class="page max-w-xl!">
      <h1 class="page-title mb-8">Track an order</h1>
      <form class="panel grid gap-5" [formGroup]="form" (ngSubmit)="submit()">
        <label class="field">
          Order number
          <input class="input" formControlName="orderId" inputmode="numeric" placeholder="1042" />
        </label>
        <label class="field">
          E-mail used for the order
          <input class="input" type="email" formControlName="email" autocomplete="email" />
        </label>
        <button type="submit" class="btn-primary">Show the order</button>
      </form>
    </div>
  `,
})
export class TrackPage implements OnInit {
  readonly #orderApi = inject(OrderApiService);
  readonly #checkout = inject(CheckoutStore);
  readonly #router = inject(Router);

  readonly orderId = input<string>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    orderId: ['', [Validators.required, Validators.pattern(/^\d+$/)]],
    email: ['', [Validators.required, Validators.email]],
  });

  ngOnInit(): void {
    this.form.patchValue({ orderId: this.orderId() ?? '' });
  }

  protected submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    const { orderId, email } = this.form.getRawValue();
    this.#orderApi.lookup({ orderId: Number(orderId), email }).subscribe((order) => {
      this.#checkout.rememberOrder(order);
      this.#router.navigate(['/order', order.id]);
    });
  }
}
