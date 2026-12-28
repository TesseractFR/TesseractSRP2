# Spec — `economy-adapter`

## Tables

`t_economy_account` : une ligne par compte.

| Colonne | Contenu |
| --- | --- |
| `id` | UUID du compte, en texte |
| `balance` | Solde en lys, avec 2 décimales. Il peut être négatif |

`t_economy_transaction` : une ligne par mouvement d'argent, en ajout seulement.

| Colonne | Contenu |
| --- | --- |
| `id` | Numéro généré |
| `source_id`, `destination_id` | UUID des comptes, en texte. Le serveur est `00000000-0000-0000-0000-000000000000` |
| `amount` | Montant en lys, avec 2 décimales |
| `reason`, `sub_reason` | Motif et sous-motif donnés par le module appelant, 255 caractères au plus |
| `detail` | Précision libre, parfois vide |
| `occurred_at` | Date du mouvement |

Deux index, sur la source et sur la destination avec la date, serviront à relire l'historique d'un compte. Aucune lecture n'existe encore.

## Persistance

- `AccountRepositoryJpaAdapter` enregistre les comptes et les garde dans un `AggregateCache`.
- `TransactionRepositoryJpaAdapter` ajoute les transactions à l'historique, sans cache.
- `saveTransfer` enregistre les deux comptes d'un transfert dans une seule transaction de base de données : si l'un échoue, aucun n'est enregistré.
- L'historique est écrit après l'argent, à part : s'il échoue, l'argent reste enregistré.
- Si un enregistrement échoue, les comptes concernés sont retirés du cache. Leur solde a déjà changé en mémoire : la prochaine lecture reprend celui de la base.

## Services

`EconomyProvider` déclare à Spring `AccountCreationService` et `AccountTransactionService`.
