import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { OrderApi } from '../core/api';
import { Order } from '../core/models';
import { LabelPipe, PriorityBadge } from '../shared/shared';

@Component({
  selector: 'app-delayed',
  imports: [RouterLink, DatePipe, LabelPipe, PriorityBadge],
  template: `
    <div class="container">
      <div class="page-eyebrow">Pilotage · Vigilance</div>
      <h1 class="page-title mb-3">Retards de production</h1>

      <h2 class="h5 text-danger">Commandes en retard ({{ delayed().length }})</h2>
      <div class="table-responsive mb-4">
        <table class="table table-hover bg-white align-middle">
          <thead class="table-light">
            <tr><th>Numéro</th><th>Client</th><th>Priorité</th><th>Statut</th><th>Livraison prévue</th><th>Retard</th><th>Prévision</th><th></th></tr>
          </thead>
          <tbody>
            @for (o of delayed(); track o.id) {
              <tr>
                <td><span class="numero-commande">{{ o.numeroCommande }}</span></td>
                <td>{{ o.clientNom }}</td>
                <td><app-priority-badge [value]="o.priorite" /></td>
                <td>{{ o.statut | label }}</td>
                <td>{{ o.datePrevueLivraison | date: 'dd/MM/yyyy' }}</td>
                <td><span class="badge bg-danger">{{ o.retardJours }} j</span></td>
                <td>{{ o.dateLivraisonPrevisionnelle ? (o.dateLivraisonPrevisionnelle | date: 'dd/MM/yyyy') : '-' }}</td>
                <td><a [routerLink]="['/orders', o.id]" class="btn btn-sm btn-outline-primary">Voir</a></td>
              </tr>
            } @empty {
              <tr><td colspan="8" class="text-center text-muted">Aucune commande en retard.</td></tr>
            }
          </tbody>
        </table>
      </div>

      <h2 class="h5 text-warning">Commandes susceptibles d'être livrées en retard ({{ atRisk().length }})</h2>
      <p class="small text-muted">Date prévisionnelle de livraison (calculée à partir de l'avancement réel et des durées standard de chaque étape) postérieure à la date prévue, ou étape en cours dépassée.</p>
      <div class="table-responsive">
        <table class="table table-hover bg-white align-middle">
          <thead class="table-light">
            <tr><th>Numéro</th><th>Client</th><th>Priorité</th><th>Statut</th><th>Livraison prévue</th><th>Prévision</th><th>Retard prévu</th><th></th></tr>
          </thead>
          <tbody>
            @for (o of atRisk(); track o.id) {
              <tr>
                <td><span class="numero-commande">{{ o.numeroCommande }}</span></td>
                <td>{{ o.clientNom }}</td>
                <td><app-priority-badge [value]="o.priorite" /></td>
                <td>{{ o.statut | label }}</td>
                <td>{{ o.datePrevueLivraison | date: 'dd/MM/yyyy' }}</td>
                <td>{{ o.dateLivraisonPrevisionnelle ? (o.dateLivraisonPrevisionnelle | date: 'dd/MM/yyyy') : '-' }}</td>
                <td><span class="badge bg-warning text-dark">+{{ o.retardPrevisionnelJours ?? 0 }} j</span></td>
                <td><a [routerLink]="['/orders', o.id]" class="btn btn-sm btn-outline-primary">Voir</a></td>
              </tr>
            } @empty {
              <tr><td colspan="8" class="text-center text-muted">Aucune commande à risque.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class DelayedPage {
  private readonly api = inject(OrderApi);
  readonly delayed = signal<Order[]>([]);
  readonly atRisk = signal<Order[]>([]);

  constructor() {
    forkJoin({ d: this.api.delayed(), r: this.api.atRisk() }).subscribe(x => {
      this.delayed.set(x.d);
      this.atRisk.set(x.r);
    });
  }
}
