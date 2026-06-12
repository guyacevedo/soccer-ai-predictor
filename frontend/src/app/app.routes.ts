import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'predict' },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login').then((m) => m.Login),
  },
  {
    path: 'predict',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/prediction/prediction-page').then((m) => m.PredictionPage),
  },
  { path: '**', redirectTo: 'predict' },
];
