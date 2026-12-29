import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { CartTokenService } from '@fototeka/core/services/cart-token.service';
import { AuthStore } from '@fototeka/core/stores/auth.store';

export const requestHeadersInterceptor: HttpInterceptorFn = (request, next) => {
  const token = inject(AuthStore).token();
  const headers: Record<string, string> = { 'X-Cart-Token': inject(CartTokenService).token };
  if (token) headers['Authorization'] = `Bearer ${token}`;
  return next(request.clone({ setHeaders: headers }));
};
