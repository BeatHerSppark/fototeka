import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthStore } from '@fototeka/core/stores/auth.store';

export const signedInGuard: CanActivateFn = (_, state) =>
  inject(AuthStore).isSignedIn() || inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });

export const managerGuard: CanActivateFn = (_, state) =>
  inject(AuthStore).isManager() || inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
