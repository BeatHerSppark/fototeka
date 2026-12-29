import { inject, Injectable } from '@angular/core';
import { BrowserStorageService } from './browser-storage.service';

/** Identifies this browser's cart before the customer signs in. */
@Injectable({ providedIn: 'root' })
export class CartTokenService {
  readonly #storage = inject(BrowserStorageService);
  readonly #key = 'fototeka.cart-token';

  readonly token = this.#storage.read<string>(this.#key) ?? this.#create();

  #create(): string {
    const token = crypto.randomUUID();
    this.#storage.write(this.#key, token);
    return token;
  }
}
