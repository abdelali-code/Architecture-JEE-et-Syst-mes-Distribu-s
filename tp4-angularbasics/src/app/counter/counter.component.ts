import { Component, computed, signal } from '@angular/core';

@Component({
  selector: 'app-counter',
  standalone: true,
  template: `
    <div class="card">
      <h2>1. Signals (signal, computed)</h2>

      <p>Compteur : <strong>{{ count() }}</strong></p>
      <p class="muted">Double du compteur (computed) : {{ doubled() }}</p>

      <button (click)="increment()">+1</button>
      <button class="secondary" (click)="decrement()">-1</button>
      <button class="secondary" (click)="reset()">Réinitialiser</button>
    </div>
  `,
})
export class CounterComponent {
  // signal() crée un état réactif ; count() lit sa valeur actuelle
  count = signal(0);

  // computed() dérive automatiquement une nouvelle valeur à chaque
  // changement du/des signal(s) dont elle dépend, sans recalcul manuel
  doubled = computed(() => this.count() * 2);

  increment(): void {
    this.count.update((value) => value + 1);
  }

  decrement(): void {
    this.count.update((value) => value - 1);
  }

  reset(): void {
    this.count.set(0);
  }
}
