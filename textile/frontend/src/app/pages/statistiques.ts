import { Component, computed, inject, signal } from '@angular/core';
import { KeyValuePipe } from '@angular/common';
import { OrderApi } from '../core/api';
import { OrderStatistics } from '../core/models';
import { ArPipe, LabelPipe, keepOrder } from '../shared/shared';

@Component({
  selector: 'app-statistiques',
  imports: [KeyValuePipe, LabelPipe, ArPipe],
  template: `
    <div class="container">
      <div class="page-eyebrow">Analyse · Performance</div>
      <h1 class="page-title mb-3">Statistiques de production</h1>
      @if (stats(); as s) {
        <div class="row g-3">
          <div class="col-md-3"><div class="card p-3 text-center"><div class="fs-3 fw-bold">{{ s.total }}</div><div class="text-muted">Commandes totales</div></div></div>
          <div class="col-md-3"><div class="card p-3 text-center"><div class="fs-3 fw-bold">{{ s.enProduction }}</div><div class="text-muted">En production</div></div></div>
          <div class="col-md-3"><div class="card p-3 text-center"><div class="fs-3 fw-bold">{{ s.livrees }}</div><div class="text-muted">Livrées</div></div></div>
          <div class="col-md-3"><div class="card p-3 text-center"><div class="fs-3 fw-bold text-danger">{{ s.enRetard }}</div><div class="text-muted">En retard</div></div></div>
        </div>
        <div class="row g-3 mt-1">
          <div class="col-md-3"><div class="card p-3 text-center"><div class="fs-3 fw-bold text-warning">{{ s.enRisque }}</div><div class="text-muted">À risque de retard</div></div></div>
          <div class="col-md-3"><div class="card p-3 text-center"><div class="fs-3 fw-bold">{{ s.tauxConformite }} %</div><div class="text-muted">Conformité qualité</div></div></div>
          <div class="col-md-3"><div class="card p-3 text-center"><div class="fs-3 fw-bold">{{ s.tauxLivraisonATemps }} %</div><div class="text-muted">Livrées à temps</div></div></div>
          <div class="col-md-3"><div class="card p-3 text-center"><div class="fs-3 fw-bold">{{ s.retardMoyenLivraisonsJours }} j</div><div class="text-muted">Retard moyen (livrées en retard)</div></div></div>
        </div>
        <div class="row g-3 mt-1">
          <div class="col-md-4">
            <div class="card p-3 h-100">
              <h2 class="h6">Répartition par statut</h2>
              <table class="table table-sm mb-0"><tbody>
                @for (e of s.parStatut | keyvalue: keepOrder; track e.key) {
                  <tr><td>{{ e.key | label }}</td><td class="text-end fw-bold">{{ e.value }}</td></tr>
                }
              </tbody></table>
            </div>
          </div>
          <div class="col-md-4">
            <div class="card p-3 h-100">
              <h2 class="h6">Commandes actives par priorité</h2>
              <table class="table table-sm mb-3"><tbody>
                @for (e of s.parPriorite | keyvalue: keepOrder; track e.key) {
                  <tr><td>{{ e.key | label }}</td><td class="text-end fw-bold">{{ e.value }}</td></tr>
                }
              </tbody></table>
              <h2 class="h6">Charge par étape (en cours)</h2>
              <table class="table table-sm mb-0"><tbody>
                @for (e of s.chargeParEtape | keyvalue: keepOrder; track e.key) {
                  <tr><td>{{ e.key | label }}</td><td class="text-end fw-bold">{{ e.value }}</td></tr>
                }
              </tbody></table>
            </div>
          </div>
          <div class="col-md-4">
            <div class="card p-3 h-100">
              <h2 class="h6">Quantités (hors commandes annulées)</h2>
              <p class="mb-1">Commandées : <strong>{{ s.quantiteCommandee }}</strong></p>
              <p class="mb-1">Produites (finies) : <strong>{{ s.quantiteProduite }}</strong></p>
              @if (s.quantiteCommandee > 0) {
                <div class="progress mb-3" style="height:10px;">
                  <div class="progress-bar" role="progressbar" [style.width.%]="progress()"></div>
                </div>
              }
              <h2 class="h6">Chiffre d'affaires livré</h2>
              <p class="display-6 mb-0">{{ s.chiffreAffairesLivre | ar }}</p>
            </div>
          </div>
        </div>
      } @else {
        <p class="text-muted">Chargement…</p>
      }
    </div>
  `
})
export class StatistiquesPage {
  protected readonly keepOrder = keepOrder;
  readonly stats = signal<OrderStatistics | null>(null);
  readonly progress = computed(() => {
    const s = this.stats();
    return s && s.quantiteCommandee > 0 ? Math.min(100, (s.quantiteProduite * 100) / s.quantiteCommandee) : 0;
  });

  constructor() { inject(OrderApi).statistics().subscribe(s => this.stats.set(s)); }
}
