import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { OrderApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { ORDER_STATUSES, Order, OrderFilters, Page, PRIORITIES } from '../core/models';
import { LabelPipe, Pager } from '../shared/shared';

@Component({
  selector: 'app-orders-list',
  imports: [RouterLink, FormsModule, DatePipe, LabelPipe, Pager],
  template: `
    <div class="container">
      <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
        <div class="page-eyebrow">Pilotage · Registre</div>
        <h1 class="page-title mb-0">Commandes</h1>
        </div>
        @if (auth.hasAnyRole('ADMIN', 'MANAGER')) {
          <a routerLink="/orders/new" class="btn btn-primary">+ Nouvelle commande</a>
        }
      </div>

      <form class="row g-2 mb-3" (ngSubmit)="apply()">
        <div class="col-md-3">
          <select name="status" class="form-select" [(ngModel)]="filters.status">
            <option value="">Tous les statuts</option>
            @for (s of statuses; track s) { <option [value]="s">{{ s | label }}</option> }
          </select>
        </div>
        <div class="col-md-3">
          <select name="priority" class="form-select" [(ngModel)]="filters.priority">
            <option value="">Toutes les priorités</option>
            @for (p of priorities; track p) { <option [value]="p">{{ p | label }}</option> }
          </select>
        </div>
        <div class="col-md-3">
          <input type="text" name="numero" class="form-control" placeholder="Numéro de commande" [(ngModel)]="filters.numero"/>
        </div>
        <div class="col-md-3">
          <input type="date" name="livraisonDu" class="form-control" [(ngModel)]="filters.livraisonDu" title="Livraison prévue à partir du"/>
        </div>
        <div class="col-md-3">
          <input type="date" name="livraisonAu" class="form-control" [(ngModel)]="filters.livraisonAu" title="Livraison prévue jusqu'au"/>
        </div>
        <div class="col-md-2">
          <select name="sort" class="form-select" [(ngModel)]="filters.sort">
            <option value="dateCommande">Tri : date commande</option>
            <option value="datePrevueLivraison">Tri : livraison prévue</option>
            <option value="numeroCommande">Tri : numéro</option>
          </select>
        </div>
        <div class="col-md-2">
          <select name="dir" class="form-select" [(ngModel)]="filters.dir">
            <option value="desc">Décroissant</option>
            <option value="asc">Croissant</option>
          </select>
        </div>
        <div class="col-md-2">
          <button type="submit" class="btn btn-outline-secondary w-100">Filtrer</button>
        </div>
      </form>

      <div class="table-responsive">
        <table class="table table-hover bg-white align-middle">
          <thead class="table-light">
            <tr><th>Numéro</th><th>Client</th><th>Date commande</th><th>Livraison prévue</th><th>Prévision</th><th>Priorité</th><th>Statut</th><th></th></tr>
          </thead>
          <tbody>
            @for (o of page()?.content ?? []; track o.id) {
              <tr>
                <td><span class="numero-commande">{{ o.numeroCommande }}</span></td>
                <td>{{ o.clientNom }}</td>
                <td>{{ o.dateCommande | date: 'dd/MM/yyyy' }}</td>
                <td>{{ o.datePrevueLivraison | date: 'dd/MM/yyyy' }}</td>
                <td>
                  {{ o.dateLivraisonPrevisionnelle ? (o.dateLivraisonPrevisionnelle | date: 'dd/MM/yyyy') : '-' }}
                  @if (o.risqueRetard) { <span class="badge bg-warning text-dark ms-1">à risque</span> }
                </td>
                <td>{{ o.priorite | label }}</td>
                <td>
                  {{ o.statut | label }}
                  @if (o.enRetard) { <span class="badge bg-danger ms-1">retard</span> }
                </td>
                <td><a [routerLink]="['/orders', o.id]" class="btn btn-sm btn-outline-primary">Voir</a></td>
              </tr>
            } @empty {
              <tr><td colspan="8" class="text-center text-muted">{{ loading() ? 'Chargement…' : 'Aucune commande.' }}</td></tr>
            }
          </tbody>
        </table>
      </div>
      <app-pager [page]="page()" (pageChange)="goTo($event)" />
    </div>
  `
})
export class OrdersListPage {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(OrderApi);

  readonly statuses = ORDER_STATUSES;
  readonly priorities = PRIORITIES;
  readonly page = signal<Page<Order> | null>(null);
  readonly loading = signal(true);

  filters: OrderFilters = { status: '', priority: '', numero: '', livraisonDu: '', livraisonAu: '', sort: 'dateCommande', dir: 'desc', page: 0 };

  constructor() { this.load(); }

  apply(): void { this.filters.page = 0; this.load(); }
  goTo(p: number): void { this.filters.page = p; this.load(); }

  private load(): void {
    this.loading.set(true);
    this.api.search(this.filters).subscribe({
      next: p => { this.page.set(p); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }
}
