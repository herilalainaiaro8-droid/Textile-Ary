import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { NotificationService } from './notification.service';
import { Role } from './models';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.isLoggedIn() ? true : inject(Router).createUrlTree(['/login']);
};

/** Réserve une route à certains rôles (en plus de l'authentification). */
export const roleGuard = (...roles: Role[]): CanActivateFn => () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isLoggedIn()) { return router.createUrlTree(['/login']); }
  if (auth.hasAnyRole(...roles)) { return true; }
  inject(NotificationService).error("Vous n'avez pas les droits nécessaires pour cette page.");
  return router.createUrlTree(['/dashboard']);
};
