import { Component, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ToastService } from '@fototeka/core/services/toast.service';
import { AuthStore } from '@fototeka/core/stores/auth.store';
import { OrderApiService } from '@fototeka/data-access/order';
import { MkdPipe } from '@fototeka/shared/pipes/mkd.pipe';
import { StoreDatePipe } from '@fototeka/shared/pipes/store-date.pipe';
import { ORDER_STATUS_LABELS } from '@fototeka/shared/utils/labels';

@Component({
  selector: 'app-account-page',
  imports: [ReactiveFormsModule, RouterLink, MkdPipe, StoreDatePipe],
  templateUrl: './account.page.html',
})
export class AccountPage {
  readonly #auth = inject(AuthStore);
  readonly #toast = inject(ToastService);
  readonly #orderApi = inject(OrderApiService);

  protected readonly user = this.#auth.user;
  protected readonly statusLabels = ORDER_STATUS_LABELS;
  protected readonly orders = rxResource({ stream: () => this.#orderApi.findMine() });

  protected readonly form = inject(NonNullableFormBuilder).group({
    firstName: [this.user()?.firstName ?? '', Validators.required],
    lastName: [this.user()?.lastName ?? '', Validators.required],
    phone: [this.user()?.phone ?? ''],
    newsletterOptIn: [this.user()?.newsletterOptIn ?? false],
  });

  protected save(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    const { phone, ...values } = this.form.getRawValue();
    this.#auth.updateProfile({ ...values, phone: phone || null }).subscribe(() => this.#toast.info('Your details are saved.'));
  }
}
