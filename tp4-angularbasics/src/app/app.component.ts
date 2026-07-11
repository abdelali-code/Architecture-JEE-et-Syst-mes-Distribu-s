import { Component, signal } from '@angular/core';
import { CounterComponent } from './counter/counter.component';
import { TodoComponent } from './todo/todo.component';
import { ProductCardComponent } from './product-card/product-card.component';

interface Product {
  id: number;
  name: string;
  price: number;
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CounterComponent, TodoComponent, ProductCardComponent],
  template: `
    <div class="container">
      <h1>Angular 19 — Bases et concepts de base</h1>
      <p class="muted">
        Démo couvrant : composants standalone, signals, nouvelle syntaxe
        de contrôle (&#64;if / &#64;for), liaison bidirectionnelle, services /
        injection de dépendances, et communication parent → enfant
        (&#64;Input / &#64;Output).
      </p>

      <app-counter />

      <app-todo />

      <div class="card">
        <h2>3. Communication parent/enfant (&#64;Input / &#64;Output)</h2>
        <ul>
          <!-- name et price sont passés à l'enfant via [property]="valeur" -->
          <!-- (remove) écoute l'événement émis par le composant enfant -->
          @for (product of products(); track product.id) {
            <app-product-card
              [name]="product.name"
              [price]="product.price"
              (remove)="removeProduct(product.id)"
            />
          }
        </ul>
        @if (products().length === 0) {
          <p class="muted">Tous les produits ont été retirés.</p>
        }
      </div>
    </div>
  `,
})
export class AppComponent {
  products = signal<Product[]>([
    { id: 1, name: 'Ordinateur portable', price: 8500 },
    { id: 2, name: 'Clavier mécanique', price: 450 },
    { id: 3, name: 'Souris sans fil', price: 150 },
  ]);

  removeProduct(id: number): void {
    this.products.update((list) => list.filter((p) => p.id !== id));
  }
}
