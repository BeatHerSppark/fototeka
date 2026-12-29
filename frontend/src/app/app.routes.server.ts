import { RenderMode, ServerRoute } from '@angular/ssr';

/** Pages without live data are rendered at build time, the rest in the browser. */
export const serverRoutes: ServerRoute[] = [
  { path: '', renderMode: RenderMode.Prerender },
  { path: 'delivery-and-warranty', renderMode: RenderMode.Prerender },
  { path: '**', renderMode: RenderMode.Client },
];
