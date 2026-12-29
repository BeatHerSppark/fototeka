import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-admin-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <div class="page">
      <nav aria-label="Admin" class="mb-8 flex flex-wrap gap-x-6 gap-y-2 border-b border-ink text-sm font-semibold">
        @for (link of links; track link.path) {
          <a
            [routerLink]="link.path"
            routerLinkActive="border-digital!"
            ariaCurrentWhenActive="page"
            class="border-b-4 border-transparent pb-2 hover:border-line"
          >
            {{ link.label }}
          </a>
        }
      </nav>
      <router-outlet />
    </div>
  `,
})
export class AdminLayoutComponent {
  protected readonly links = [
    { path: 'orders', label: 'Orders' },
    { path: 'products', label: 'Products' },
    { path: 'recommendations', label: 'Recommendations' },
    { path: 'reports', label: 'Reports' },
  ];
}
