import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { OrderApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { Order, QualityStatus } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { LabelPipe, PriorityBadge } from '../shared/shared';

@Component({
  selector: 'app-quality',
  imports: [RouterLink, FormsModule, LabelPipe, PriorityBadge],
  template: `
    <div class="container">
      <div class="page-eyebrow">Production · Conformité</div>
      <h1 class="page-title mb-1">Contrôle qualité</h1>
      <p class="text-muted">Commandes dont la production est terminée et qui attendent un verdict, ou déclarées non conformes (livraison bloquée).</p>

      <div class="table-responsive">
        <table class="table table-hover bg-white align-middle">
          <thead class="table-light">
            <tr><th>Numéro</th><th>Client</th><th>Priorité</th><th>Quantité finie</th><th>Résultat</th><th>Remarques</th><th>Action</th></tr>
          </thead>
          <tbody>
            @for (o of orders(); track o.id) {
              <tr>
                <td><a class="numero-commande" [routerLink]="['/orders', o.id]">{{ o.numeroCommande }}</a></td>
                <td>{{ o.clientNom }}</td>
                <td><app-priority-badge [value]="o.priorite" /></td>
                <td>{{ o.quantiteProduite }} / {{ o.quantiteTotaleCommandee }}</td>
                <td><span class="badge" [class.bg-danger]="o.statusQualite === 'NON_CONFORME'"
                          [class.bg-warning]="o.statusQualite !== 'NON_CONFORME'" [class.text-dark]="o.statusQualite !== 'NON_CONFORME'">{{ o.statusQualite | label }}</span></td>
                <td>{{ o.remarquesQualite ?? '-' }}</td>
                @if (auth.hasAnyRole('ADMIN', 'MANAGER')) {
                  <td>
                    @if (o.statusQualite === 'EN_ATTENTE') {
                      <form class="d-flex gap-1" (ngSubmit)="validate(o)">
                        <select name="s" class="form-select form-select-sm" style="width:auto" [(ngModel)]="form(o).status">
                          <option value="CONFORME">Conforme</option>
                          <option value="NON_CONFORME">Non conforme</option>
                        </select>
                        <input type="text" name="r" maxlength="500" class="form-control form-control-sm" placeholder="Remarques" [(ngModel)]="form(o).remarques"/>
                        <button type="submit" class="btn btn-sm btn-warning" [disabled]="busy()">Valider</button>
                      </form>
                    }
                    @if (o.statusQualite === 'NON_CONFORME') {
                      <button type="button" class="btn btn-sm btn-danger" [disabled]="busy()" (click)="rework(o)">Lancer la reprise</button>
                    }
                  </td>
                } @else {
                  <td class="text-muted small">Réservé aux managers</td>
                }
              </tr>
            } @empty {
              <tr><td colspan="7" class="text-center text-muted">Aucune commande en attente de contrôle qualité.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class QualityPage {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(OrderApi);
  private readonly notify = inject(NotificationService);

  readonly orders = signal<Order[]>([]);
  readonly busy = signal(false);
  private readonly forms = new Map<number, { status: QualityStatus; remarques: string }>();

  constructor() { this.load(); }

  form(o: Order) {
    let f = this.forms.get(o.id);
    if (!f) { f = { status: 'CONFORME', remarques: '' }; this.forms.set(o.id, f); }
    return f;
  }

  private load(): void { this.api.qualityQueue().subscribe(l => this.orders.set(l)); }

  validate(o: Order): void {
    const f = this.form(o);
    this.busy.set(true);
    this.api.qualityControl(o.id, { status: f.status, remarques: f.remarques || null }).subscribe({
      next: () => { this.notify.success('Résultat du contrôle qualité enregistré.'); this.busy.set(false); this.load(); },
      error: () => this.busy.set(false)
    });
  }

  rework(o: Order): void {
    this.busy.set(true);
    this.api.rework(o.id).subscribe({
      next: () => { this.notify.success('Reprise de production lancée.'); this.busy.set(false); this.load(); },
      error: () => this.busy.set(false)
    });
  }
}
