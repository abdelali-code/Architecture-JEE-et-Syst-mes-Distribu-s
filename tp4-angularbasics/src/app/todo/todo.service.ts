import { Injectable, signal } from '@angular/core';

export interface Todo {
  id: number;
  label: string;
  done: boolean;
}

// providedIn: 'root' -> service singleton disponible dans toute l'application
// sans avoir besoin de le déclarer dans un module (injection de dépendances)
@Injectable({ providedIn: 'root' })
export class TodoService {
  private nextId = 4;

  private readonly todosSignal = signal<Todo[]>([
    { id: 1, label: 'Découvrir les composants standalone', done: true },
    { id: 2, label: 'Comprendre les signals', done: true },
    { id: 3, label: 'Utiliser la nouvelle syntaxe @if / @for', done: false },
  ]);

  // Expose une version lecture-seule du signal aux composants
  readonly todos = this.todosSignal.asReadonly();

  add(label: string): void {
    if (!label.trim()) {
      return;
    }
    this.todosSignal.update((list) => [
      ...list,
      { id: this.nextId++, label: label.trim(), done: false },
    ]);
  }

  toggle(id: number): void {
    this.todosSignal.update((list) =>
      list.map((todo) => (todo.id === id ? { ...todo, done: !todo.done } : todo))
    );
  }

  remove(id: number): void {
    this.todosSignal.update((list) => list.filter((todo) => todo.id !== id));
  }
}
