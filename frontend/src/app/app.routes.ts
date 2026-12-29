import { Routes } from '@angular/router';
import { managerGuard, signedInGuard } from '@fototeka/core/guards/auth.guards';

export const routes: Routes = [
  { path: '', loadComponent: () => import('./pages/home/home.page').then((m) => m.HomePage) },
  { path: 'shop', title: 'Shop', loadComponent: () => import('./pages/shop/shop.page').then((m) => m.ShopPage) },
  { path: 'product/:seoUrl', loadComponent: () => import('./pages/product/product.page').then((m) => m.ProductPage) },
  {
    path: 'delivery-and-warranty',
    title: 'Delivery and warranty',
    loadComponent: () => import('./pages/info/info.page').then((m) => m.InfoPage),
  },

  { path: 'cart', title: 'Cart', loadComponent: () => import('./pages/cart/cart.page').then((m) => m.CartPage) },
  {
    path: 'checkout/recommendations',
    title: 'Recommended for your camera',
    loadComponent: () => import('./pages/recommendations/recommendations.page').then((m) => m.RecommendationsPage),
  },
  {
    path: 'checkout/delivery',
    title: 'Delivery',
    loadComponent: () => import('./pages/delivery/delivery.page').then((m) => m.DeliveryPage),
  },
  {
    path: 'checkout/payment',
    title: 'Payment',
    loadComponent: () => import('./pages/payment/payment.page').then((m) => m.PaymentPage),
  },
  {
    path: 'checkout/card/:reference',
    title: 'Card payment',
    loadComponent: () => import('./pages/card-payment/card-payment.page').then((m) => m.CardPaymentPage),
  },
  { path: 'track', title: 'Track an order', loadComponent: () => import('./pages/track/track.page').then((m) => m.TrackPage) },
  { path: 'order/:id', title: 'Your order', loadComponent: () => import('./pages/order/order.page').then((m) => m.OrderPage) },

  { path: 'login', title: 'Sign in', loadComponent: () => import('./pages/login/login.page').then((m) => m.LoginPage) },
  {
    path: 'register',
    title: 'Create an account',
    loadComponent: () => import('./pages/register/register.page').then((m) => m.RegisterPage),
  },
  {
    path: 'account',
    title: 'Your account',
    canActivate: [signedInGuard],
    loadComponent: () => import('./pages/account/account.page').then((m) => m.AccountPage),
  },
  {
    path: 'admin',
    canActivate: [managerGuard],
    loadChildren: () => import('./pages/admin/admin.routes').then((m) => m.adminRoutes),
  },
  {
    path: '**',
    title: 'Page not found',
    loadComponent: () => import('./pages/not-found/not-found.page').then((m) => m.NotFoundPage),
  },
];
