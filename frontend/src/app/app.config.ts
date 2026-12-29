import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideClientHydration } from '@angular/platform-browser';
import { provideRouter, TitleStrategy, withComponentInputBinding, withInMemoryScrolling } from '@angular/router';
import { requestHeadersInterceptor } from '@fototeka/core/interceptors/request-headers.interceptor';
import { serverErrorInterceptor } from '@fototeka/core/interceptors/server-error.interceptor';
import { serverWakeUpInterceptor } from '@fototeka/core/interceptors/server-wake-up.interceptor';
import { PageTitleStrategy } from '@fototeka/core/services/page-title.strategy';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding(), withInMemoryScrolling({ scrollPositionRestoration: 'enabled' })),
    provideHttpClient(withInterceptors([serverErrorInterceptor, serverWakeUpInterceptor, requestHeadersInterceptor])),
    provideClientHydration(),
    { provide: TitleStrategy, useClass: PageTitleStrategy },
  ],
};
