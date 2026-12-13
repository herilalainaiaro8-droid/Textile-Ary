import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UserApi } from '../core/api';
import { AppUser, Page } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { Pager } from '../shared/shared';

@Component({
  selector: 'app-users',
  imports: [RouterLink, FormsModule, Pager],
  template: `
    <div class="container">
      <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
        <div class="page-eyebrow">Administration · Accès</div>
        <h1 class="page-title mb-0">Utilisateurs</h1>
        </div>
        <a routerLink="/admin/users/new" class="btn btn-primary">+ Nouvel utilisateur</a>
      </div>
      <form class="row g-2 mb-3" (ngSubmit)="search()">
        <div class="col-md-4"><input type="text" name="username" class="form-control" placeholder="Rechercher un nom d'utilisateur" [(ngModel)]="username"/></div>
        <div class="col-md-2"><button type="submit" class="btn btn-outline-secondary w-100">Rechercher</button></div>
      </form>
      <div class="table-responsive">
        <table class="table table-hover bg-white align-middle">
          <thead class="table-light"><tr><th>Utilisateur</th><th>Rôle</th><th>Statut</th><th></th></tr></thead>
          <tbody>
            @for (u of page()?.content ?? []; track u.id) {
              <tr>
                <td>{{ u.username }}</td>
                <td><span class="badge bg-secondary">{{ u.role }}</span></td>
                <td>
                  @if (u.enabled) { <span class="badge bg-success">Actif</span> } @else { <span class="badge bg-danger">Désactivé</span> }
                </td>
                <td class="d-flex gap-1">
                  <a [routerLink]="['/admin/users', u.id, 'edit']" class="btn btn-sm btn-outline-secondary">Modifier</a>
                  <button type="button" class="btn btn-sm btn-outline-danger" (click)="remove(u)">Supprimer</button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="4" class="text-center text-muted">Aucun utilisateur.</td></tr>
            }
          </tbody>
        </table>
      </div>
      <app-pager [page]="page()" (pageChange)="goTo($event)" />
      <div class="small text-muted mt-2">
        Droits : ADMIN = configuration (utilisateurs, clients, produits) · MANAGER = gestion métier (commandes, qualité, livraison) ·
        OPERATOR = opérations de production (étapes) · USER = consultation.
      </div>
    </div>
  `
})
export class UsersPage {
  private readonly api = inject(UserApi);
  private readonly notify = inject(NotificationService);

  readonly page = signal<Page<AppUser> | null>(null);
  username = '';
  private current = 0;

  constructor() { this.load(); }

  search(): void { this.current = 0; this.load(); }
  goTo(p: number): void { this.current = p; this.load(); }
  private load(): void { this.api.search(this.username, this.current).subscribe(p => this.page.set(p)); }

  remove(u: AppUser): void {
    if (!confirm(`Supprimer l'utilisateur « ${u.username} » ?`)) { return; }
    this.api.delete(u.id).subscribe(() => { this.notify.success('Utilisateur supprimé.'); this.load(); });
  }
}
