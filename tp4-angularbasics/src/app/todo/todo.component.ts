import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { TodoService } from './todo.service';

@Component({
  selector: 'app-todo',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="card">
      <h2>2. Nouvelle syntaxe de contrôle (&#64;if / &#64;for) + services</h2>

      <div style="display:flex; gap:8px; margin-bottom:16px;">
        <!-- [(ngModel)] : liaison bidirectionnelle (two-way binding) -->
        <input
          type="text"
          placeholder="Nouvelle tâche..."
          [(ngModel)]="newTodoLabel"
          (keyup.enter)="addTodo()"
        />
        <button (click)="addTodo()">Ajouter</button>
      </div>

      <!-- @if remplace *ngIf -->
      @if (todoService.todos().length === 0) {
        <p class="muted">Aucune tâche pour le moment.</p>
      } @else {
        <ul>
          <!-- @for remplace *ngFor, "track" est obligatoire pour la performance -->
          @for (todo of todoService.todos(); track todo.id) {
            <li>
              <span [class.done]="todo.done" (click)="todoService.toggle(todo.id)">
                {{ todo.label }}
              </span>
              <button class="secondary" (click)="todoService.remove(todo.id)">✕</button>
            </li>
          }
        </ul>
      }

      <p class="muted">
        {{ doneCount() }} / {{ todoService.todos().length }} tâche(s) terminée(s)
      </p>
    </div>
  `,
})
export class TodoComponent {
  // inject() : façon moderne d'injecter une dépendance (alternative au constructeur)
  protected todoService = inject(TodoService);

  newTodoLabel = '';

  addTodo(): void {
    this.todoService.add(this.newTodoLabel);
    this.newTodoLabel = '';
  }

  doneCount(): number {
    return this.todoService.todos().filter((t) => t.done).length;
  }
}
