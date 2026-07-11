import { Component, EventEmitter, Input, Output } from '@angular/core';
import { DecimalPipe } from '@angular/common';

@Component({
  selector: 'app-product-card',
  standalone: true,
  imports: [DecimalPipe],
  template: `
    <li>
      <span>
        {{ name }} — <strong>{{ price | number: '1.2-2' }} DH</strong>
      </span>
      <button class="secondary" (click)="remove.emit()">Retirer</button>
    </li>
  `,
})
export class ProductCardComponent {
  // @Input() : reçoit une donnée du composant parent
  @Input({ required: true }) name!: string;
  @Input({ required: true }) price!: number;

  // @Output() : émet un événement vers le composant parent
  @Output() remove = new EventEmitter<void>();
}
