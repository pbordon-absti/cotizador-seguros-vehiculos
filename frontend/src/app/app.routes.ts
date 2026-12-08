import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { Login } from './features/login/login';
import { Cotizaciones } from './features/cotizaciones/cotizaciones';
import { Nueva } from './features/cotizaciones/nueva/nueva';
import { Detalle } from './features/cotizaciones/detalle/detalle';

export const routes: Routes = [
  { path: 'login', component: Login },
  // D-19: todas las rutas salvo /login exigen sesión.
  {
    path: '',
    canActivateChild: [authGuard],
    children: [
      { path: 'cotizaciones', component: Cotizaciones },
      { path: 'cotizaciones/nueva', component: Nueva },
      { path: 'cotizaciones/:id', component: Detalle },
      { path: '', pathMatch: 'full', redirectTo: 'cotizaciones' },
    ],
  },
  { path: '**', redirectTo: 'cotizaciones' },
];
