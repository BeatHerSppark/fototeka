import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

export type CheckoutStep = 'cart' | 'recommendations' | 'delivery' | 'payment';

@Component({
  selector: 'app-checkout-steps',
  imports: [RouterLink],
  template: `
    <nav aria-label="Checkout steps" class="mb-8">
      <ol class="grid grid-cols-4 gap-1.5 text-xs font-semibold sm:text-sm">
        @for (step of steps; track step.id; let index = $index) {
          <li>
            @if (index < currentIndex()) {
              <a [routerLink]="step.link" class="block border-t-4 border-ink pt-2 hover:underline">{{ step.label }}</a>
            } @else if (index === currentIndex()) {
              <span aria-current="step" class="block border-t-4 border-digital pt-2">{{ step.label }}</span>
            } @else {
              <span class="block border-t-4 border-line pt-2 text-muted">{{ step.label }}</span>
            }
          </li>
        }
      </ol>
    </nav>
  `,
})
export class CheckoutStepsComponent {
  readonly current = input.required<CheckoutStep>();

  protected readonly steps: { id: CheckoutStep; label: string; link: string }[] = [
    { id: 'cart', label: 'Cart', link: '/cart' },
    { id: 'recommendations', label: 'Extras', link: '/checkout/recommendations' },
    { id: 'delivery', label: 'Delivery', link: '/checkout/delivery' },
    { id: 'payment', label: 'Payment', link: '/checkout/payment' },
  ];

  protected currentIndex(): number {
    return this.steps.findIndex((step) => step.id === this.current());
  }
}
