import { Component, input } from '@angular/core';

@Component({
  selector: 'app-product-grid-skeleton',
  template: `
    <div class="grid grid-cols-2 gap-x-4 gap-y-8 lg:grid-cols-4" aria-hidden="true">
      @for (placeholder of [].constructor(count()); track $index) {
        <div>
          <div class="aspect-square animate-pulse bg-line"></div>
          <div class="mt-3 h-4 w-3/4 animate-pulse bg-line"></div>
          <div class="mt-2 h-4 w-1/3 animate-pulse bg-line"></div>
        </div>
      }
    </div>
    <p class="sr-only" role="status">Loading products</p>
  `,
})
export class ProductGridSkeletonComponent {
  readonly count = input(4);
}
