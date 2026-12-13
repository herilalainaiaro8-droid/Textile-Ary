import { Component, OnDestroy, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Subscription, filter } from 'rxjs';
import { AuthService } from './core/auth.service';
import { NotificationService } from './core/notification.service';
import { routeAnimation } from './route.animation';

const SECTION_LABELS: { prefix: string; label: string }[] = [
  { prefix: '/dashboard', label: 'Tableau de bord' },
  { prefix: '/orders/delayed', label: 'Retards de production' },
  { prefix: '/orders', label: 'Commandes' },
  { prefix: '/quality', label: 'Contrôle qualité' },
  { prefix: '/deliveries', label: 'Livraisons' },
  { prefix: '/statistiques', label: 'Statistiques' },
  { prefix: '/clients', label: 'Clients' },
  { prefix: '/products', label: 'Produits' },
  { prefix: '/admin/users', label: 'Utilisateurs' }
];

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  animations: [routeAnimation],
  template: `
    <div class="app-shell" [class.bare]="!auth.isLoggedIn()">
      @if (auth.isLoggedIn()) {
        <aside class="sidebar" [class.open]="open()" aria-label="Navigation principale">
          <a class="sidebar-brand" routerLink="/dashboard" aria-label="Textile-Ary — tableau de bord" (click)="open.set(false)">
            <svg class="brand-mark" width="42" height="42" viewBox="0 0 64 64" aria-hidden="true">
              <circle cx="32" cy="32" r="29" fill="#241611" stroke="#D4AF37" stroke-width="2.6"/>
              <circle cx="32" cy="32" r="22.5" fill="none" stroke="#D4AF37" stroke-opacity=".45" stroke-width="1.3" stroke-dasharray="2.5 4"/>
              <path d="M21.5 42.5 L40 24" stroke="#D4AF37" stroke-width="3.4" stroke-linecap="round"/>
              <circle cx="42.6" cy="21.4" r="2.6" fill="none" stroke="#D4AF37" stroke-width="1.8"/>
              <path d="M42.6 21.4 C 50 27, 47.5 39, 37.5 42.2 C 31 44.4, 25 43.6, 21.5 42.5" fill="none" stroke="#F8FAFC" stroke-opacity=".85" stroke-width="1.6" stroke-linecap="round"/>
            </svg>
            <span class="brand-word"><span class="brand-name">Textile<span class="brand-hyphen">-</span>Ary</span><small class="brand-caption">Maison Textile</small></span>
          </a>

          <nav class="sidebar-nav">
            <div class="sidebar-section">Pilotage</div>
            <a class="sidebar-link" routerLink="/dashboard" routerLinkActive="active" (click)="open.set(false)"><svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="3" width="7.5" height="7.5" rx="1.5"/><rect x="13.5" y="3" width="7.5" height="7.5" rx="1.5"/><rect x="3" y="13.5" width="7.5" height="7.5" rx="1.5"/><rect x="13.5" y="13.5" width="7.5" height="7.5" rx="1.5"/></svg>Tableau de bord</a>
            <a class="sidebar-link" routerLink="/orders" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }" (click)="open.set(false)"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="6" cy="6" r="3"/><circle cx="6" cy="18" r="3"/><path d="M20 4 8.1 15.9M14.5 14.5 20 20M8.1 8.1 12 12"/></svg>Commandes</a>
            <a class="sidebar-link" routerLink="/orders/delayed" routerLinkActive="active" (click)="open.set(false)"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3.2 2"/></svg>Retards</a>

            <div class="sidebar-section">Production</div>
            <a class="sidebar-link" routerLink="/quality" routerLinkActive="active" (click)="open.set(false)"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="m8.6 12.4 2.4 2.4 4.6-5"/></svg>Qualité</a>
            <a class="sidebar-link" routerLink="/deliveries" routerLinkActive="active" (click)="open.set(false)"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M2.5 7h12v10h-12z"/><path d="M14.5 10h3.8l3.2 3.4v3.6h-7"/><circle cx="6.5" cy="17.5" r="1.8"/><circle cx="17.5" cy="17.5" r="1.8"/></svg>Livraisons</a>

            <div class="sidebar-section">Analyse</div>
            <a class="sidebar-link" routerLink="/statistiques" routerLinkActive="active" (click)="open.set(false)"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 3v18h18"/><path d="M8 17V9M13 17V5M18 17v-7"/></svg>Statistiques</a>

            @if (auth.hasAnyRole('ADMIN', 'MANAGER')) {
              <div class="sidebar-section">Catalogue</div>
              <a class="sidebar-link" routerLink="/clients" routerLinkActive="active" (click)="open.set(false)"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75"/></svg>Clients</a>
              <a class="sidebar-link" routerLink="/products" routerLinkActive="active" (click)="open.set(false)"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M20.4 3.5 16 2a4 4 0 0 1-8 0L3.6 3.5a2 2 0 0 0-1.3 2.2l.6 3.5a1 1 0 0 0 1 .8H6v9.5a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2V10h2.1a1 1 0 0 0 1-.8l.6-3.5a2 2 0 0 0-1.3-2.2z"/></svg>Produits</a>
            }
            @if (auth.hasAnyRole('ADMIN')) {
              <div class="sidebar-section">Administration</div>
              <a class="sidebar-link" routerLink="/admin/users" routerLinkActive="active" (click)="open.set(false)"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="m16 11 2 2 4-4"/></svg>Utilisateurs</a>
            }
          </nav>

          @if (auth.user(); as user) {
            <div class="sidebar-user">
              <div class="user-row">
                <span class="avatar" aria-hidden="true">{{ initials(user.username) }}</span>
                <span>
                  <span class="user-name">{{ user.username }}</span><br>
                  <span class="role-chip">{{ user.role }}</span>
                </span>
              </div>
              <button class="logout-btn" type="button" (click)="auth.logout()">
                <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><path d="M16 17l5-5-5-5M21 12H9"/></svg>
                Déconnexion
              </button>
            </div>
          }
        </aside>
        <div class="sidebar-backdrop" [class.show]="open()" (click)="open.set(false)" aria-hidden="true"></div>
      }

      <div class="app-content">
        @if (auth.isLoggedIn()) {
          <header class="topbar">
            <button class="hamburger" type="button" (click)="open.set(!open())" aria-label="Basculer le menu" [attr.aria-expanded]="open()">
              <svg viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M4 7h16M4 12h16M4 17h16"/></svg>
            </button>
            <div class="topbar-crumb" aria-hidden="true">
              <b>Textile-Ary</b>
              <span class="crumb-sep">/</span>
              <span class="crumb-current">{{ section() }}</span>
            </div>
            <div class="topbar-right">
              <span class="topbar-date">{{ today }}</span>
            </div>
          </header>
        }

      @if (notify.flash(); as f) {
        <div class="container flash-container">
          <div class="flash-alert alert-dismissible fade show" [class.alert-danger]="f.type === 'danger'" [class.alert-success]="f.type === 'success'" role="alert">
            <span>{{ f.text }}</span>
            <button type="button" class="btn-close" aria-label="Fermer" (click)="notify.clear()"></button>
          </div>
        </div>
      }

      <main class="page-main" [class.page-main-bare]="!auth.isLoggedIn()">
        <router-outlet #outlet="outlet" [@routeAnimation]="prepareRoute(outlet)" />
      </main>

        @if (auth.isLoggedIn()) {
          <footer class="app-footer">
            <div><strong>Textile-Ary</strong> · Maison Textile — Gestion de production</div>
            <div class="footer-steps">Coupe <i></i> Couture <i></i> Finition <i></i> Qualité <i></i> Livraison</div>
          </footer>
        }
      </div>
    </div>
  `
})
export class App implements OnDestroy {
  protected readonly auth = inject(AuthService);
  protected readonly notify = inject(NotificationService);
  protected readonly open = signal(false);
  protected readonly section = signal('Tableau de bord');
  protected readonly today = new Intl.DateTimeFormat('fr-FR', {
    weekday: 'long', day: 'numeric', month: 'long', year: 'numeric'
  }).format(new Date());

  private readonly router = inject(Router);
  private readonly sub: Subscription;

  constructor() {
    this.section.set(this.labelFor(this.router.url));
    this.sub = this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe(e => {
      this.section.set(this.labelFor((e as NavigationEnd).urlAfterRedirects));
      this.open.set(false);
    });
  }

  ngOnDestroy(): void {
    this.sub.unsubscribe();
  }

  prepareRoute(outlet: RouterOutlet) {
    return outlet.isActivated ? 'enter' : '';
  }

  initials(username: string): string {
    return username.slice(0, 2).toUpperCase();
  }

  private labelFor(url: string): string {
    const path = url.split('?')[0];
    const match = SECTION_LABELS.filter(s => path === s.prefix || path.startsWith(s.prefix + '/'))
      .sort((a, b) => b.prefix.length - a.prefix.length)[0];
    return match?.label ?? 'Textile-Ary';
  }
}
