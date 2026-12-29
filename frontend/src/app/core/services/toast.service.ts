import { Injectable, signal } from '@angular/core';

export interface Toast {
  id: number;
  message: string;
  kind: 'info' | 'error';
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly #toasts = signal<Toast[]>([]);
  readonly toasts = this.#toasts.asReadonly();
  #nextId = 0;

  info(message: string): void {
    this.#show(message, 'info');
  }

  error(message: string): void {
    this.#show(message, 'error');
  }

  dismiss(id: number): void {
    this.#toasts.update((toasts) => toasts.filter((toast) => toast.id !== id));
  }

  #show(message: string, kind: Toast['kind']): void {
    const id = this.#nextId++;
    this.#toasts.update((toasts) => [...toasts.filter((toast) => toast.message !== message), { id, message, kind }]);
    setTimeout(() => this.dismiss(id), 6000);
  }
}
