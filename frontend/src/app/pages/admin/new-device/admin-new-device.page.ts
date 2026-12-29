import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ToastService } from '@fototeka/core/services/toast.service';
import { AdminCatalogApiService } from '@fototeka/data-access/admin';
import { ConditionGrade } from '@fototeka/data-access/catalog';
import { CONDITION_LABELS } from '@fototeka/shared/utils/labels';
import { finalize } from 'rxjs';

/** One form from the test bench to the shop, to meet the goal of publishing within 24 hours. */
@Component({
  selector: 'app-admin-new-device-page',
  imports: [ReactiveFormsModule],
  templateUrl: './admin-new-device.page.html',
})
export class AdminNewDevicePage {
  readonly #adminApi = inject(AdminCatalogApiService);
  readonly #router = inject(Router);
  readonly #toast = inject(ToastService);

  protected readonly conditions = Object.entries(CONDITION_LABELS);
  protected readonly categories = [
    { slug: 'digital-cameras', name: 'Digital cameras' },
    { slug: 'film-cameras', name: 'Film cameras' },
    { slug: 'camcorders', name: 'Camcorders' },
  ];
  protected readonly isSubmitting = signal(false);

  protected readonly form = inject(NonNullableFormBuilder).group({
    categorySlug: ['digital-cameras', Validators.required],
    conditionGrade: ['VERY_GOOD' as ConditionGrade, Validators.required],
    brand: ['', [Validators.required, Validators.maxLength(40)]],
    model: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', Validators.required],
    damageNotes: [''],
    price: ['', [Validators.required, Validators.min(1)]],
    salePrice: [''],
    receivedAt: [''],
    imageUrls: [''],
  });

  protected submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    const { price, salePrice, receivedAt, damageNotes, imageUrls, ...values } = this.form.getRawValue();
    this.isSubmitting.set(true);
    this.#adminApi
      .publishDevice({
        ...values,
        price: Number(price),
        salePrice: salePrice ? Number(salePrice) : null,
        receivedAt: receivedAt ? new Date(receivedAt).toISOString() : null,
        damageNotes: damageNotes || null,
        imageUrls: imageUrls.split('\n').filter((url) => url.trim()),
      })
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe((article) => {
        this.#toast.info(`${article.title} is in the shop.`);
        this.#router.navigate(['/product', article.seoUrl]);
      });
  }
}
