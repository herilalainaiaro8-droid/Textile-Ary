import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ClientApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { Client, Page } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { Pager } from '../shared/shared';

@Component({
  selector: 'app-clients',
  imports: [RouterLink, FormsModule, Pager],
  template: `
    <div class="container">
      <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
        <div class="page-eyebrow">Catalogue · Clients</div>
        <h1 class="page-title mb-0">Clients</h1>
        </div>
        <a routerLink="/clients/new" class="btn btn-primary">+ Nouveau client</a>
      </div>
      <form class="row g-2 mb-3" (ngSubmit)="search()">
        <div class="col-md-4"><input type="text" name="nom" class="form-control" placeholder="Rechercher un client" [(ngModel)]="nom"/></div>
        <div class="col-md-2"><button type="submit" class="btn btn-outline-secondary w-100">Rechercher</button></div>
      </form>
      <div class="table-responsive">
        <table class="table table-hover bg-white align-middle">
          <thead class="table-light"><tr><th>Nom</th><th>Email</th><th>Téléphone</th><th>Adresse</th><th>Commandes</th><th></th></tr></thead>
          <tbody>
            @for (c of page()?.content ?? []; track c.id) {
              <tr>
                <td>{{ c.nom }}</td><td>{{ c.email }}</td><td>{{ c.telephone }}</td><td>{{ c.adresse }}</td><td>{{ c.nombreCommandes }}</td>
                <td class="d-flex gap-1">
                  <a [routerLink]="['/clients', c.id, 'edit']" class="btn btn-sm btn-outline-secondary">Modifier</a>
                  @if (auth.hasAnyRole('ADMIN')) {
                    <button type="button" class="btn btn-sm btn-outline-danger" (click)="remove(c)">Supprimer</button>
                  }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="6" class="text-center text-muted">Aucun client.</td></tr>
            }
          </tbody>
        </table>
      </div>
      <app-pager [page]="page()" (pageChange)="goTo($event)" />
    </div>
  `
})
export class ClientsPage {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(ClientApi);
  private readonly notify = inject(NotificationService);

  readonly page = signal<Page<Client> | null>(null);
  nom = '';
  private current = 0;

  constructor() { this.load(); }

  search(): void { this.current = 0; this.load(); }
  goTo(p: number): void { this.current = p; this.load(); }
  private load(): void { this.api.search(this.nom, this.current).subscribe(p => this.page.set(p)); }

  remove(c: Client): void {
    if (!confirm(`Supprimer le client « ${c.nom} » ?`)) { return; }
    this.api.delete(c.id).subscribe(() => { this.notify.success('Client supprimé.'); this.load(); });
  }
}
