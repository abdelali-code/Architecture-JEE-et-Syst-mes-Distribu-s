# Gestion Produits — Guide de démarrage

## Lancer l'application

App disponible sur : **http://localhost:8080**
(la racine `/` redirige automatiquement vers `/user/index`, qui redirige vers `/login` si vous n'êtes pas connecté)

---

## Comptes de connexion

| Utilisateur | Mot de passe | Rôle(s)      | Peut faire |
|---|---|---|---|
| `user`  | `user123`  | USER         | Voir la liste, rechercher |
| `admin` | `admin123` | USER + ADMIN | Voir, rechercher, ajouter, éditer, supprimer |

Ces comptes sont définis en mémoire dans `SecurityConfig.java` (pas en base de données) — modifiez-les directement dans ce fichier si besoin.

---

## Routes de l'application

| Méthode | URL | Accès | Description |
|---|---|---|---|
| GET | `/` | public → redirige | Redirige vers `/user/index` |
| GET | `/login` | public | Page de connexion |
| POST | `/login` | public | Traitement du login (géré par Spring Security) |
| POST | `/logout` | authentifié | Déconnexion |
| GET | `/user/index` | USER, ADMIN | Liste des produits (pagination + recherche) |
| GET | `/user/index?keyword=xxx&page=0` | USER, ADMIN | Recherche par nom |
| GET | `/user/formProduct` | ADMIN | Formulaire d'ajout d'un produit |
| GET | `/user/editProduct/{id}` | ADMIN | Formulaire d'édition (pré-rempli) |
| POST | `/user/save` | ADMIN | Enregistre (création ou mise à jour) |
| GET | `/user/delete/{id}` | ADMIN | Supprime un produit |
| GET | `/h2-console` | public* | Console H2 (voir note ci-dessous) |

\* `/h2-console` est ouvert à tous dans la config actuelle — pratique en dev, à sécuriser/désactiver avant tout déploiement réel.

### Connexion à la console H2
- URL : `http://localhost:8080/h2-console`
- JDBC URL : `jdbc:h2:mem:products-db`
- User : `sa`
- Password : *(vide)*

---

## Notes

- Les rôles sont vérifiés à deux niveaux : dans `SecurityConfig` (blocage serveur des routes `/user/save`, `/user/delete/**`, `/user/formProduct`, `/user/editProduct/**` pour les non-ADMIN) et dans les templates via `sec:authorize` (masque les boutons Ajouter/Éditer/Supprimer pour un simple USER).
- Les mots de passe sont encodés avec BCrypt (`PasswordEncoder` bean dans `SecurityConfig`).
- Pour basculer de H2 vers MySQL, voir les commentaires dans `application.properties`.