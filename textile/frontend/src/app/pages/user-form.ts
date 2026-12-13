import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UserApi } from '../core/api';
import { ROLES, UserRequest } from '../core/models';
import { NotificationService } from '../core/notification.service';

@Component({
  selector: 'app-user-form',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="container" style="max-width:560px;">
      <div class="page-eyebrow">Administration · Accès</div>
      <h1 class="page-title mb-3">{{ id() ? "Modifier l'utilisateur" : 'Nouvel utilisateur' }}</h1>
      <form class="card p-4" (ngSubmit)="submit()" #f="ngForm">
        <div class="mb-3">
          <label class="form-label">Nom d'utilisateur</label>
          <input type="text" name="username" class="form-control" [(ngModel)]="user.username" required minlength="3" maxlength="50" pattern="^[A-Za-z0-9._-]+$"/>
        </div>
        <div class="mb-3">
          <label class="form-label">{{ id() ? 'Nouveau mot de passe (laisser vide pour ne pas changer)' : 'Mot de passe' }}</label>
          <input type="password" name="password" class="form-control" [(ngModel)]="password" [required]="!id()" minlength="6" maxlength="100" autocomplete="new-password"/>
        </div>
        <div class="mb-3">
          <label class="form-label">Rôle</label>
          <select name="role" class="form-select" [(ngModel)]="user.role" required>
            @for (r of roles; track r) { <option [value]="r">{{ r }}</option> }
          </select>
        </div>
        <div class="form-check mb-3">
          <input type="checkbox" name="enabled" class="form-check-input" id="enabled" [(ngModel)]="user.enabled"/>
          <label class="form-check-label" for="enabled">Compte actif</label>
        </div>
        <div>
          <button type="submit" class="btn btn-primary" [disabled]="f.invalid || saving()">Enregistrer</button>
          <a routerLink="/admin/users" class="btn btn-link">Annuler</a>
        </div>
      </form>
    </div>
  `
})
export class UserFormPage implements OnInit {
  readonly id = input<string>();
  private readonly api = inject(UserApi);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);

  readonly roles = ROLES;
  readonly saving = signal(false);
  user: UserRequest = { username: '', role: 'USER', enabled: true };
  password = '';

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.api.get(Number(id)).subscribe(u => {
        this.user = { username: u.username, role: u.role, enabled: u.enabled };
      });
    }
  }

  submit(): void {
    this.saving.set(true);
    const id = this.id();
    // Mot de passe vide = ne pas le changer : on l'omet (le backend refuse une chaîne vide de moins de 6 caractères).
    const body: UserRequest = { ...this.user, password: this.password ? this.password : null };
    const call = id ? this.api.update(Number(id), body) : this.api.create(body);
    call.subscribe({
      next: () => { this.notify.success(id ? 'Utilisateur modifié.' : 'Utilisateur créé.'); this.router.navigate(['/admin/users']); },
      error: () => this.saving.set(false)
    });
  }
}
