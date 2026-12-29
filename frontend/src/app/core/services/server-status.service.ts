import { Injectable, signal } from '@angular/core';

/** The free server sleeps when nobody uses it. This tells the customer why the first page takes a while. */
@Injectable({ providedIn: 'root' })
export class ServerStatusService {
  readonly #slowRequests = signal(0);
  readonly isWakingUp = this.#slowRequests.asReadonly();

  /** Returns a function to call when the request is done. */
  track(): () => void {
    let isSlow = false;
    const timer = setTimeout(() => {
      isSlow = true;
      this.#slowRequests.update((count) => count + 1);
    }, 3000);
    return () => {
      clearTimeout(timer);
      if (isSlow) this.#slowRequests.update((count) => count - 1);
    };
  }
}
