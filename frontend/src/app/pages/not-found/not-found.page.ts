import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found-page',
  imports: [RouterLink],
  template: `
    <div class="page">
      <h1 class="page-title">This page does not exist</h1>
      <a routerLink="/shop" class="btn-primary mt-6">Go to the shop</a>
    </div>
  `,
})
export class NotFoundPage {}
