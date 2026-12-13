import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, finalize, of, tap } from 'rxjs';
import { CurrentUser, Role } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly user = signal<CurrentUser | null>(null);
  readonly isLoggedIn = computed(() => this.user() !== null);

  hasAnyRole(...roles: Role[]): boolean {
    const u = this.user();
    return u !== null && roles.includes(u.role);
  }

  /** Appelé au démarrage : récupère la session existante (cookie JSESSIONID) s'il y en a une. */
  restore(): Observable<CurrentUser | null> {
    return this.http.get<CurrentUser>('/api/auth/me').pipe(
      tap(u => this.user.set(u)),
      catchError(() => { this.user.set(null); return of(null); })
    );
  }

  login(username: string, password: string): Observable<CurrentUser> {
    return this.http.post<CurrentUser>('/api/auth/login', { username, password })
      .pipe(tap(u => this.user.set(u)));
  }

  logout(): void {
    this.http.post<void>('/api/auth/logout', {})
      .pipe(finalize(() => {
        this.user.set(null);
        this.router.navigate(['/login'], { queryParams: { logout: 1 } });
      }))
      .subscribe({ error: () => { /* la session locale est quand même vidée */ } });
  }
}
