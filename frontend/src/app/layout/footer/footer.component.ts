import { Component, inject } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ToastService } from '@fototeka/core/services/toast.service';
import { SubscriberApiService } from '@fototeka/data-access/user';

@Component({
  selector: 'app-footer',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './footer.component.html',
})
export class FooterComponent {
  readonly #subscriberApi = inject(SubscriberApiService);
  readonly #toast = inject(ToastService);

  protected readonly email = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.email],
  });

  protected subscribe(event: Event): void {
    event.preventDefault();
    this.email.markAsTouched();
    if (this.email.invalid) return;
    this.#subscriberApi.subscribe({ email: this.email.value }).subscribe(() => {
      this.#toast.info('You are on the list.');
      this.email.reset();
    });
  }
}
