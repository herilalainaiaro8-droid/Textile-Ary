import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ClientApi } from '../core/api';
import { ClientRequest } from '../core/models';
import { NotificationService } from '../core/notification.service';

@Component({
  selector: 'app-client-form',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="container" style="max-width:560px;">
      <div class="page-eyebrow">Catalogue · Clients</div>
      <h1 class="page-title mb-3">{{ id() ? 'Modifier le client' : 'Nouveau client' }}</h1>
      <form class="card p-4" (ngSubmit)="submit()" #f="ngForm">
        <div class="mb-3">
          <label class="form-label">Nom</label>
          <input type="text" name="nom" class="form-control" [(ngModel)]="client.nom" required minlength="2" maxlength="100"/>
        </div>
        <div class="mb-3">
          <label class="form-label">Email</label>
          <input type="email" name="email" class="form-control" [(ngModel)]="client.email" required email/>
        </div>
        <div class="mb-3">
          <label class="form-label">Téléphone</label>
          <input type="text" name="telephone" class="form-control" placeholder="0331234567" [(ngModel)]="client.telephone" required pattern="^(0|\\+261)(32|33|34|37|38)\\d{7}$"/>
          <div class="form-text">Numéro malgache : 032, 033, 034, 037 ou 038 (ou +261).</div>
        </div>
        <div class="mb-3">
          <label class="form-label">Adresse</label>
          <input type="text" name="adresse" class="form-control" maxlength="255" [(ngModel)]="client.adresse"/>
        </div>
        <div>
          <button type="submit" class="btn btn-primary" [disabled]="f.invalid || saving()">Enregistrer</button>
          <a routerLink="/clients" class="btn btn-link">Annuler</a>
        </div>
      </form>
    </div>
  `
})
export class ClientFormPage implements OnInit {
  /** Paramètre de route :id (absent en création). */
  readonly id = input<string>();
  private readonly api = inject(ClientApi);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);

  readonly saving = signal(false);
  client: ClientRequest = { nom: '', email: '', telephone: '', adresse: '' };

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.api.get(Number(id)).subscribe(c => {
        this.client = { nom: c.nom, email: c.email, telephone: c.telephone, adresse: c.adresse ?? '' };
      });
    }
  }

  submit(): void {
    this.saving.set(true);
    const id = this.id();
    const call = id ? this.api.update(Number(id), this.client) : this.api.create(this.client);
    call.subscribe({
      next: () => { this.notify.success(id ? 'Client modifié.' : 'Client créé.'); this.router.navigate(['/clients']); },
      error: () => this.saving.set(false)
    });
  }
}
