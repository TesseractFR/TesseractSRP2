# Documentation du code — `commission-adapter`

Ce document décrit **ce que fait le code** de `commission-adapter` : chaque classe, ses appels et ses cas particuliers. Il complète la spec (`commission-adapter.md`, ce que le module doit faire) et la documentation du domaine (`commission-domain-doc.md`, dont il suppose la lecture).

Rôle du module : implémenter les ports `serverside` du domaine avec le serveur réel (JPA, YAML, ItemsAdder, Bukkit), et exposer les services du domaine aux joueurs (clic sur le tableau, menus). La pose de l'item du tableau dans le monde relève du moteur des structures. Il ne contient aucune règle métier.

## Carte du module

```
onl.tesseract.srp.commission.adapter
├── serverside                                        implémentations des ports du domaine
│   ├── jpa
│   │   ├── JpaCommissionBoardRepository              → CommissionBoardRepository
│   │   ├── JpaCommissionRepository                   → CommissionRepository
│   │   ├── CommissionBoardMapper, CommissionMapper   conversion domaine ↔ entités
│   │   ├── entity/CommissionBoardEntity, CommissionEntity, CommissionDeliveredItemCountEntity
│   │   └── repository/CommissionBoardJpaRepository, CommissionJpaRepository,
│   │       CommissionDeliveredItemCountJpaRepository   (Spring Data)
│   ├── catalog/SkillCustomItemCommissionCatalogRepository   → CommissionCatalogRepository
│   ├── yaml/YamlCommissionConfigRepository           → CommissionConfigRepository et CommissionCatalogConfig
│   │   yaml/CommissionConfig, CommissionRarityQuantity   configuration chargée et validée au démarrage
│   ├── guild/GuildServiceMembershipPort              → GuildMembershipPort
│   │   guild/GuildServiceBankPort                    → GuildBankPort
│   │   guild/GuildServiceIncomePort                  → GuildIncomePort
│   ├── payment/PlayerServicePaymentPort              → PlayerPaymentPort
│   └── material/CustomItemPlayerMaterialPort         → PlayerMaterialPort
└── userside
    ├── config/CommissionProvider                     déclaration Spring des services du domaine
    └── controller
        ├── event/CommissionBoardClickListener    clic sur le tableau
        │   event/GuildDeletionListener             suppression du tableau avec la guilde
        ├── menu/CommissionBoardMenu, CommissionDeliveryMenu, CommissionManagementMenu
        │   menu/CommissionDisplay                    lignes de lore des menus
        │   message/CommissionLabels                  libellés communs aux menus et au chat
        └── message/CommissionMessageFormatter, CommissionChatFormats
```

Schéma des appels :

```mermaid
flowchart TD
    JOUEUR[Joueur] --> FL[CommissionBoardClickListener]
    FL --> BM[CommissionBoardMenu]
    BM --> DM[CommissionDeliveryMenu]
    BM --> MM[CommissionManagementMenu]
    BM & DM & MM --> SVC[Services du domaine]
    SVC --> PORTS[Implémentations des ports]
```

## Assemblage : `CommissionProvider`

`@Configuration` Spring. Le domaine n'a aucune annotation Spring ; ce fichier déclare ses six services comme beans, et Spring y injecte les implémentations des ports **par type d'interface**. `CommissionBoardRefillService` reçoit comme source d'aléa le bean `Random` partagé, déclaré dans `common-adapter`.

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

### `JpaCommissionBoardRepository` (→ `CommissionBoardRepository`)

Toutes les méthodes sont `@Transactional` (lecture seule pour les lectures). `getById` lève `CommissionBoardNotFoundException` si le tableau n'existe pas ; `findSpawnBoard` et `findByGuild` renvoient directement un `SpawnCommissionBoard` ou un `GuildCommissionBoard`. `save` relit l'entité et y recopie les changements, sans toucher au compteur de commissions terminées, que seule la livraison incrémente. `deleteByGuild` supprime d'abord les commissions et les compteurs du tableau, puis le tableau, dans la même transaction.

### `JpaCommissionRepository` (→ `CommissionRepository`)

`getById` lève `CommissionNotAvailableException` si la commission n'existe plus. `findCommissionsByBoard` les renvoie par id croissant. Les quantités passent d'entiers en base à des `ItemQuantity` dans le domaine.

**`recordDelivery(delivery)`**, dans une seule transaction :

