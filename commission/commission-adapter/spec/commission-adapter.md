# Spec — `commission-adapter`

*À lire avec `commission-domain.md`.*

## Périmètre

`commission-adapter` relie `commission-domain` au serveur : il implémente les ports `serverside` du domaine (JPA, YAML, modules voisins). Il ne contient aucune règle métier : tier, taxes, accès et concurrence sont décidés par le domaine.

```mermaid
flowchart TD
    S[Services du domaine] --> JPA[Dépôts JPA]
    JPA --> DB[(t_commission_boards, t_commissions, t_commission_delivered_items)]
    S --> G[Ports de guilde : GuildService]
    S --> PAY[PlayerPaymentPort : PlayerMoneyService]
    S --> MAT[PlayerMaterialPort : CustomItemService]
    S --> CAT[CommissionCatalogRepository : commissions.yml, SkillService, CustomItemService]
    S --> CFG[YAML commissions.yml]
```

## Organisation

```text
onl.tesseract.srp.commission.adapter
├── serverside
│   ├── jpa/JpaCommissionBoardRepository, JpaCommissionRepository, mappers, entity, repository
│   ├── catalog/SkillCustomItemCommissionCatalogRepository
│   ├── yaml/YamlCommissionConfigRepository, CommissionConfig
│   ├── guild/GuildServiceMembershipPort, GuildServiceBankPort, GuildServiceIncomePort
│   ├── payment/PlayerServicePaymentPort
│   └── material/CustomItemPlayerMaterialPort
└── userside
    ├── config/CommissionProvider
    └── controller
        └── event/GuildDeletionListener
```

`CommissionProvider` déclare les services du domaine comme beans Spring. Le module est déclaré dans le `pom.xml` racine et dans les dépendances du plugin.

## Persistance

Il n’y a aucune relation JPA vers un autre module : les joueurs et les guildes sont référencés par leur UUID. La conversion entre le domaine et les entités passe par `CommissionMapper` et `CommissionBoardMapper`.

**`t_commission_boards`** :

| Colonne | Remarque |
|---|---|
| `id` | Clé |
| `guild_id` | UUID, vide pour le spawn, unique |
| `board_tier`, `max_harvest_tier`, `max_craft_tier`, `harvest_slots`, `craft_slots`, `money_bonus_level` | Niveaux d’amélioration |
| `usage_tax_percent` | Pourcentage entier choisi par la guilde ; à la création, `default-usage-tax-percent` de la configuration |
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
- **Suppression d’une guilde :** `CommissionBoardService.deleteGuildBoard` supprime le tableau en base, avec ses commissions et ses compteurs, à la réception de `GuildDeletedEvent` publié par territory. Le meuble posé dans le monde relève du moteur des structures.

## Configuration

`YamlCommissionConfigRepository` lit `plugins/Tesseract/commission/commissions.yml`, chargé une fois au démarrage. Les valeurs ci-dessous illustrent la structure :

```yaml
quantity-by-rarity: { COMMON: { quantity: 300, variance: 50 }, RARE: { quantity: 60, variance: 50 } }
rarity-weights: { COMMON: 100, RARE: 20 }
quality-weights: { POOR: 30, NORMAL: 35, GOOD: 20, VERY_GOOD: 10, EXCEPTIONAL: 5 }
quantity-rate-by-quality: { POOR: 1.0, NORMAL: 0.8, GOOD: 0.6, VERY_GOOD: 0.4, EXCEPTIONAL: 0.25 }
spawn-reward-rate: 0.5
guild-xp-per-lys: 0.1
default-usage-tax-percent: 25
spawn-slots-per-type: 6
harvest-tiers:
  TITANE: 1
upgrades:
  board-tier:       { 2: { cost: 10000, deliveries: { HARVEST: { quality: GOOD, count: 200 }, CRAFT: { quality: GOOD, count: 100 } } } }
  max-harvest-tier: { 2: { cost: 5000, board-tier: 2 } }
  max-craft-tier:   { 2: { cost: 5000, board-tier: 2 } }
  harvest-slots:    { 2: { cost: 5000, board-tier: 1 }, 3: { cost: 20000, board-tier: 2 } }
  craft-slots:      { 2: { cost: 5000, board-tier: 1 }, 3: { cost: 20000, board-tier: 2 } }
  money-bonus:      { 1: { value: 0.02, cost: 5000, board-tier: 1 } }
```

## Ports et modules voisins

| Port du domaine | Implémentation |
|---|---|
| `GuildMembershipPort`, `GuildBankPort`, `GuildIncomePort` | `GuildService` : appartenance, rôle, membres, banque, taxe et XP des livraisons |
| `CommissionCatalogRepository` | `harvest-tiers` et `SkillService.findAllSkills` pour le catalogue, `CustomItemService.getMoneyValue` pour la valeur ; un item sans prix est ignoré avec un warning |
| `PlayerMaterialPort` | `CustomItemService`, boucle sur les qualités jusqu’à A7 (#70) |
| `PlayerPaymentPort` | `PlayerMoneyService.addMoney`, puis `MoneyService` à l’arrivée de B2 (#72) |

L’adapter utilise les services des autres domaines, jamais leurs repositories.

## Critères d’acceptation

1. Une panne de base pendant l’enregistrement de la livraison ne retire aucun item et ne verse rien.
2. Après un redémarrage, tableaux, commissions et progressions sont identiques.
3. Un changement de `commissions.yml` s’applique après un redémarrage, aux prochaines générations ; les commissions déjà générées ne changent pas.
4. Item sans prix : la génération ne plante pas, et un warning est journalisé. Une valeur de configuration invalide empêche le démarrage.
