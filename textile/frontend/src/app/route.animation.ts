import { animate, query, style, transition, trigger } from '@angular/animations';

export const routeAnimation = trigger('routeAnimation', [
  transition('* => *', [
    query(':enter', [
      style({ opacity: 0, transform: 'translateY(14px)', filter: 'blur(4px)' }),
      animate(
        '0.5s cubic-bezier(0.22, 1, 0.36, 1)',
        style({ opacity: 1, transform: 'translateY(0)', filter: 'blur(0)' })
      )
    ], { optional: true }),
    query(':leave', [
      animate(
        '0.28s cubic-bezier(0.4, 0, 0.2, 1)',
        style({ opacity: 0, transform: 'translateY(-6px)', filter: 'blur(2px)' })
      )
    ], { optional: true })
  ])
]);