1. relit la commission, ajoute les items livrés au compteur de son type et de sa qualité demandée (lu par sa clé, créé au besoin), puis ajoute la livraison à `delivered_quantity` de l'entité relue et l'enregistre ;
2. si la livraison termine la commission, incrémente le compteur du tableau.

Une panne de base annule toute la transaction. Les gains du livreur et de la guilde ne passent pas par ce dépôt : le service de livraison les verse ensuite par `PlayerPaymentPort` et `GuildIncomePort`. Il n'y a pas de contrôle de concurrence : tout s'exécute sur le thread principal, et la commission est relue juste avant dans le même appel.

## Configuration : `YamlCommissionConfigRepository`

Lit `plugins/Tesseract/commission/commissions.yml` (chemin relatif au dossier du serveur). Le modèle est dans les ressources du plugin, qui le copie sur le serveur au démarrage s'il manque ; au premier démarrage, la copie n'est pas encore faite et le modèle est lu directement dans le jar. La classe implémente le port `CommissionConfigRepository` du domaine et l'interface `CommissionCatalogConfig` de l'adapter, qui sert au catalogue.

- **Chargement** : le fichier est lu une fois, à la création du bean, dans un record `CommissionConfig` ; une modification demande un redémarrage.
- **Validation au démarrage** : une valeur invalide empêche le démarrage au lieu de faire échouer un clic plus tard. `CommissionConfig` vérifie les taux (part du spawn strictement positive, XP, bonus et poids de rareté positifs ou nuls), les slots du spawn et des paliers d'emplacements (entre 1 et `CommissionBoardLevels.MAX_SLOTS`, soit 6, ce que le menu affiche) et les tiers de récolte (au moins 1) ; `UsageTaxRate` la taxe par défaut ; `CommissionQualityWeights` et `QuantityRate` les poids et coefficients de qualité ; `CommissionRarityQuantity` vérifie la quantité (au moins 1) et la variance ; `CommissionBoardUpgradeStep` le tier requis, et `MoneyValue` un prix positif ou nul. Les clés `cost` d'un palier et `value` du bonus d'argent sont obligatoires : Bukkit lirait une clé absente comme zéro, ce qui rendrait un palier gratuit sans prévenir. Une qualité, une rareté ou un type inconnu, ou une condition de livraison sans `quality`, est aussi refusé. Seules les erreurs qu'une modification du fichier peut produire sont vérifiées.

| Méthode | Clé | Absent du fichier |
|---|---|---|
| `getSpawnRewardRate()` | `spawn-reward-rate` | refusé au démarrage |
| `getMoneyBonusRate(level)` | `upgrades.money-bonus.<level>.value` | 0 |
| `getGuildXpPerLys()` | `guild-xp-per-lys` | 0 |
| `getDefaultUsageTaxRate()` | `default-usage-tax-percent`, pourcentage entier | refusé au démarrage |
| `getQualityWeights()` | `quality-weights.<QUALITÉ>` | qualité jamais tirée ; section vide refusée au démarrage |
| `getQuantityRate(qualité)` | `quantity-rate-by-quality.<QUALITÉ>` | 1 (`QuantityRate.NEUTRAL`) |
| `getSpawnSlotsPerType()` | `spawn-slots-per-type` | refusé au démarrage |
| `findUpgradeStep(type, level)` | voir ci-dessous | vide |
| `findAllHarvestTiers()` | `harvest-tiers` | table vide |
| `getRarityQuantity(rareté)` | `quantity-by-rarity.<RARETÉ>.quantity` et `.variance` | 300 et 0 (`CommissionRarityQuantity.DEFAULT`) |
| `getRarityWeight(rareté)` | `rarity-weights.<RARETÉ>` | 0 |

`findUpgradeStep` lit `upgrades.<amélioration>.<niveau>`, où l'amélioration est `board-tier`, `max-harvest-tier`, `max-craft-tier`, `harvest-slots`, `craft-slots` ou `money-bonus`. Un palier a un `cost`, un `board-tier` minimal (1 s'il est absent) et, pour le tier du tableau, des `deliveries` indexées par type : `HARVEST: { quality: GOOD, count: 100 }`. Une section absente signifie que le niveau maximal est atteint.

Le nombre de slots configurés ne doit pas dépasser 6 par type, le menu n'en affichant pas plus.

## Implémentations des ports

### `SkillCustomItemCommissionCatalogRepository` (→ `CommissionCatalogRepository`)

