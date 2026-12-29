import { Component, computed, input } from '@angular/core';
import { MkdPipe } from '@fototeka/shared/pipes/mkd.pipe';

/** The price to pay, with the original one crossed out when it is lower. */
@Component({
  selector: 'app-price',
  imports: [MkdPipe],
  template: `
    <span class="font-semibold tabular-nums">{{ current() | mkd }}</span>
    @if (isReduced()) {
      <s class="ml-2 text-sm text-muted tabular-nums"><span class="sr-only">Was </span>{{ original() | mkd }}</s>
    }
  `,
})
export class PriceComponent {
  readonly original = input.required<number>();
  readonly reduced = input<number | null>(null);

  protected readonly current = computed(() => this.reduced() ?? this.original());
  protected readonly isReduced = computed(() => this.current() < this.original());
}
