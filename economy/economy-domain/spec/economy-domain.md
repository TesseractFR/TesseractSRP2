# Spec — `economy-domain`

## Modèle

- Un `Account` a un identifiant (`AccountId`) et un solde (`AccountBalance`), tous deux obligatoires.
- `AccountId` contient un UUID, obligatoire.
- `AccountBalance` contient un montant en lys, un `BigDecimal` obligatoire. Il peut être négatif.

## Règles

- On consulte le solde d'un compte avec `getBalance()`.
- Un compte peut ajouter de l'argent à son solde (`deposit`) et en retirer (`withdraw`). Le montant est un `MoneyValue`, donc jamais négatif.
- Un retrait n'est jamais refusé : le solde peut devenir négatif.
- `deposit` et `withdraw` modifient directement le solde du compte.
