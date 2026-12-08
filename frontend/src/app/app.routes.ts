import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';

// Cada pantalla se carga bajo demanda (lazy loading) para achicar el bundle inicial.
export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./features/login/login').then((m) => m.Login) },
  // D-19: todas las rutas salvo /login exigen sesión.
  {
    path: '',
    canActivateChild: [authGuard],
    children: [
      {
        path: 'cotizaciones',
        loadComponent: () =>
          import('./features/cotizaciones/cotizaciones').then((m) => m.Cotizaciones),
      },
      {
        path: 'cotizaciones/nueva',
        loadComponent: () =>
          import('./features/cotizaciones/nueva/nueva').then((m) => m.Nueva),
      },
      {
        path: 'cotizaciones/:id',
        loadComponent: () =>
          import('./features/cotizaciones/detalle/detalle').then((m) => m.Detalle),
      },
      {
        path: 'polizas/:id',
        loadComponent: () => import('./features/polizas/poliza').then((m) => m.PolizaDetalle),
      },
      { path: '', pathMatch: 'full', redirectTo: 'cotizaciones' },
    ],
  },
  { path: '**', redirectTo: 'cotizaciones' },
];
