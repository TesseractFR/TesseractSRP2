# Spec — `commission-adapter`

*À lire avec `commission-domain.md`.*

## Périmètre

`commission-adapter` relie `commission-domain` au serveur : il implémente les ports `serverside` du domaine (JPA, YAML, modules voisins). Il ne contient aucune règle métier : tier, taxes, accès et concurrence sont décidés par le domaine.

```mermaid
flowchart TD
    S[Services du domaine] --> JPA[Dépôts JPA]
    JPA --> DB[(t_commission_boards, t_commissions, t_commission_delivered_items)]
```

## Organisation

```text
onl.tesseract.srp.commission.adapter
└── serverside
    └── jpa/JpaCommissionBoardRepository, JpaCommissionRepository, mappers, entity, repository
```

Le module est déclaré dans le `pom.xml` racine et dans les dépendances du plugin.

## Persistance

Il n’y a aucune relation JPA vers un autre module : les joueurs et les guildes sont référencés par leur UUID. La conversion entre le domaine et les entités passe par `CommissionMapper` et `CommissionBoardMapper`.

**`t_commission_boards`** :

| Colonne | Remarque |
|---|---|
| `id` | Clé |
| `guild_id` | UUID, vide pour le spawn, unique |
| `board_tier`, `max_harvest_tier`, `max_craft_tier`, `harvest_slots`, `craft_slots`, `money_bonus_level` | Niveaux d’amélioration |
| `usage_tax_percent` | Pourcentage entier choisi par la guilde ; à la création, `default-usage-tax-rate` de la configuration |
| `completed_commission_count` | Commissions terminées sur ce tableau, incrémenté dans la transaction de la livraison |

**`t_commissions`** :

| Colonne | Remarque |
|---|---|
| `id` | Clé |
| `board_id` | Indexée |
| `part`, `type` | Liste dans laquelle la commission s’affiche, dans l’ordre des `id` |
| `material`, `quantity`, `minimal_quality`, `reward` | Figés à la génération |
| `delivered_quantity` | Progression partagée, entre 0 et `quantity` |

**`t_commission_delivered_items`** : items livrés par tableau, type et qualité demandée (`board_id`, `type`, `minimal_quality`, `item_count`), pour les conditions du tier du tableau. Une ligne est créée à la première livraison de ce type et de cette qualité, et supprimée avec le tableau.

Le détail de qui a livré quoi n’est pas stocké ici : il relève du journal des transactions (B2, #72).

- **Pas de concurrence :** tout s’exécute sur le thread principal du serveur ; une commission ne peut pas changer entre sa lecture et l’enregistrement de la livraison.
- **Progression d’abord :** la progression et les compteurs du tableau sont enregistrés dans une seule transaction, avant le retrait des items et les crédits (joueur, banque, XP) : si la base échoue, rien n’est retiré ni versé. Les étapes suivantes ne sont pas dans cette transaction ; un échec après l’enregistrement est un risque accepté, limité à une livraison.
- **Remplacement :** suppression des commissions terminées et insertion des nouvelles, dans une seule transaction.
- **Création :** un tableau est créé en base à son premier accès, ce qui couvre aussi les guildes déjà existantes.
- **Suppression d’une guilde :** `CommissionBoardService.deleteGuildBoard` supprime le tableau en base, avec ses commissions et ses compteurs, mais rien ne l’appelle encore : territory ne publie pas d’événement à la suppression d’une guilde.

## Critères d’acceptation

1. Après un redémarrage, tableaux, commissions et progressions sont identiques.
