# Angular 19 — Bases et concepts de base

Petite démo Angular 19 (composants standalone) couvrant les concepts
fondamentaux :

1. **Signals** (`signal()`, `computed()`, `update()`, `set()`) — `counter/`
2. **Nouvelle syntaxe de contrôle** `@if` / `@else` / `@for … track` (remplace
   `*ngIf` / `*ngFor`), **liaison bidirectionnelle** `[(ngModel)]`, et
   **service injectable** (`@Injectable`, `inject()`) — `todo/`
3. **Communication parent → enfant** avec `@Input()` / `@Output()` —
   `product-card/`

## Lancer le projet

```bash
npm install
npm start
```

Puis ouvrez `http://localhost:4200`.

## Structure

```
src/app/
  app.component.ts        # composant racine, assemble la démo
  app.config.ts            # providers globaux (router, change detection)
  app.routes.ts             # routes (vide ici, démo sur une seule page)
  counter/
    counter.component.ts   # signals
  todo/
    todo.component.ts      # @if / @for / ngModel
    todo.service.ts        # service + état en signal
  product-card/
    product-card.component.ts   # @Input / @Output
```

## Remarque

Ce projet a été généré à la main (fichiers de config Angular CLI standard)
plutôt qu'avec `ng new`, pour rester livrable sous forme de fichiers texte.
Après `npm install`, il se comporte comme un projet Angular 19 classique —
vous pouvez utiliser `ng generate component ...` normalement une fois le
CLI installé (`npm install -g @angular/cli`) si vous voulez continuer à
l'étendre.
