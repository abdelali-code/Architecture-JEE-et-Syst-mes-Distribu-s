# Digital Banking — Backend

API REST de gestion de comptes bancaires : `Customer` (1) → (N) `BankAccount`
(hiérarchie `CurrentAccount` / `SavingAccount`), chaque compte pouvant
recevoir plusieurs `AccountOperation` (`DEBIT` / `CREDIT`).

## Lancer le projet

```bash
mvn spring-boot:run
```

API disponible sur `http://localhost:8080`, console H2 sur
`http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:digital-banking-db`,
user `sa`, mot de passe vide). Des clients et comptes de démo sont créés au
démarrage (voir `DigitalBankingBackendApplication`).

## Modèle

```
Customer (1) ──< BankAccount (abstrait, héritage JOINED)
                    ├── CurrentAccount (overDraft)
                    └── SavingAccount (interestRate)
BankAccount (1) ──< AccountOperation (DEBIT | CREDIT)
```

## Endpoints

### Clients
| Méthode | URL | Description |
|---|---|---|
| GET | `/api/customers` | Liste tous les clients |
| GET | `/api/customers/{id}` | Détail d'un client |
| GET | `/api/customers/search?keyword=xxx` | Recherche par nom |
| POST | `/api/customers` | Créer un client |
| PUT | `/api/customers/{id}` | Modifier un client |
| DELETE | `/api/customers/{id}` | Supprimer un client |

### Comptes
| Méthode | URL | Description |
|---|---|---|
| GET | `/api/accounts` | Liste tous les comptes (polymorphe) |
| GET | `/api/accounts/{id}` | Détail d'un compte |
| POST | `/api/accounts/current` | Ouvrir un compte courant |
| POST | `/api/accounts/saving` | Ouvrir un compte épargne |
| GET | `/api/accounts/{id}/operations` | Historique complet |
| GET | `/api/accounts/{id}/pageOperations?page=0&size=5` | Historique paginé |
| POST | `/api/accounts/debit` | Débiter un compte |
| POST | `/api/accounts/credit` | Créditer un compte |
| POST | `/api/accounts/transfer` | Virement entre deux comptes |

## Tester avec curl

```bash
# 1. Créer un client
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"name":"Yassine Idrissi","email":"yassine@example.com"}'
# -> note l'id retourné, ex. 4

# 2. Ouvrir un compte courant pour ce client
curl -X POST http://localhost:8080/api/accounts/current \
  -H "Content-Type: application/json" \
  -d '{"initialBalance":1000,"overDraft":500,"customerId":4}'
# -> note l'id du compte retourné (UUID), ex. "a1b2c3..."

# 3. Créditer ce compte
curl -X POST http://localhost:8080/api/accounts/credit \
  -H "Content-Type: application/json" \
  -d '{"accountId":"a1b2c3...","amount":300,"description":"Dépôt"}'

# 4. Débiter ce compte
curl -X POST http://localhost:8080/api/accounts/debit \
  -H "Content-Type: application/json" \
  -d '{"accountId":"a1b2c3...","amount":150,"description":"Retrait"}'

# 5. Historique
curl http://localhost:8080/api/accounts/a1b2c3.../operations

# 6. Liste de tous les comptes
curl http://localhost:8080/api/accounts
```

## Gestion des erreurs

`GlobalExceptionHandler` intercepte les exceptions métier et renvoie du
JSON propre au lieu d'une stack trace :
- `CustomerNotFoundException` → 404
- `BankAccountNotFoundException` → 404
- `BalanceNotSufficientException` → 400

## Tests

```bash
mvn test
```

- `BankAccountRepositoryTest` (`@DataJpaTest`) : couche DAO — sauvegarde
  client/comptes, héritage JOINED, historique d'opérations.
- `BankAccountRestControllerTest` (`@SpringBootTest` + `MockMvc`) : bout en
  bout sur les web services REST (création client → ouverture de compte,
  404 sur compte inconnu, listing).

## Prochaine étape : agent IA

Le brief mentionne une gestion de comptes "basée sur un agent AI" — non
couvert par les étapes 1 à 7 ci-dessus (couche CRUD classique). Pistes pour
la suite, une fois cette base validée :
- Ajouter `spring-ai-openai-spring-boot-starter` (ou Ollama pour un modèle
  local) et exposer un endpoint `/api/assistant/chat`.
- Utiliser le *function calling* de Spring AI pour permettre à l'agent
  d'appeler `BankAccountService` (consulter un solde, lister les opérations,
  faire un virement) à partir d'une requête en langage naturel.
- Sécuriser cet endpoint (l'agent ne doit pouvoir agir que sur les comptes
  autorisés pour l'utilisateur connecté).

Je peux construire cette partie ensuite si tu veux — dis-moi quel fournisseur
IA tu comptes utiliser (OpenAI, Ollama en local, autre) et je câble ça
proprement par-dessus ce backend.
