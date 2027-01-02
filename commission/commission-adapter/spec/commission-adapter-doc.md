# Documentation du code — `commission-adapter`

Ce document décrit **ce que fait le code** de `commission-adapter` : chaque classe, ses appels et ses cas particuliers. Il complète la spec (`commission-adapter.md`, ce que le module doit faire) et la documentation du domaine (`commission-domain-doc.md`, dont il suppose la lecture).

Rôle du module : implémenter les ports `serverside` du domaine avec le serveur réel (JPA, YAML, modules voisins). Il ne contient aucune règle métier.

## Carte du module

```
onl.tesseract.srp.commission.adapter
└── serverside                                        implémentations des ports du domaine
    ├── jpa
    │   ├── CommissionBoardRepositoryJpaAdapter       → CommissionBoardRepository
    │   ├── CommissionRepositoryJpaAdapter            → CommissionRepository
    │   ├── CommissionBoardMapper, CommissionMapper   conversion domaine ↔ entités
    │   ├── entity/CommissionBoardEntity, CommissionEntity, CommissionDeliveredItemCountEntity
    │   └── repository/CommissionBoardJpaRepository, CommissionJpaRepository,
    │       CommissionDeliveredItemCountJpaRepository   (Spring Data)
    ├── yaml
    │   ├── YamlCommissionConfigRepository            → CommissionConfigRepository, les réglages
    │   └── YamlCommissionCatalogConfigRepository     items de récolte et tirage par rareté, pour le catalogue
    └── catalog/SkillCustomItemCommissionCatalogRepository   → CommissionCatalogRepository
```

## Persistance (JPA)

### Tables

`CommissionBoardEntity` → table `t_commission_boards` :

| Colonne | Type | Remarque |
|---|---|---|
| `id` | `Long`, clé auto | |
| `guild_id` | `UUID`, stocké en texte (36), unique | `null` pour le spawn |
| `board_tier`, `max_harvest_tier`, `max_craft_tier`, `harvest_slots`, `craft_slots`, `money_bonus_level` | entier | |
| `usage_tax_percent` | entier | pourcentage, comme `UsageTaxRate` : 25 pour 25 % |
| `completed_commission_count` | entier | incrémenté par une requête dans la transaction de la livraison |

`CommissionEntity` → table `t_commissions` :

| Colonne | Type | Remarque |
|---|---|---|
| `id` | `Long`, clé auto | |
| `board_id` | `Long` | indexée, sans relation JPA |
| `part`, `type` | enum en texte | |
| `material` | texte | |
| `quantity`, `delivered_quantity` | entier | |
| `reward` | décimal (19, 2) | `BigDecimal`, comme `MoneyValue` : le bonus d'argent des tableaux donne des montants non entiers |
| `minimal_quality` | enum en texte | |

`CommissionDeliveredItemCountEntity` → table `t_commission_delivered_items` : une clé primaire composée `CommissionDeliveredItemCountKey` (`@EmbeddedId` : `board_id`, `type`, `minimal_quality`) et `item_count`. Une ligne compte les items livrés sur les commissions de ce type et de cette qualité demandée.

Les tables sont créées automatiquement. Il n'y a pas de colonne d'état : une commission est terminée quand `delivered_quantity = quantity`.

### Mappers

- `CommissionMapper` : `toEntity(draft)` crée une entité sans id ni livraison ; `toDomain(entity)`.
- `CommissionBoardMapper` : `toSpawnBoardEntity(slotsPerType)` et `toGuildBoardEntity(guildId, usageTaxRate)` créent les entités de départ, celle d'une guilde avec `CommissionBoardLevels.GUILD_BOARD_START` ; `copyChanges(board, entity)` recopie les niveaux, et la taxe d'un tableau de guilde ; `toSpawnBoard(entity)` et `toGuildBoard(entity)` reconstruisent un tableau typé, et `toDomain(entity)` choisit entre les deux selon que `guild_id` est nul ou non.

### Requêtes

`CommissionBoardJpaRepository` : `findByGuildId`, `findByGuildIdIsNull` (le spawn), et `incrementCompletedCommissionCount`.

`CommissionJpaRepository` : `findByBoardIdOrderById`, et `deleteByBoardId(boardId)` en JPQL avec `@Modifying(flushAutomatically = true, clearAutomatically = true)`.

`CommissionDeliveredItemCountJpaRepository` : clé `CommissionDeliveredItemCountKey`, `sumItemCount` et `deleteByBoardId`.

### `CommissionBoardRepositoryJpaAdapter` (→ `CommissionBoardRepository`)

Toutes les méthodes sont `@Transactional` (lecture seule pour les lectures). `getById` lève `CommissionBoardNotFoundException` si le tableau n'existe pas ; `findSpawnBoard` et `findByGuild` renvoient directement un `SpawnCommissionBoard` ou un `GuildCommissionBoard`. `save` relit l'entité et y recopie les changements, sans toucher au compteur de commissions terminées, que seule la livraison incrémente. `deleteByGuild` supprime d'abord les commissions et les compteurs du tableau, puis le tableau, dans la même transaction.

### `CommissionRepositoryJpaAdapter` (→ `CommissionRepository`)

`getById` lève `CommissionNotAvailableException` si la commission n'existe plus. `findCommissionsByBoard` les renvoie par id croissant. Les quantités passent d'entiers en base à des `ItemQuantity` dans le domaine.

**`recordDelivery(delivery)`**, dans une seule transaction :

1. relit la commission, ajoute les items livrés au compteur de son type et de sa qualité demandée (lu par sa clé, créé au besoin), puis ajoute la livraison à `delivered_quantity` de l'entité relue et l'enregistre ;
2. si la livraison termine la commission, incrémente le compteur du tableau.

Une panne de base annule toute la transaction. Les gains du livreur et de la guilde ne passent pas par ce dépôt : le service de livraison les verse ensuite par `PlayerPaymentPort` et `GuildIncomePort`. Il n'y a pas de contrôle de concurrence : tout s'exécute sur le thread principal, et la commission est relue juste avant dans le même appel.

## Points d'attention connus

- **Persistance non testée sur une vraie base** : elle n'a aucun test propre.
