import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth';

export const adminGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  if (auth.isAdmin()) return true;
  return inject(Router).createUrlTree(['/entrar'], { queryParams: { redirect: state.url } });
};

export const visitanteGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  if (!auth.logado()) return true;
  return inject(Router).createUrlTree([auth.isAdmin() ? '/admin' : '/']);
};

export const clienteGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  if (auth.isAdmin()) return inject(Router).createUrlTree(['/admin']);
  if (auth.logado()) return true;
  return inject(Router).createUrlTree(['/entrar'], { queryParams: { redirect: state.url } });
};