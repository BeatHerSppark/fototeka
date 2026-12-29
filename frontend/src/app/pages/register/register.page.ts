import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthStore } from '@fototeka/core/stores/auth.store';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-register-page',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.page.html',
})
export class RegisterPage {
  readonly #auth = inject(AuthStore);
  readonly #router = inject(Router);

  readonly returnUrl = input<string>();

  protected readonly isSubmitting = signal(false);
  protected readonly form = inject(NonNullableFormBuilder).group({
    firstName: ['', [Validators.required, Validators.maxLength(100)]],
    lastName: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email]],
    phone: [''],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    newsletterOptIn: [false],
  });

  protected submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    const { phone, ...values } = this.form.getRawValue();
    this.isSubmitting.set(true);
    this.#auth
      .register({ ...values, phone: phone || null })
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe(() => this.#router.navigateByUrl(this.returnUrl() ?? '/'));
  }
}
