import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { NotificationService } from './notification.service';

/** Extrait un message lisible du JSON d'erreur du backend ({ message, errors: { champ: message } }). */
export function extractMessage(err: HttpErrorResponse): string {
  const body = err.error;
  if (body && typeof body === 'object') {
    let text: string = body.message || 'Une erreur est survenue.';
    if (body.errors && typeof body.errors === 'object') {
      const details = Object.values(body.errors as Record<string, string>).join(' ; ');
      if (details) { text += ' : ' + details; }
    }
    return text;
  }
  return 'Une erreur est survenue (' + err.status + ').';
}

export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const notify = inject(NotificationService);

  return next(req.clone({ withCredentials: true })).pipe(
    catchError((err: HttpErrorResponse) => {
      // /me et /login gèrent eux-mêmes leurs erreurs (401 attendu).
      const silent = req.url.endsWith('/api/auth/me') || req.url.endsWith('/api/auth/login');
      if (!silent) {
        if (err.status === 401) {
          auth.user.set(null);
          router.navigate(['/login']);
        } else if (err.status === 0) {
          notify.error('Serveur injoignable. Vérifiez que le backend Spring Boot est démarré sur le port 8080.');
        } else {
          notify.error(extractMessage(err));
        }
      }
      return throwError(() => err);
    })
  );
};
