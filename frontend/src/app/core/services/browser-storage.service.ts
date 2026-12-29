import { isPlatformBrowser } from '@angular/common';
import { inject, Injectable, PLATFORM_ID } from '@angular/core';

/** JSON in localStorage or sessionStorage. Does nothing while a page is rendered at build time. */
@Injectable({ providedIn: 'root' })
export class BrowserStorageService {
  readonly isBrowser = isPlatformBrowser(inject(PLATFORM_ID));

  read<T>(key: string, scope: 'local' | 'session' = 'local'): T | null {
    if (!this.isBrowser) return null;
    try {
      return JSON.parse(this.#storage(scope).getItem(key) ?? 'null');
    } catch {
      return null;
    }
  }

  write(key: string, value: unknown, scope: 'local' | 'session' = 'local'): void {
    if (!this.isBrowser) return;
    if (value === null) this.#storage(scope).removeItem(key);
    else this.#storage(scope).setItem(key, JSON.stringify(value));
  }

  #storage(scope: 'local' | 'session'): Storage {
    return scope === 'local' ? localStorage : sessionStorage;
  }
}
