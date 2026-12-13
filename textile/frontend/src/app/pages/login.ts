import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <div class="login-shell">
      <div class="login-card">
        <aside class="login-side">
          <div>
            <div class="login-brand">
              <svg class="brand-mark" width="60" height="60" viewBox="0 0 64 64" role="img" aria-label="Marque Textile-Ary">
                <circle cx="32" cy="32" r="29" fill="#241611" stroke="#D4AF37" stroke-width="2.4"/>
                <circle cx="32" cy="32" r="22.5" fill="none" stroke="#D4AF37" stroke-opacity=".45" stroke-width="1.3" stroke-dasharray="2.5 4"/>
                <path d="M21.5 42.5 L40 24" stroke="#D4AF37" stroke-width="3.4" stroke-linecap="round"/>
                <circle cx="42.6" cy="21.4" r="2.6" fill="none" stroke="#D4AF37" stroke-width="1.8"/>
                <path d="M42.6 21.4 C 50 27, 47.5 39, 37.5 42.2 C 31 44.4, 25 43.6, 21.5 42.5" fill="none" stroke="#F8FAFC" stroke-opacity=".85" stroke-width="1.6" stroke-linecap="round"/>
              </svg>
              <span>
                <span class="login-brand-name">Textile<span class="brand-hyphen">-</span>Ary</span>
                <span class="login-brand-caption">Maison Textile</span>
              </span>
            </div>
            <p class="login-tagline">L'atelier où <em>chaque fil</em> compte.</p>
          </div>
          <div class="login-side-meta" aria-hidden="true">
            <span><i></i>Coupe</span>
            <span><i></i>Couture</span>
            <span><i></i>Finition</span>
            <span><i></i>Qualité</span>
            <span><i></i>Livraison</span>
          </div>
        </aside>

        <div class="login-main">
          <div class="page-eyebrow">Connexion</div>
          <h1 class="login-title">Bienvenue chez Textile-Ary</h1>
          <div class="login-subtitle">Connectez-vous pour suivre la production, les étapes de couture et les livraisons.</div>

          @if (error()) { <div class="alert alert-danger py-2 mb-3">{{ error() }}</div> }
          @if (loggedOut) { <div class="alert alert-success py-2 mb-3">Vous avez été déconnecté.</div> }

          <form (ngSubmit)="submit()" #f="ngForm">
            <div class="mb-3">
              <label class="form-label" for="username">Utilisateur</label>
              <input id="username" type="text" name="username" class="form-control" [(ngModel)]="username" required autofocus autocomplete="username" placeholder="ex. admin"/>
            </div>
            <div class="mb-3">
              <label class="form-label" for="password">Mot de passe</label>
              <input id="password" type="password" name="password" class="form-control" [(ngModel)]="password" required autocomplete="current-password" placeholder="••••••••"/>
            </div>
            <button type="submit" class="btn btn-primary w-100" [disabled]="f.invalid || loading()">
              {{ loading() ? 'Connexion…' : 'Se connecter' }}
            </button>
          </form>
          <p class="login-hint small mb-0">
            Comptes de démonstration&nbsp;: <code>admin/admin123</code> · <code>manager/manager123</code> · <code>operator/operator123</code> · <code>user/user123</code>
          </p>
        </div>
      </div>
    </div>
  `
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly loggedOut = inject(ActivatedRoute).snapshot.queryParamMap.has('logout');

  username = '';
  password = '';
  readonly loading = signal(false);
  readonly error = signal('');

  constructor() {
    if (this.auth.isLoggedIn()) { this.router.navigate(['/dashboard']); }
  }

  submit(): void {
    this.loading.set(true);
    this.error.set('');
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: err => {
        this.loading.set(false);
        this.error.set(err.status === 401 ? 'Identifiants incorrects.' : 'Connexion impossible : serveur injoignable.');
      }
    });
  }
}