`findCatalogItemsByType(type)` :

- `HARVEST` : les items listés dans `harvest-tiers`, avec leur tier. Un item absent de la liste n'est jamais demandé.
- `CRAFT` : le résultat de toutes les recettes des compétences, lues avec `SkillService.findAllSkills()`. Si plusieurs recettes donnent le même item, le plus petit tier est retenu.

Un item sans prix (`customItemService.hasMoneyValue`) est ignoré avec un warning. Les items mis en configuration sont toujours chargés par ItemsAdder : leur chargement n'est pas vérifié. Pour les autres, le poids et la quantité viennent de la rareté : `customMaterial.rarity()`, ou `COMMON` pour un item vanilla.

`getUnitValue` lit `customItemService.getMoneyValue(material, quality)`. `findAllItemTiersByType` relit `harvest-tiers` ou parcourt les recettes de toutes les compétences ; un item retiré de la configuration ou des recettes en est absent, même si une commission en cours le demande encore.

### Ports de guilde

Tous s'appuient sur `GuildService` de `territory-domain` :

- `GuildServiceMembershipPort` : `isMember` compare la guilde du joueur à celle du tableau ; `canManageBoard` demande en plus le rang Adjoint ou chef ; `findMembersByGuild` lit les membres avec `getMemberIds`.
- `GuildServiceBankPort` : le solde vient de `getGuildMoney` et le retrait de `payFromBank`. Un retrait refusé, ou plus grand qu'une banque (`int`), lève `NotEnoughBankMoneyException`.
- `GuildServiceIncomePort` : verse la taxe par `depositToBank` et l'XP par `addXp`, qui publie aussi les montées de niveau de la guilde. Une taxe ou une XP nulle n'est pas versée.

### `PlayerServicePaymentPort` (→ `PlayerPaymentPort`)

`PlayerMoneyService.addMoney`, avec le `MoneyValue` converti en `int`. Un gain nul n'est pas versé, donc le montant reçu n'est jamais refusé. Le bean est nommé `commissionPlayerPaymentPort`, car le module contrat déclare une classe du même nom.

### `CustomItemPlayerMaterialPort` (→ `PlayerMaterialPort`)

S'appuie sur `CustomItemService`. Le retrait boucle sur les qualités :

- item custom : qualités de la qualité minimale à `EXCEPTIONAL`, la plus basse d'abord ;
- item vanilla : il n'a pas de qualité, donc une seule lecture en `POOR`, quelle que soit la qualité minimale.

La version groupée de `countAtLeast` (un ensemble de `CommissionItem`) compte chaque item une seule fois et renvoie une quantité pour chacun, zéro compris. Les items custom passent par `CustomItemService.getItemQuantitiesAtLeast`, qui lit l'inventaire une seule fois ; un item vanilla, sans qualité, est compté à part par `getItemQuantity`. La version simple délègue à la version groupée avec un seul item.

`removeAtLeast` ne recompte pas : le service vient de compter les items dans le même appel.

## Messages : `CommissionMessageFormatter`

Composant Spring qui construit tous les messages de chat, préfixés par `CommissionChatFormats`, en vert pour une réussite et en rouge pour un refus.

