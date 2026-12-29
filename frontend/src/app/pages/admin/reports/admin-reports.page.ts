import { Component, computed, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { AdminReportApiService, Punctuality } from '@fototeka/data-access/admin';
import { MkdPipe } from '@fototeka/shared/pipes/mkd.pipe';

const LOW_STOCK = 5;

/** Each report answers whether one of the owner's goals from Homework 1 is being met. */
@Component({
  selector: 'app-admin-reports-page',
  imports: [MkdPipe],
  templateUrl: './admin-reports.page.html',
})
export class AdminReportsPage {
  readonly #reportApi = inject(AdminReportApiService);

  protected readonly reports = rxResource({ stream: () => this.#reportApi.find() });

  protected readonly tiles = computed(() => {
    if (!this.reports.hasValue()) return [];
    const { monthlySales, publishedWithin24Hours, sameDayShipping } = this.reports.value();
    const orders = monthlySales.reduce((sum, month) => sum + month.orders, 0);
    const withRecommendation = monthlySales.reduce((sum, month) => sum + month.ordersWithRecommendation, 0);
    return [
      { label: `Orders in ${monthlySales[0]?.month ?? 'this month'}`, value: `${monthlySales[0]?.orders ?? 0}`, note: 'Goal 1: 80 a month by month 12' },
      { label: 'Published within 24 h', value: percent(publishedWithin24Hours), note: 'Goal 2: at least 90%' },
      { label: 'Shipped the same day', value: percent(sameDayShipping), note: 'Goal 2: at least 95% of orders before 14:00' },
      {
        label: 'Orders with a recommendation',
        value: percent({ onTime: withRecommendation, total: orders }),
        note: 'Goal 3: raises the average order by 15%',
      },
    ];
  });

  /** Oldest first, with the bar height as a share of the busiest month. */
  protected readonly chart = computed(() => {
    const months = this.reports.hasValue() ? [...this.reports.value().monthlySales].reverse() : [];
    const max = Math.max(1, ...months.map((month) => month.orders));
    return months.map((month) => ({ ...month, height: (month.orders / max) * 100 }));
  });

  protected conversion(displayCount: number, addCount: number): string {
    return percent({ onTime: addCount, total: displayCount });
  }

  protected isLow(quantity: number): boolean {
    return quantity < LOW_STOCK;
  }
}

function percent({ onTime, total }: Punctuality): string {
  return total === 0 ? 'No data' : `${Math.round((onTime / total) * 100)}%`;
}
