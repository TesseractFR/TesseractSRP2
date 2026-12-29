# Spec — `economy-domain`

## Modèle

- Un `Account` a un identifiant (`AccountId`) et un solde (`AccountBalance`), tous deux obligatoires.
- `AccountId` contient un UUID, obligatoire. Il est dans `common-domain`, pour que les titulaires puissent le garder.
- `AccountBalance` contient un montant en lys, un `BigDecimal` obligatoire. Il peut être négatif.

## Règles

- On consulte le solde d'un compte avec `getBalance()`.
- Un compte peut ajouter de l'argent à son solde (`deposit`) et en retirer (`withdraw`). Le montant est un `MoneyValue`, donc jamais négatif.
- Un retrait n'est jamais refusé : le solde peut devenir négatif. C'est à l'appelant de contrôler le solde avant, comme le fait le module `player`.
- `deposit` et `withdraw` modifient directement le solde du compte.
- Un `Account` ne sort jamais du module : les autres modules ne manipulent que des `AccountId`. Seul l'adapter de persistance de l'économie lit et enregistre un `Account`.
- L'économie ne connaît pas les titulaires : le joueur ou la guilde garde l'identifiant de son compte. Seul le module `player` utilise l'économie pour l'instant, par `EconomyPlayerMoneyRepository`.

## Transactions

Une `Transaction` est la trace d'un mouvement d'argent. `AccountTransactionService` en enregistre une à chaque mouvement.

- Elle a une source, une destination, un montant, un motif, un sous-motif, un détail et une date.
- La source et la destination sont des `AccountId`. `AccountId.SERVER`, dont l'UUID est à zéro, désigne le serveur pour un ajout ou un débit système. Le serveur n'a pas de compte.
- La source et la destination doivent être différentes.
- Le motif (`TransactionReason`) et le sous-motif (`TransactionSubReason`) sont des textes non vides. L'économie n'en connaît pas la liste : chaque module fournit les siens.
- Le détail peut être vide.

## Services

- `AccountCreationService.createAccount()` crée un compte avec un solde de zéro, l'enregistre et renvoie son `AccountId`.
- `AccountTransactionService` agit sur les comptes, à partir de leur `AccountId` :
  - `transfer` : déplace de l'argent d'un compte à un autre ;
  - `credit` : ajout par le système ;
  - `debit` : retrait par le système ;
  - `getBalance` : consultation du solde.
- `transfer`, `credit` et `debit` demandent un motif, un sous-motif et un détail, et font deux enregistrements : l'argent, puis la `Transaction` dans l'historique.
  - Si la transaction est invalide, rien n'est enregistré.
  - Si l'enregistrement de l'argent échoue, l'historique n'est pas écrit.
  - Si l'enregistrement de l'historique échoue, l'exception est levée mais l'argent reste déplacé, sans trace.
- Un transfert d'un compte vers lui-même est refusé (`SameAccountTransferException`).
- Un compte inconnu est refusé (`AccountNotFoundException`), et rien n'est modifié.

## Ports

- `AccountRepository` lit et enregistre les comptes. `saveTransfer` enregistre les deux comptes d'un transfert en une seule opération : si l'un échoue, aucun n'est enregistré.
- `TransactionRepository` ajoute une transaction à l'historique.
