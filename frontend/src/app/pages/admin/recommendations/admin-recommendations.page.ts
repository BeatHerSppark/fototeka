import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { ToastService } from '@fototeka/core/services/toast.service';
import { AdminRecommendationApiService, RecommendationRuleResponse } from '@fototeka/data-access/admin';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-admin-recommendations-page',
  templateUrl: './admin-recommendations.page.html',
})
export class AdminRecommendationsPage {
  readonly #recommendationApi = inject(AdminRecommendationApiService);
  readonly #toast = inject(ToastService);

  protected readonly isComputing = signal(false);
  protected readonly rules = rxResource({ stream: () => this.#recommendationApi.findAll() });

  protected save(rule: RecommendationRuleResponse, discountPct: string, active: boolean): void {
    this.#recommendationApi.update(rule.id, { discountPct: Number(discountPct), active }).subscribe((updated) => {
      this.rules.update((rules) => rules?.map((existing) => (existing.id === updated.id ? updated : existing)));
      this.#toast.info('Rule saved.');
    });
  }

  protected compute(): void {
    this.isComputing.set(true);
    this.#recommendationApi
      .compute()
      .pipe(finalize(() => this.isComputing.set(false)))
      .subscribe((rules) => {
        this.rules.set(rules);
        this.#toast.info('Updated from the order history.');
      });
  }
}
