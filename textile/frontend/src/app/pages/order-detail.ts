import { Component, effect, inject, input, signal, untracked } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { OrderApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { Order, PRIORITIES, ProductionStep, QualityStatus } from '../core/models';
import { NotificationService } from '../core/notification.service';
import { ArPipe, LabelPipe } from '../shared/shared';

interface StepForm { quantiteTraitee: number | null; responsable: string; commentaire: string; }

@Component({
  selector: 'app-order-detail',
  imports: [RouterLink, FormsModule, DatePipe, LabelPipe, ArPipe],
  template: `
    <div class="container">
      @if (order(); as o) {
        <div class="d-flex justify-content-between align-items-center mb-3">
          <div>
            <div class="page-eyebrow">Pilotage · Fiche commande</div>
            <h1 class="page-title mb-0">Commande {{ o.numeroCommande }}</h1>
            <div class="text-muted">{{ o.clientNom }}</div>
          </div>
          <div class="text-end">
            <span class="badge fs-6"
                  [class.bg-success]="o.statut === 'LIVREE'"
                  [class.bg-secondary]="o.statut === 'ANNULEE'"
                  [class.bg-danger]="o.statut !== 'LIVREE' && o.statut !== 'ANNULEE' && o.enRetard"
                  [class.bg-primary]="o.statut !== 'LIVREE' && o.statut !== 'ANNULEE' && !o.enRetard">{{ o.statut | label }}</span>
            @if (o.enRetard) { <div class="text-danger small mt-1">En retard de {{ o.retardJours }} jour(s)</div> }
            @if (o.risqueRetard) {
              <div class="text-warning small mt-1">À risque de retard@if ((o.retardPrevisionnelJours ?? 0) > 0) { (prévision : +{{ o.retardPrevisionnelJours }} j)}</div>
            }
            @if (o.statut === 'LIVREE' && (o.retardJours ?? 0) > 0) {
              <div class="text-danger small mt-1">Livrée avec {{ o.retardJours }} jour(s) de retard</div>
            }
          </div>
        </div>

        @for (a of o.alertes; track $index) { <div class="alert alert-warning py-2 mb-2">{{ a }}</div> }

        <div class="row g-3 mb-4">
          <div class="col-md-3"><div class="info-tile">
            <div class="info-label">Priorité</div><div class="info-value">{{ o.priorite | label }}</div></div></div>
          <div class="col-md-3"><div class="info-tile">
            <div class="info-label">Commande → livraison prévue</div>
            <div class="info-value">{{ o.dateCommande | date: 'dd/MM/yyyy' }} → {{ o.datePrevueLivraison | date: 'dd/MM/yyyy' }}</div>
            @if (o.dureePrevueJours !== null) { <div class="small text-muted">Durée prévue : {{ o.dureePrevueJours }} j</div> }
          </div></div>
          <div class="col-md-3"><div class="info-tile">
            <div class="info-label">{{ o.statut === 'LIVREE' ? 'Livrée le' : 'Livraison prévisionnelle' }}</div>
            <div class="info-value">
              @if (o.statut === 'LIVREE') { {{ o.dateLivraisonReelle | date: 'dd/MM/yyyy' }} }
              @else { {{ o.dateLivraisonPrevisionnelle ? (o.dateLivraisonPrevisionnelle | date: 'dd/MM/yyyy') : '-' }} }
            </div>
            @if (o.dureeReelleJours !== null) { <div class="small text-muted">Durée écoulée : {{ o.dureeReelleJours }} j</div> }
          </div></div>
          <div class="col-md-3"><div class="info-tile">
            <div class="info-label">Contrôle qualité</div>
            <div class="info-value">{{ o.statusQualite | label }}</div>
            @if (o.remarquesQualite) { <div class="small text-muted">{{ o.remarquesQualite }}</div> }
          </div></div>
        </div>

        <h2 class="h5">Workflow de production</h2>
        <div class="d-flex flex-wrap align-items-stretch gap-2 mb-2">
          @for (s of o.steps; track s.id; let i = $index) {
            <div class="step-pill"
                 [class.termine]="s.stepStatus === 'TERMINEE'"
                 [class.encours]="s.stepStatus === 'EN_COURS'"
                 [class.bloque]="s.stepStatus === 'BLOQUEE'">
              <div class="step-dot"></div>
              <div>
                <div class="fw-bold"><span class="step-index">{{ i + 1 }}.</span>{{ s.stepType | label }}</div>
                <div class="small text-muted">{{ s.stepStatus | label }}</div>
                @if ((s.quantiteTraitee ?? 0) > 0) { <div class="small">{{ s.quantiteTraitee }} unités</div> }
                @if ((s.ecartQuantite ?? 0) > 0) { <div class="small text-warning">perte : {{ s.ecartQuantite }}</div> }
                @if (s.enRetard) { <div class="small text-danger">en retard</div> }
              </div>
            </div>
          }
        </div>
        <div class="small text-muted mb-3">Une étape ne peut démarrer que lorsque la précédente est terminée (étape bloquée tant que ce n'est pas le cas).</div>

        <div class="table-responsive mb-4">
          <table class="table table-sm bg-white align-middle">
            <thead class="table-light">
              <tr><th>Étape</th><th>Statut</th><th>Responsable</th><th>Début</th><th>Fin prévue</th><th>Fin réelle</th><th>Durée prévue / réelle</th><th>Qté</th><th>Commentaire</th></tr>
            </thead>
            <tbody>
              @for (s of o.steps; track s.id) {
                <tr>
                  <td class="fw-bold">{{ s.stepType | label }}</td>
                  <td>{{ s.stepStatus | label }}</td>
                  <td>{{ s.responsable ?? '-' }}</td>
                  <td>{{ s.dateDebut ? (s.dateDebut | date: 'dd/MM HH:mm') : '-' }}</td>
                  <td>
                    {{ s.dateFinPrevue ? (s.dateFinPrevue | date: 'dd/MM HH:mm') : '-' }}
                    @if (s.enRetard) { <span class="badge bg-danger ms-1">retard</span> }
                  </td>
                  <td>{{ s.dateFinReelle ? (s.dateFinReelle | date: 'dd/MM HH:mm') : '-' }}</td>
                  <td>{{ s.dureePrevueJours !== null ? s.dureePrevueJours + ' j' : '-' }} / {{ s.dureeReelleJours !== null ? s.dureeReelleJours + ' j' : '-' }}</td>
                  <td>{{ s.quantiteTraitee }}</td>
                  <td>{{ s.commentaire ?? '' }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>

        <div class="row g-3">
          <div class="col-md-6">
            <div class="card p-3 h-100">
              <h3 class="h6">Lignes de commande</h3>
              <table class="table table-sm">
                <thead><tr><th>Produit</th><th>Taille</th><th>Couleur</th><th>Qté</th><th>Produite</th><th class="text-end">Prix unit.</th></tr></thead>
                <tbody>
                  @for (l of o.lignes; track l.id) {
                    <tr>
                      <td>{{ l.produitNom }}</td><td>{{ l.taille }}</td><td>{{ l.couleur }}</td>
                      <td>{{ l.quantite }}</td><td>{{ l.quantiteProduite }}</td>
                      <td class="text-end">{{ l.prixUnitaire | ar: false }}</td>
                    </tr>
                  }
                </tbody>
              </table>
              <div class="small text-muted">
                Commandées : {{ o.quantiteTotaleCommandee }} unités · produites : {{ o.quantiteProduite }} ·
                montant : <strong>{{ o.montantTotal | ar }}</strong>
              </div>
            </div>
          </div>

          @if (auth.hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')) {
            <div class="col-md-6">
              <div class="card action-panel p-3 h-100">
                <h3 class="h6">Actions</h3>

                @if (o.statut === 'CREEE') {
                  <button type="button" class="btn btn-primary w-100 mb-3" [disabled]="busy()" (click)="run(api.startProduction(o.id), 'Production démarrée.')">Démarrer la production</button>
                }

                @if (auth.hasAnyRole('ADMIN', 'OPERATOR') && o.statut === 'EN_PRODUCTION') {
                  @for (s of o.steps; track s.id) {
                    @if (s.stepStatus === 'EN_COURS') {
                      <form class="border rounded p-2 mb-3" (ngSubmit)="completeStep(o, s)" #sf="ngForm">
                        <div class="fw-bold mb-2">Terminer l'étape : {{ s.stepType | label }}</div>
                        <div class="mb-2">
                          <label class="form-label small">Quantité traitée</label>
                          <input type="number" min="0" name="qte" class="form-control form-control-sm" [(ngModel)]="stepForm(s).quantiteTraitee" required/>
                        </div>
                        <div class="mb-2">
                          <label class="form-label small">Responsable</label>
                          <select name="resp" class="form-select form-select-sm" [(ngModel)]="stepForm(s).responsable" required>
                            <option value="" disabled>Choisir un responsable</option>
                            @for (nom of responsables(); track nom) { <option [value]="nom">{{ nom }}</option> }
                          </select>
                        </div>
                        <div class="mb-2">
                          <label class="form-label small">Commentaire (optionnel)</label>
                          <input type="text" name="com" maxlength="255" class="form-control form-control-sm" [(ngModel)]="stepForm(s).commentaire"/>
                        </div>
                        <button type="submit" class="btn btn-sm btn-success w-100" [disabled]="sf.invalid || busy()">Valider l'étape</button>
                      </form>
                    }
                  }
                }

                @if (auth.hasAnyRole('ADMIN', 'MANAGER')) {
                  @if (o.statut === 'CONTROLE_QUALITE' && o.statusQualite === 'EN_ATTENTE') {
                    <form class="border rounded p-2 mb-3" (ngSubmit)="applyQuality(o)">
                      <div class="fw-bold mb-2">Résultat du contrôle qualité</div>
                      <select name="qs" class="form-select form-select-sm mb-2" [(ngModel)]="qc.status" required>
                        <option value="CONFORME">Conforme</option>
                        <option value="NON_CONFORME">Non conforme</option>
                      </select>
                      <input type="text" name="qr" maxlength="500" class="form-control form-control-sm mb-2" placeholder="Remarques (optionnel)" [(ngModel)]="qc.remarques"/>
                      <button type="submit" class="btn btn-sm btn-warning w-100" [disabled]="busy()">Enregistrer le résultat</button>
                    </form>
                  }

                  @if (o.statut === 'CONTROLE_QUALITE' && o.statusQualite === 'NON_CONFORME') {
                    <div class="border border-danger rounded p-2 mb-3">
                      <div class="fw-bold mb-1 text-danger">Commande non conforme : livraison bloquée</div>
                      <div class="small text-muted mb-2">Relancer la finition puis repasser le contrôle qualité.</div>
                      <button type="button" class="btn btn-sm btn-danger w-100" [disabled]="busy()" (click)="run(api.rework(o.id), 'Reprise de production lancée.')">Lancer une reprise de production</button>
                    </div>
                  }

                  @if (o.statut === 'PRETE_A_LIVRER') {
                    <button type="button" class="btn btn-success w-100 mb-3" [disabled]="busy()" (click)="run(api.deliver(o.id), 'Commande livrée.')">Marquer comme livrée</button>
                  }

                  @if (o.statut !== 'LIVREE' && o.statut !== 'ANNULEE') {
                    <form class="border rounded p-2 mb-3" (ngSubmit)="update(o)">
                      <div class="fw-bold mb-2">Modifier la commande</div>
                      <div class="row g-2 mb-2">
                        <div class="col-6">
                          <label class="form-label small">Livraison prévue</label>
                          <input type="date" name="dp" class="form-control form-control-sm" [(ngModel)]="edit.datePrevueLivraison" required/>
                        </div>
                        <div class="col-6">
                          <label class="form-label small">Priorité</label>
                          <select name="pr" class="form-select form-select-sm" [(ngModel)]="edit.priorite" required>
                            @for (p of priorities; track p) { <option [value]="p">{{ p | label }}</option> }
                          </select>
                        </div>
                      </div>
                      <button type="submit" class="btn btn-sm btn-outline-primary w-100" [disabled]="busy()">Enregistrer</button>
                    </form>

                    <button type="button" class="btn btn-sm btn-outline-danger w-100" [disabled]="busy()" (click)="cancel(o)">Annuler la commande</button>
                  }
                }

                @if (o.statut === 'LIVREE') { <p class="text-success mb-0">Commande livrée : elle ne peut plus être modifiée.</p> }
                @if (o.statut === 'ANNULEE') { <p class="text-danger mb-0">Commande annulée.</p> }
              </div>
            </div>
          }
        </div>
        <div class="mt-3"><a routerLink="/orders" class="btn btn-link px-0">← Retour aux commandes</a></div>
      } @else {
        <p class="text-muted">Chargement…</p>
      }
    </div>
  `
})
export class OrderDetailPage {
  /** Alimenté par le paramètre de route :id (withComponentInputBinding). */
  readonly id = input.required<string>();

  protected readonly auth = inject(AuthService);
  protected readonly api = inject(OrderApi);
  private readonly notify = inject(NotificationService);

  readonly priorities = PRIORITIES;
  readonly order = signal<Order | null>(null);
  readonly responsables = signal<string[]>([]);
  readonly busy = signal(false);

  private readonly stepForms = new Map<number, StepForm>();
  qc: { status: QualityStatus; remarques: string } = { status: 'CONFORME', remarques: '' };
  edit: { datePrevueLivraison: string; priorite: Order['priorite'] } = { datePrevueLivraison: '', priorite: 'NORMALE' };

  constructor() {
    effect(() => {
      const id = Number(this.id());
      untracked(() => this.load(id));
    });
    this.api.responsables().subscribe(r => this.responsables.set(r));
  }

  stepForm(s: ProductionStep): StepForm {
    let f = this.stepForms.get(s.id);
    if (!f) { f = { quantiteTraitee: null, responsable: '', commentaire: '' }; this.stepForms.set(s.id, f); }
    return f;
  }

  private load(id: number): void {
    this.order.set(null);
    this.api.get(id).subscribe(o => this.setOrder(o));
  }

  private setOrder(o: Order): void {
    this.order.set(o);
    this.edit = { datePrevueLivraison: o.datePrevueLivraison, priorite: o.priorite };
  }

  run(call: Observable<Order>, success: string): void {
    this.busy.set(true);
    call.subscribe({
      next: o => { this.setOrder(o); this.notify.success(success); this.busy.set(false); },
      error: () => this.busy.set(false)
    });
  }

  completeStep(o: Order, s: ProductionStep): void {
    const f = this.stepForm(s);
    this.run(this.api.completeStep(o.id, s.stepType, {
      quantiteTraitee: f.quantiteTraitee, responsable: f.responsable, commentaire: f.commentaire || null
    }), `Étape ${s.stepType} validée.`);
  }

  applyQuality(o: Order): void {
    this.run(this.api.qualityControl(o.id, { status: this.qc.status, remarques: this.qc.remarques || null }),
      'Résultat du contrôle qualité enregistré.');
  }

  update(o: Order): void {
    this.run(this.api.update(o.id, this.edit), 'Commande modifiée.');
  }

  cancel(o: Order): void {
    if (confirm('Annuler définitivement cette commande ?')) {
      this.run(this.api.cancel(o.id), 'Commande annulée.');
    }
  }
}
