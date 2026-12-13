import { Component, Pipe, PipeTransform, input, output } from '@angular/core';
import { Page } from '../core/models';

const LABELS: Record<string, string> = {
  CREEE: 'Créée', EN_PRODUCTION: 'En production', CONTROLE_QUALITE: 'Contrôle qualité',
  PRETE_A_LIVRER: 'Prête à livrer', LIVREE: 'Livrée', ANNULEE: 'Annulée',
  NORMALE: 'Normale', URGENTE: 'Urgente', TRES_URGENTE: 'Très urgente',
  COUPE: 'Coupe', COUTURE: 'Couture', FINITION: 'Finition',
  NON_COMMENCEE: 'Non commencée', EN_COURS: 'En cours', TERMINEE: 'Terminée', BLOQUEE: 'Bloquée',
  EN_ATTENTE: 'En attente', CONFORME: 'Conforme', NON_CONFORME: 'Non conforme'
};

/** Libellé français d'une valeur d'enum du backend (CREEE → « Créée »). */
@Pipe({ name: 'label' })
export class LabelPipe implements PipeTransform {
  transform(value: string | null | undefined): string {
    return value ? (LABELS[value] ?? value) : '-';
  }
}

/** Montant en ariary : 1234567 → « 1 234 567 Ar ». */
@Pipe({ name: 'ar' })
export class ArPipe implements PipeTransform {
  transform(value: number | null | undefined, withUnit = true): string {
    if (value === null || value === undefined) { return '-'; }
    const text = Math.round(value).toString().replace(/\B(?=(\d{3})+(?!\d))/g, '\u00A0');
    return withUnit ? text + '\u00A0Ar' : text;
  }
}

/** Pour *ngFor/@for sur keyvalue : conserve l'ordre d'insertion renvoyé par le backend. */
export const keepOrder = () => 0;

@Component({
  selector: 'app-priority-badge',
  imports: [LabelPipe],
  template: `<span class="badge"
      [class.badge-priorite-tres_urgente]="value() === 'TRES_URGENTE'"
      [class.badge-priorite-urgente]="value() === 'URGENTE'"
      [class.badge-priorite-normale]="value() !== 'TRES_URGENTE' && value() !== 'URGENTE'">{{ value() | label }}</span>`
})
export class PriorityBadge {
  readonly value = input.required<string>();
}

@Component({
  selector: 'app-pager',
  template: `
    @if (page(); as p) {
      @if (p.totalPages > 1) {
        <nav>
          <ul class="pagination">
            @for (i of pages(); track i) {
              <li class="page-item" [class.active]="i === p.number">
                <a class="page-link" href="javascript:void(0)" (click)="pageChange.emit(i)">{{ i + 1 }}</a>
              </li>
            }
          </ul>
        </nav>
      }
    }`
})
export class Pager {
  readonly page = input.required<Page<unknown> | null>();
  readonly pageChange = output<number>();
  pages(): number[] {
    const p = this.page();
    return p ? Array.from({ length: p.totalPages }, (_, i) => i) : [];
  }
}
