import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ProductApi } from '../core/api';
import { ProductRequest } from '../core/models';
import { NotificationService } from '../core/notification.service';

@Component({
  selector: 'app-product-form',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="container" style="max-width:560px;">
      <div class="page-eyebrow">Catalogue · Produits</div>
      <h1 class="page-title mb-3">{{ id() ? 'Modifier le produit' : 'Nouveau produit' }}</h1>
      <form class="card p-4" (ngSubmit)="submit()" #f="ngForm">
        <div class="mb-3">
          <label class="form-label">Référence</label>
          <input type="text" name="reference" class="form-control" [(ngModel)]="product.reference" required/>
        </div>
        <div class="mb-3">
          <label class="form-label">Nom</label>
          <input type="text" name="nom" class="form-control" [(ngModel)]="product.nom" required/>
        </div>
        <div class="mb-3">
          <label class="form-label">Type de tissu</label>
          <input type="text" name="typeTissu" class="form-control" [(ngModel)]="product.typeTissu" required/>
        </div>
        <div class="mb-3">
          <label class="form-label">Prix unitaire (Ar)</label>
          <input type="number" step="0.01" min="0.01" name="prix" class="form-control" [(ngModel)]="product.prixUnitaire" required/>
        </div>
        <div>
          <button type="submit" class="btn btn-primary" [disabled]="f.invalid || saving()">Enregistrer</button>
          <a routerLink="/products" class="btn btn-link">Annuler</a>
        </div>
      </form>
    </div>
  `
})
export class ProductFormPage implements OnInit {
  readonly id = input<string>();
  private readonly api = inject(ProductApi);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);

  readonly saving = signal(false);
  product: ProductRequest = { reference: '', nom: '', typeTissu: '', prixUnitaire: null };

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.api.get(Number(id)).subscribe(p => {
        this.product = { reference: p.reference, nom: p.nom, typeTissu: p.typeTissu, prixUnitaire: p.prixUnitaire };
      });
    }
  }

  submit(): void {
    this.saving.set(true);
    const id = this.id();
    const call = id ? this.api.update(Number(id), this.product) : this.api.create(this.product);
    call.subscribe({
      next: () => { this.notify.success(id ? 'Produit modifié.' : 'Produit créé.'); this.router.navigate(['/products']); },
      error: () => this.saving.set(false)
    });
  }
}
