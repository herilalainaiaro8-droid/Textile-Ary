import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ClientApi, OrderApi, ProductApi } from '../core/api';
import { Client, CreateOrderRequest, OrderLineRequest, PRIORITIES, Product } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { LabelPipe } from '../shared/shared';

@Component({
  selector: 'app-order-form',
  imports: [FormsModule, RouterLink, LabelPipe],
  template: `
    <div class="container" style="max-width:760px;">
      <div class="page-eyebrow">Pilotage · Création</div>
      <h1 class="page-title mb-3">Nouvelle commande</h1>
      <form class="card p-4" (ngSubmit)="submit()" #f="ngForm">
        <div class="mb-3">
          <label class="form-label" for="client">Client</label>
          <select id="client" name="clientId" class="form-select" [(ngModel)]="order.clientId" required>
            <option [ngValue]="null">-- Choisir un client --</option>
            @for (c of clients(); track c.id) { <option [ngValue]="c.id">{{ c.nom }}</option> }
          </select>
        </div>
        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label" for="date">Date prévue de livraison</label>
            <input id="date" type="date" name="datePrevueLivraison" class="form-control" [min]="today" [(ngModel)]="order.datePrevueLivraison" required/>
          </div>
          <div class="col-md-6 mb-3">
            <label class="form-label" for="prio">Priorité</label>
            <select id="prio" name="priorite" class="form-select" [(ngModel)]="order.priorite" required>
              @for (p of priorities; track p) { <option [value]="p">{{ p | label }}</option> }
            </select>
          </div>
        </div>

        <hr/>
        <div class="d-flex justify-content-between align-items-center mb-2">
          <h2 class="h6 mb-0">Lignes de commande (au moins une)</h2>
          <button type="button" class="btn btn-sm btn-outline-secondary" (click)="addLine()">+ Ajouter une ligne</button>
        </div>
        @for (l of order.lines; track l; let i = $index) {
          <div class="border rounded p-2 mb-2">
            <div class="d-flex justify-content-between small text-muted mb-1">
              <span>Ligne {{ i + 1 }}</span>
              @if (order.lines.length > 1) {
                <a href="javascript:void(0)" class="text-danger" (click)="removeLine(i)">Retirer</a>
              }
            </div>
            <div class="row g-2">
              <div class="col-md-4">
                <select class="form-select form-select-sm" [name]="'produit' + i" [(ngModel)]="l.productId" required>
                  <option [ngValue]="null">Produit</option>
                  @for (p of products(); track p.id) { <option [ngValue]="p.id">{{ p.nom }} ({{ p.reference }})</option> }
                </select>
              </div>
              <div class="col-md-2">
                <input type="number" min="1" class="form-control form-control-sm" placeholder="Qté" [name]="'qte' + i" [(ngModel)]="l.quantite" required/>
              </div>
              <div class="col-md-3">
                <input type="text" class="form-control form-control-sm" placeholder="Taille" [name]="'taille' + i" [(ngModel)]="l.taille" required/>
              </div>
              <div class="col-md-3">
                <input type="text" class="form-control form-control-sm" placeholder="Couleur" [name]="'couleur' + i" [(ngModel)]="l.couleur" required/>
              </div>
            </div>
          </div>
        }

        <div class="mt-2">
          <button type="submit" class="btn btn-primary" [disabled]="f.invalid || saving()">Créer la commande</button>
          <a routerLink="/orders" class="btn btn-link">Annuler</a>
        </div>
      </form>
    </div>
  `
})
export class OrderFormPage {
  private readonly orders = inject(OrderApi);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);

  readonly priorities = PRIORITIES;
  readonly clients = signal<Client[]>([]);
  readonly products = signal<Product[]>([]);
  readonly saving = signal(false);
  readonly today = new Date().toISOString().slice(0, 10);

  order: CreateOrderRequest = {
    clientId: null,
    datePrevueLivraison: '',
    priorite: 'NORMALE',
    lines: [this.emptyLine()]
  };

  constructor() {
    forkJoin({
      c: inject(ClientApi).search('', 0, 100),
      p: inject(ProductApi).search('', 0, 100)
    }).subscribe(r => {
      this.clients.set(r.c.content);
      this.products.set(r.p.content);
    });
  }

  addLine(): void { this.order.lines.push(this.emptyLine()); }
  removeLine(i: number): void { this.order.lines.splice(i, 1); }

  submit(): void {
    this.saving.set(true);
    this.orders.create(this.order).subscribe({
      next: o => {
        this.notify.success(`Commande ${o.numeroCommande} créée.`);
        this.router.navigate(['/orders', o.id]);
      },
      error: () => this.saving.set(false)
    });
  }

  private emptyLine(): OrderLineRequest {
    return { productId: null, quantite: null, taille: '', couleur: '' };
  }
}
