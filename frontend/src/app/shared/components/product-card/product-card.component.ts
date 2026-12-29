import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ArticleSummaryResponse } from '@fototeka/data-access/catalog';
import { PriceComponent } from '@fototeka/shared/components/price/price.component';
import { CONDITION_LABELS } from '@fototeka/shared/utils/labels';

@Component({
  selector: 'app-product-card',
  imports: [RouterLink, PriceComponent],
  templateUrl: './product-card.component.html',
})
export class ProductCardComponent {
  readonly article = input.required<ArticleSummaryResponse>();

  protected readonly condition = computed(() => {
    const grade = this.article().conditionGrade;
    return grade ? CONDITION_LABELS[grade] : null;
  });
}
