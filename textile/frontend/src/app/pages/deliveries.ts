import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { OrderApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { Order } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { ArPipe, PriorityBadge } from '../shared/shared';

@Component({
  selector: 'app-deliveries',
  imports: [RouterLink, DatePipe, ArPipe, PriorityBadge],
  template: `
    <div class="container">
      <div class="page-eyebrow">Production · Expédition</div>
      <h1 class="page-title mb-3">Gestion des livraisons</h1>

      <h2 class="h5">Prêtes à livrer ({{ ready().length }})</h2>
      <div class="table-responsive mb-4">
        <table class="table table-hover bg-white align-middle">
          <thead class="table-light">
            <tr><th>Numéro</th><th>Client</th><th>Priorité</th><th>Livraison prévue</th><th>Quantité</th><th>Montant</th><th></th></tr>
          </thead>
          <tbody>
            @for (o of ready(); track o.id) {
              <tr>
                <td><a class="numero-commande" [routerLink]="['/orders', o.id]">{{ o.numeroCommande }}</a></td>
                <td>{{ o.clientNom }}</td>
                <td><app-priority-badge [value]="o.priorite" /></td>
                <td>
                  {{ o.datePrevueLivraison | date: 'dd/MM/yyyy' }}
                  @if (o.enRetard) { <span class="badge bg-danger ms-1">retard {{ o.retardJours }} j</span> }
                </td>
                <td>{{ o.quantiteProduite }} / {{ o.quantiteTotaleCommandee }}</td>
                <td>{{ o.montantTotal | ar }}</td>
                <td>
                  @if (auth.hasAnyRole('ADMIN', 'MANAGER')) {
                    <button type="button" class="btn btn-sm btn-success" [disabled]="busy()" (click)="deliver(o)">Livrer</button>
                  }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="7" class="text-center text-muted">Aucune commande prête à livrer.</td></tr>
            }
          </tbody>
        </table>
      </div>

      <h2 class="h5">Dernières livraisons</h2>
      <div class="table-responsive">
        <table class="table table-hover bg-white align-middle">
          <thead class="table-light"><tr><th>Numéro</th><th>Client</th><th>Prévue</th><th>Livrée le</th><th>Écart</th><th>Montant</th></tr></thead>
          <tbody>
            @for (o of delivered(); track o.id) {
              <tr>
                <td><a class="numero-commande" [routerLink]="['/orders', o.id]">{{ o.numeroCommande }}</a></td>
                <td>{{ o.clientNom }}</td>
                <td>{{ o.datePrevueLivraison | date: 'dd/MM/yyyy' }}</td>
                <td>{{ o.dateLivraisonReelle | date: 'dd/MM/yyyy' }}</td>
                <td>
                  @if ((o.retardJours ?? 0) > 0) { <span class="badge bg-danger">+{{ o.retardJours }} j</span> }
                  @else { <span class="badge bg-success">à temps</span> }
                </td>
                <td>{{ o.montantTotal | ar }}</td>
              </tr>
            } @empty {
              <tr><td colspan="6" class="text-center text-muted">Aucune livraison enregistrée.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class DeliveriesPage {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(OrderApi);
  private readonly notify = inject(NotificationService);

  readonly ready = signal<Order[]>([]);
  readonly delivered = signal<Order[]>([]);
  readonly busy = signal(false);

  constructor() { this.load(); }

  private load(): void {
    forkJoin({ r: this.api.deliveryQueue(), d: this.api.delivered() }).subscribe(x => {
      this.ready.set(x.r);
      this.delivered.set(x.d);
    });
  }

  deliver(o: Order): void {
    this.busy.set(true);
    this.api.deliver(o.id).subscribe({
      next: () => { this.notify.success(`Commande ${o.numeroCommande} livrée.`); this.busy.set(false); this.load(); },
      error: () => this.busy.set(false)
    });
  }
}
