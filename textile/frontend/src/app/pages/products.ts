import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ProductApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { Page, Product } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { ArPipe, Pager } from '../shared/shared';

@Component({
  selector: 'app-products',
  imports: [RouterLink, FormsModule, Pager, ArPipe],
  template: `
    <div class="container">
      <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
        <div class="page-eyebrow">Catalogue · Produits</div>
        <h1 class="page-title mb-0">Produits textiles</h1>
        </div>
        <a routerLink="/products/new" class="btn btn-primary">+ Nouveau produit</a>
      </div>
      <form class="row g-2 mb-3" (ngSubmit)="search()">
        <div class="col-md-4"><input type="text" name="q" class="form-control" placeholder="Rechercher un produit" [(ngModel)]="q"/></div>
        <div class="col-md-2"><button type="submit" class="btn btn-outline-secondary w-100">Rechercher</button></div>
      </form>
      <div class="table-responsive">
        <table class="table table-hover bg-white align-middle">
          <thead class="table-light"><tr><th>Référence</th><th>Nom</th><th>Type de tissu</th><th>Prix unitaire</th><th></th></tr></thead>
          <tbody>
            @for (p of page()?.content ?? []; track p.id) {
              <tr>
                <td>{{ p.reference }}</td><td>{{ p.nom }}</td><td>{{ p.typeTissu }}</td><td>{{ p.prixUnitaire | ar }}</td>
                <td class="d-flex gap-1">
                  <a [routerLink]="['/products', p.id, 'edit']" class="btn btn-sm btn-outline-secondary">Modifier</a>
                  @if (auth.hasAnyRole('ADMIN')) {
                    <button type="button" class="btn btn-sm btn-outline-danger" (click)="remove(p)">Supprimer</button>
                  }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="5" class="text-center text-muted">Aucun produit.</td></tr>
            }
          </tbody>
        </table>
      </div>
      <app-pager [page]="page()" (pageChange)="goTo($event)" />
    </div>
  `
})
export class ProductsPage {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(ProductApi);
  private readonly notify = inject(NotificationService);

  readonly page = signal<Page<Product> | null>(null);
  q = '';
  private current = 0;

  constructor() { this.load(); }

  search(): void { this.current = 0; this.load(); }
  goTo(p: number): void { this.current = p; this.load(); }
  private load(): void { this.api.search(this.q, this.current).subscribe(p => this.page.set(p)); }

  remove(p: Product): void {
    if (!confirm(`Supprimer le produit « ${p.nom} » ?`)) { return; }
    this.api.delete(p.id).subscribe(() => { this.notify.success('Produit supprimé.'); this.load(); });
  }
}
