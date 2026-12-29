import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthStore } from '@fototeka/core/stores/auth.store';
import { CartStore } from '@fototeka/core/stores/cart.store';

@Component({
  selector: 'app-header',
  imports: [RouterLink],
  templateUrl: './header.component.html',
})
export class HeaderComponent {
  readonly #router = inject(Router);
  protected readonly auth = inject(AuthStore);
  protected readonly cart = inject(CartStore);
  protected readonly isMenuOpen = signal(false);

  protected readonly categories = [
    { label: 'Digital', slug: 'digital-cameras' },
    { label: 'Film', slug: 'film-cameras' },
    { label: 'Camcorders', slug: 'camcorders' },
    { label: 'Film & accessories', slug: 'film-accessories' },
  ];

  protected search(event: Event, term: string): void {
    event.preventDefault();
    this.isMenuOpen.set(false);
    this.#router.navigate(['/shop'], { queryParams: { search: term.trim() || null } });
  }

  protected logout(): void {
    this.isMenuOpen.set(false);
    this.auth.logout();
    this.#router.navigateByUrl('/');
  }
}
