import { Component, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthStore } from '@fototeka/core/stores/auth.store';
import { CartStore } from '@fototeka/core/stores/cart.store';
import { CheckoutStore } from '@fototeka/core/stores/checkout.store';
import { OrderApiService } from '@fototeka/data-access/order';
import { CartSummaryComponent } from '@fototeka/shared/components/cart-summary/cart-summary.component';
import { CheckoutStepsComponent } from '@fototeka/shared/components/checkout-steps/checkout-steps.component';
import { EmptyCartComponent } from '@fototeka/shared/components/empty-cart/empty-cart.component';

@Component({
  selector: 'app-delivery-page',
  imports: [ReactiveFormsModule, RouterLink, CartSummaryComponent, CheckoutStepsComponent, EmptyCartComponent],
  templateUrl: './delivery.page.html',
})
export class DeliveryPage {
  readonly #router = inject(Router);
  readonly #checkout = inject(CheckoutStore);
  protected readonly auth = inject(AuthStore);
  protected readonly cart = inject(CartStore);

  protected readonly form = inject(NonNullableFormBuilder).group({
    customerName: ['', [Validators.required, Validators.maxLength(200)]],
    customerEmail: ['', [Validators.required, Validators.email]],
    phone: ['', [Validators.required, Validators.pattern(/^[+\d][\d\s/-]{7,}$/)]],
    address: ['', [Validators.required, Validators.maxLength(300)]],
    city: ['', [Validators.required, Validators.maxLength(100)]],
    postalCode: ['', [Validators.required, Validators.pattern(/^\d{4}$/)]],
  });

  constructor() {
    const user = this.auth.user();
    const entered = this.#checkout.delivery();
    if (entered) {
      this.form.setValue(entered);
    } else if (user) {
      this.form.patchValue({
        customerName: `${user.firstName} ${user.lastName}`,
        customerEmail: user.email,
        phone: user.phone ?? '',
      });
      inject(OrderApiService)
        .findLastAddress()
        .pipe(takeUntilDestroyed())
        .subscribe((address) => address && this.form.patchValue(address));
    }
  }

  protected isInvalid(name: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[name];
    return control.touched && control.invalid;
  }

  protected submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    this.#checkout.setDelivery(this.form.getRawValue());
    this.#router.navigateByUrl('/checkout/payment');
  }
}
