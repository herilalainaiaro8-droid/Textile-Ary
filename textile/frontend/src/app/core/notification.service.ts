import { Injectable, signal } from '@angular/core';

export interface Flash { type: 'success' | 'danger'; text: string; }

/** Messages affichés en haut de page (équivalent des attributs flash "succes" / "erreur" de Thymeleaf). */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  readonly flash = signal<Flash | null>(null);
  private timer: ReturnType<typeof setTimeout> | undefined;

  success(text: string): void { this.show({ type: 'success', text }); }
  error(text: string): void { this.show({ type: 'danger', text }); }
  clear(): void { clearTimeout(this.timer); this.flash.set(null); }

  private show(flash: Flash): void {
    clearTimeout(this.timer);
    this.flash.set(flash);
    this.timer = setTimeout(() => this.flash.set(null), 7000);
  }
}