- `formatRefusal(exception)` : un `switch` sur la hiérarchie scellée `CommissionException`, avec un texte par exception, qui reprend les données qu'elle transporte (coût demandé, tier requis et actuel, livraisons faites et demandées, qualité minimale, taux refusé). Ajouter une exception au domaine fait échouer la compilation tant qu'elle n'a pas de texte.
- `formatDeliverySucceeded(commission, delivery)` : une seule ligne pour le livreur, ses items et ses lys (taxe déjà déduite, détaillée dans le menu avant la livraison), l'XP de sa guilde s'il en est membre, et « Commission terminée ! » au bout si c'est la dernière livraison.
- `formatGuildDeliveryNotice(livreur, commission, delivery)` : aux autres membres connectés de la guilde propriétaire (le livreur a déjà sa ligne), le nom du livreur, ses items et ce que gagne la guilde (taxe d'un externe, XP). Rien n'est envoyé au spawn ni si la guilde ne gagne rien.
- `formatMaterialName(material)` : le nom affiché d'un item, lu dans la configuration des items custom (`display_name`) ; un item vanilla garde un nom tiré de son identifiant (`IRON_ORE` → « Iron ore »). Les menus et les messages l'utilisent.
- Les messages d'information utilisent `COMMISSION_CHAT_FORMAT` : texte gris, valeurs en couleur (items en blanc, lys en vert, XP en bleu). `COMMISSION_CHAT_SUCCESS` reste pour les confirmations de gestion.
- Un message de confirmation pour une amélioration et pour un changement de taxe.

## Entrées : clic sur le tableau, menus, événements

### Listeners

`CommissionBoardClickListener` :

- `onFurnitureInteract` (`FurnitureInteractEvent` d'ItemsAdder) réagit au clic sur le tableau `BOARD_ITEM_ID` (`tesseract:commission_board`). L'événement est annulé, puis le tableau est choisi selon le chunk du tableau : celui de la guilde propriétaire, sinon celui du spawn, quel que soit le monde. `CommissionBoardMenu` s'ouvre ensuite.

### `CommissionBoardMenu`

Étend `ItemAdderMenu`, en 6 lignes sur 9 colonnes, avec le fond `tesseract:commission_board_menu`, déclaré dans `configs/gui/guis.yml` d'ItemsAdder. Sans texture installée, le menu s'ouvre sans fond et un warning est journalisé à chaque ouverture.

| Emplacement | Contenu |
|---|---|
| 0, 8 | Icône de récolte |
| 1, 2, 3, 10, 11, 12 / 7, 6, 5, 16, 15, 14 | Slots de récolte, public puis guilde |
| 27, 35 | Icône d'artisanat |
| 28, 29, 30, 37, 38, 39 / 34, 33, 32, 43, 42, 41 | Slots d'artisanat, public puis guilde |
| 45 | Informations : partage, paiement, public et guilde, taxe du tableau, remplacement des commissions |
| 53 | Gestion, pour les Adjoints et le chef |

Affichage d'un slot :

- au-delà du nombre de slots du type (`getSlotsFor`) : vitre grise « À débloquer » sur un tableau de guilde, rien au spawn, qui ne s'améliore pas ;
- commission ouverte : l'icône de l'item, avec `CommissionDisplay.describeCommission` en lore. Un clic ouvre `CommissionDeliveryMenu`, dont l'icône n'est construite qu'à ce moment, avec la livraison recalculée pour cette seule commission ;
- slot débloqué sans commission (catalogue vide) : rien, jusqu'à la prochaine ouverture du tableau.

À l'ouverture, `placeButtons` calcule une seule fois pour tout le tableau les livraisons (`computeDeliveries`) et les tiers (`findAllCommissionTiers`) : l'inventaire du joueur est compté une fois par `CommissionItem` (matériau et qualité minimale), l'appartenance à la guilde est lue une fois, et les recettes sont parcourues une fois par type.

Au spawn, les 12 slots de droite sont des vitres grises « Pas de commissions de guilde au spawn ». Pour un externe, ce sont des vitres grises « Réservé aux membres de la guilde ». Les étiquettes « PUBLIC » et « GUILDE » font partie de la texture.

`reopenWithUpToDateBoard(viewer)` relit le tableau (`openSpawnBoard` ou `openGuildBoard` selon son type) et ouvre un nouveau menu, ce qui rafraîchit l'affichage.

### `CommissionDeliveryMenu`

Étend `ItemAdderMenu`, en 3 lignes, avec le fond `tesseract:commission_board_delivery_menu` : « Confirmer » (11), la commission sans indication de clic (13), « Annuler » (15). « Confirmer » appelle `deliver`, affiche le résultat ou le refus dans le chat, prévient les autres membres connectés de la guilde de ce que la livraison lui rapporte (`findGuildMembersByBoard`), puis rouvre le tableau.

### `CommissionManagementMenu`

Étend `ItemAdderMenu`, en 5 lignes, avec le fond `tesseract:commission_board_upgrade_menu`. Il reçoit un `GuildCommissionBoard` : le tableau du menu principal n'ouvre la gestion que sur un tableau de guilde que le joueur peut gérer. Emplacements : en haut, le tier de récolte (9), les slots de récolte (11), le bonus d'argent (13), les slots d'artisanat (15) et le tier d'artisanat (17) ; sous la séparation, le tier du tableau (30) et la taxe (32) ; le bouton de retour commun `MENU_BACK_ARROW_BUTTON` (36) et les informations (44).

- Une amélioration affiche sa description, son niveau actuel, le suivant, son prix, le tier de tableau requis et, pour le tier du tableau, les livraisons faites sur le nombre demandé (« Items de récolte livrés : 37 / 100 », puis « sur des commissions de qualité Bonne ou plus », la qualité dans sa couleur), chaque condition en vert si elle est remplie et en rouge sinon. Au maximum, elle affiche « Niveau maximal atteint ».
- La taxe change de +5 % au clic gauche et de -5 % avec les autres clics. Hors limites, le service refuse et le refus s'affiche.
- Le bouton d'information affiche la banque de la guilde et le tier du tableau, explique le fonctionnement (le tier fixe jusqu'où vont les autres améliorations et monte avec les livraisons), puis le niveau maximal de chaque amélioration au tier actuel (`getMaxLevelAtBoardTier`).
- Après chaque action, le menu est reconstruit avec le tableau relu.

### `CommissionDisplay`

Lignes de lore et libellés : `describeCommissionHeader` (type et tier, ou type seul si l'item a quitté le catalogue), `describeCommission` (progression, qualité minimale, récompense, XP de guilde totale pour un membre, puis items, taxe, gain et XP pour un membre), `describeBoard(board, spawnRewardRate)` (au spawn, la part payée affichée vient de `spawn-reward-rate`), `describeUpgrade`, `formatUpgradeLevel(type, niveau, taux)`. Les libellés communs aux menus et au chat (type de commission, nom d'amélioration, pourcentages, taxe) sont dans `CommissionLabels`, du package `message` : les menus dépendent des messages, jamais l'inverse. Les libellés et couleurs de qualité viennent de `QualityDisplay` (`common-adapter`). Les descriptions sont construites avec `ItemLoreBuilder` de TesseractLib (`bullet`, `action`, `addField`), qui coupe les lignes à la largeur du lore.

## Liens avec les autres modules

- `territory-domain` : `GuildService` fournit la guilde d'un joueur, son rang, les membres d'une guilde et sa banque, et verse l'XP. La suppression d'une guilde publie `GuildDeletedEvent`, que `GuildDeletionListener` écoute pour supprimer son tableau.
- `skill-domain` : `SkillService.findAllSkills()` fournit les recettes au catalogue.
- `customItem` : `MoneyRepository.hasValue` et `CustomItemService.hasMoneyValue`.
- `common-adapter` : `ItemAdderMenu` s'ouvre sans fond, avec un warning, si la texture n'existe pas ; `QualityDisplay` y est partagé.
- `plugin` : dépendances vers les deux modules et modèle `Tesseract/commission/commissions.yml`.

## Flux complets

### Livraison

```mermaid
sequenceDiagram
    actor J as Joueur
    participant L as CommissionBoardClickListener
    participant B as CommissionBoardMenu
    participant D as CommissionDeliveryMenu
    participant S as CommissionDeliveryService
    participant R as JpaCommissionRepository
    participant M as CustomItemPlayerMaterialPort
    participant P as PlayerServicePaymentPort
    participant G as GuildServiceIncomePort
    J->>L: clic droit sur le tableau
    L->>B: open
    J->>B: clic sur une commission
    B->>D: open
    J->>D: confirmer
    D->>S: deliver
    S->>R: recordDelivery (progression, compteurs)
    S->>M: removeAtLeast
    S->>P: pay
    S->>G: addCommissionIncome (tableau de guilde)
    D->>J: message de réussite ou de refus
    D->>B: reopenWithUpToDateBoard
```

### Remplacement

Quand une livraison termine une commission, `CommissionBoardRefillService` génère la suivante et `replaceCommissions` fait le remplacement dans une transaction. Un joueur qui avait un menu ouvert reçoit « Cette commission n'est plus disponible » s'il confirme ensuite la commission remplacée.

## Points d'attention connus

- **Non testé en jeu ni sur une vraie base** : le module n'a aucun test propre.
- **Livraison non atomique** : la progression, le retrait des items et les paiements sont des étapes séparées. Une panne entre deux étapes laisse la progression avancée sans que tout soit appliqué ; c'est limité à une livraison.
- **Warnings répétés** : un item sans prix écrit un warning à chaque lecture du catalogue, donc à chaque génération.
- **Tableau du spawn** : tout tableau posé hors d'une guilde ouvre le tableau du spawn, y compris dans un campement.
- **Permission ItemsAdder** : la configuration ItemsAdder de l'item peut demander une permission, que le code ne gère pas.
- **Limite d'affichage** : le menu affiche au plus 6 slots par type, même si la configuration en permet plus.
