import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthStore } from '@fototeka/core/stores/auth.store';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-login-page',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="page max-w-xl!">
      <h1 class="page-title mb-8">Sign in</h1>
      <form class="panel grid gap-5" [formGroup]="form" (ngSubmit)="submit()">
        <label class="field">
          E-mail
          <input class="input" type="email" formControlName="email" autocomplete="email" />
        </label>
        <label class="field">
          Password
          <input class="input" type="password" formControlName="password" autocomplete="current-password" />
        </label>
        <button type="submit" class="btn-primary" [disabled]="isSubmitting()">Sign in</button>
        <p class="text-sm">
          New here? <a routerLink="/register" [queryParams]="{ returnUrl: returnUrl() }" class="link">Create an account</a>
        </p>
      </form>
    </div>
  `,
})
export class LoginPage {
  readonly #auth = inject(AuthStore);
  readonly #router = inject(Router);

  readonly returnUrl = input<string>();

  protected readonly isSubmitting = signal(false);
  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  protected submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    this.isSubmitting.set(true);
    this.#auth
      .login(this.form.getRawValue())
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe(() => this.#router.navigateByUrl(this.returnUrl() ?? (this.#auth.isManager() ? '/admin' : '/')));
  }
}
