import { Routes } from '@angular/router';
import { AdminLayoutComponent } from './admin-layout.component';

export const adminRoutes: Routes = [
  {
    path: '',
    component: AdminLayoutComponent,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'orders' },
      { path: 'orders', title: 'Orders', loadComponent: () => import('./orders/admin-orders.page').then((m) => m.AdminOrdersPage) },
      {
        path: 'products',
        title: 'Products',
        loadComponent: () => import('./products/admin-products.page').then((m) => m.AdminProductsPage),
      },
      {
        path: 'products/new',
        title: 'Add a camera',
        loadComponent: () => import('./new-device/admin-new-device.page').then((m) => m.AdminNewDevicePage),
      },
      {
        path: 'recommendations',
        title: 'Recommendations',
        loadComponent: () => import('./recommendations/admin-recommendations.page').then((m) => m.AdminRecommendationsPage),
      },
      { path: 'reports', title: 'Reports', loadComponent: () => import('./reports/admin-reports.page').then((m) => m.AdminReportsPage) },
    ],
  },
];
