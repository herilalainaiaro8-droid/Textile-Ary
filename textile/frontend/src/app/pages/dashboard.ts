import { Component, computed, inject, signal } from '@angular/core';
import { KeyValuePipe, DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { OrderApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { Order, OrderStatistics } from '../core/models';
import { LabelPipe, PriorityBadge, keepOrder } from '../shared/shared';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, DatePipe, KeyValuePipe, LabelPipe, PriorityBadge],
  template: `
    <div class="container">
      <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
        <div>
          <div class="page-eyebrow">Pilotage · Production</div>
          <h1 class="page-title mb-0">Tableau de bord de production</h1>
          <p class="page-subtitle mb-0">Vue d'ensemble des commandes, des retards et de la charge des étapes.</p>
        </div>
        @if (auth.hasAnyRole('ADMIN', 'MANAGER')) {
          <a routerLink="/orders/new" class="btn btn-primary">+ Nouvelle commande</a>
        }
      </div>

      @if (loading()) {
        <p class="text-muted">Chargement…</p>
      } @else {
        <div class="row g-3 mb-4">
          <div class="col-sm-6 col-xl-3 card-stagger"><div class="card stat-card p-3">
            <div class="stat-top"><span class="stat-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="6" cy="6" r="3"/><circle cx="6" cy="18" r="3"/><path d="M20 4 8.1 15.9M14.5 14.5 20 20M8.1 8.1 12 12"/></svg></span>
              <span class="stat-label">Commandes en cours</span></div>
            <div class="stat-value">{{ orders().length }}</div>
          </div></div>
          <div class="col-sm-6 col-xl-3 card-stagger"><div class="card stat-card stat-danger p-3">
            <div class="stat-top"><span class="stat-icon danger"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3.2 2"/></svg></span>
              <span class="stat-label">Commandes en retard</span></div>
            <div class="stat-value">{{ delayed().length }}</div>
          </div></div>
          <div class="col-sm-6 col-xl-3 card-stagger"><div class="card stat-card p-3">
            <div class="stat-top"><span class="stat-icon gold"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M13 2 4.5 13.5H11L9.5 22 18 10.5h-6.5L13 2z"/></svg></span>
              <span class="stat-label">Commandes urgentes</span></div>
            <div class="stat-value">{{ urgentCount() }}</div>
          </div></div>
          <div class="col-sm-6 col-xl-3 card-stagger"><div class="card stat-card p-3">
            <div class="stat-top"><span class="stat-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3 2.5 20h19L12 3z"/><path d="M12 10v4M12 17h.01"/></svg></span>
              <span class="stat-label">À risque de retard</span></div>
            <div class="stat-value">{{ riskCount() }}</div>
          </div></div>
        </div>

        <h2 class="h5">Charge de l'atelier (commandes par étape en cours)</h2>
        <div class="row g-2 mb-4">
          @for (e of stats()?.chargeParEtape | keyvalue: keepOrder; track e.key) {
            <div class="col-6 col-md-3"><div class="card p-2 text-center">
              <div class="fs-4 fw-bold">{{ e.value }}</div>
              <div class="small text-muted">{{ e.key | label }}</div>
            </div></div>
          }
        </div>

        <h2 class="h5">Commandes en cours (triées par priorité)</h2>
        <div class="table-responsive mb-4">
          <table class="table table-hover bg-white align-middle">
            <thead class="table-light">
              <tr><th>Numéro</th><th>Client</th><th>Priorité</th><th>Statut</th><th>Livraison prévue</th><th>Prévision</th><th></th></tr>
            </thead>
            <tbody>
              @for (o of orders(); track o.id) {
                <tr>
                  <td><span class="numero-commande">{{ o.numeroCommande }}</span></td>
                  <td>{{ o.clientNom }}</td>
                  <td><app-priority-badge [value]="o.priorite" /></td>
                  <td>{{ o.statut | label }}</td>
                  <td>
                    {{ o.datePrevueLivraison | date: 'dd/MM/yyyy' }}
                    @if (o.risqueRetard) { <span class="badge bg-warning text-dark ms-1">à risque</span> }
                  </td>
                  <td>{{ o.dateLivraisonPrevisionnelle ? (o.dateLivraisonPrevisionnelle | date: 'dd/MM/yyyy') : '-' }}</td>
                  <td><a [routerLink]="['/orders', o.id]" class="btn btn-sm btn-outline-primary">Voir</a></td>
                </tr>
              } @empty {
                <tr><td colspan="7" class="text-center text-muted">Aucune commande en cours.</td></tr>
              }
            </tbody>
          </table>
        </div>

        <h2 class="h5 text-warning">Commandes susceptibles d'être livrées en retard</h2>
        <div class="table-responsive mb-4">
          <table class="table table-hover bg-white align-middle">
            <thead class="table-light"><tr><th>Numéro</th><th>Client</th><th>Livraison prévue</th><th>Prévision</th><th>Retard prévu</th><th></th></tr></thead>
            <tbody>
              @for (o of atRisk(); track o.id) {
                <tr>
                  <td><span class="numero-commande">{{ o.numeroCommande }}</span></td>
                  <td>{{ o.clientNom }}</td>
                  <td>{{ o.datePrevueLivraison | date: 'dd/MM/yyyy' }}</td>
                  <td>{{ o.dateLivraisonPrevisionnelle ? (o.dateLivraisonPrevisionnelle | date: 'dd/MM/yyyy') : '-' }}</td>
                  <td><span class="badge bg-warning text-dark">{{ (o.retardPrevisionnelJours ?? 0) > 0 ? '+' + o.retardPrevisionnelJours + ' j' : 'étape dépassée' }}</span></td>
                  <td><a [routerLink]="['/orders', o.id]" class="btn btn-sm btn-outline-primary">Voir</a></td>
                </tr>
              } @empty {
                <tr><td colspan="6" class="text-center text-muted">Aucune commande à risque.</td></tr>
              }
            </tbody>
          </table>
        </div>

        <h2 class="h5 text-danger">Commandes en retard</h2>
        <div class="table-responsive">
          <table class="table table-hover bg-white align-middle">
            <thead class="table-light"><tr><th>Numéro</th><th>Client</th><th>Livraison prévue</th><th>Retard</th><th></th></tr></thead>
            <tbody>
              @for (o of delayed(); track o.id) {
                <tr>
                  <td><span class="numero-commande">{{ o.numeroCommande }}</span></td>
                  <td>{{ o.clientNom }}</td>
                  <td>{{ o.datePrevueLivraison | date: 'dd/MM/yyyy' }}</td>
                  <td><span class="badge bg-danger">{{ o.retardJours }} j</span></td>
                  <td><a [routerLink]="['/orders', o.id]" class="btn btn-sm btn-outline-primary">Voir</a></td>
                </tr>
              } @empty {
                <tr><td colspan="5" class="text-center text-muted">Aucune commande en retard.</td></tr>
              }
            </tbody>
          </table>
        </div>
      }
    </div>
  `
})
export class DashboardPage {
  protected readonly auth = inject(AuthService);
  protected readonly keepOrder = keepOrder;
  private readonly api = inject(OrderApi);

  readonly loading = signal(true);
  readonly orders = signal<Order[]>([]);
  readonly delayed = signal<Order[]>([]);
  readonly atRisk = signal<Order[]>([]);
  readonly stats = signal<OrderStatistics | null>(null);

  readonly urgentCount = computed(() => this.orders().filter(o => o.priorite === 'URGENTE' || o.priorite === 'TRES_URGENTE').length);
  readonly riskCount = computed(() => this.orders().filter(o => o.risqueRetard).length);

  constructor() {
    forkJoin({
      orders: this.api.dashboard(),
      delayed: this.api.delayed(),
      atRisk: this.api.atRisk(),
      stats: this.api.statistics()
    }).subscribe({
      next: r => {
        this.orders.set(r.orders);
        this.delayed.set(r.delayed);
        this.atRisk.set(r.atRisk);
        this.stats.set(r.stats);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }
}
