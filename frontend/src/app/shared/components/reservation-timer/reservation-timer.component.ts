import { Component, computed, DestroyRef, effect, inject, input, output, signal } from '@angular/core';

/** Counts down the 15 minutes a unique camera is held for the customer. */
@Component({
  selector: 'app-reservation-timer',
  template: `
    @if (secondsLeft() > 0) {
      Reserved for you for <span class="font-semibold tabular-nums">{{ display() }}</span>
    } @else {
      Reservation expired
    }
  `,
})
export class ReservationTimerComponent {
  readonly reservedUntil = input.required<string>();
  readonly expired = output<void>();

  readonly #now = signal(Date.now());

  protected readonly secondsLeft = computed(() =>
    Math.max(0, Math.ceil((Date.parse(this.reservedUntil()) - this.#now()) / 1000)),
  );
  protected readonly display = computed(() => {
    const seconds = String(this.secondsLeft() % 60).padStart(2, '0');
    return `${Math.floor(this.secondsLeft() / 60)}:${seconds}`;
  });

  constructor() {
    const timer = setInterval(() => this.#now.set(Date.now()), 1000);
    inject(DestroyRef).onDestroy(() => clearInterval(timer));
    effect(() => {
      if (this.secondsLeft() === 0) this.expired.emit();
    });
  }
}
