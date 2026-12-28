# Spec — `economy-adapter`

## Table

`t_economy_account` : une ligne par compte.

| Colonne | Contenu |
| --- | --- |
| `id` | UUID du compte, en texte |
| `balance` | Solde en lys, avec 2 décimales. Il peut être négatif |

## Persistance

- `AccountRepositoryJpaAdapter` enregistre les comptes et les garde dans un `AggregateCache`.
- `saveTransfer` enregistre les deux comptes d'un transfert dans une seule transaction de base de données : si l'un échoue, aucun n'est enregistré.
- Si un enregistrement échoue, les comptes concernés sont retirés du cache. Leur solde a déjà changé en mémoire : la prochaine lecture reprend celui de la base.

## Services

`EconomyProvider` déclare à Spring `AccountCreationService` et `AccountTransactionService`.
