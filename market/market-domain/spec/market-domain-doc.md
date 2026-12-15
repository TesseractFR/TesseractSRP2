# Documentation du code — `market-domain`

Ce document décrit le comportement du code actuel. La spec `market-domain.md` décrit l'intention fonctionnelle. En cas d'écart, c'est le code qui fait foi pour le comportement observé.

Le domaine dépend uniquement de `common-domain`, pour `PlayerId`, `MaterialName`, `Quality`, `MoneyValue` et `ChunkCoord`. Il ne dépend ni de Bukkit, ni de Spring, ni de JPA, mais utilise Lombok (`@NonNull`, `@Getter`). Les accès au serveur passent par les ports `serverside`, implémentés dans `market-adapter`. Les services `userside` sont des classes concrètes, une par cas d'usage, que l'adapter assemble dans `MarketProvider`.

## 1. Carte du module

```
onl.tesseract.srp.market.domain
├── model/            PlayerGrade
│   ├── shop/         Shop, ShopDraft, ShopId, ShopLocation, ShopMode, ShopTerms, ShopTrade, ShopTradeCapacity,
│   │                 ShopOwner (scellée) : PlayerShopOwner, GuildShopOwner ; GuildId, TerritoryType,
│   │                 GuildRank, ShopLimit
│   ├── auction/      AuctionListing, AuctionListingDraft, ListingId, ListingQuota, AuctionPurchase,
│   │                 AuctionTax, AuctionTaxBracket, TaxedSale, RetrievalItem, RetrievalItemId,
│   │                 AuctionItem (scellée) : CustomItemLot, ContractScroll ; ContractId,
│   │                 ListingLimit
│   └── exception/    MarketException (scellée) et ses 31 sous-classes
└── port/
    ├── serverside/   PlayerMoneyPort, PlayerInventoryPort, CustomItemPort, PlayerRankPort
    │   ├── shop/     ShopRepository, ShopStockPort, TerritoryPort, GuildBankPort,
    │   │             GuildShopPermissionPort, GuildRankPort, ShopLimitConfigPort
    │   └── auction/  AuctionListingRepository, RetrievalBoxRepository, AuctionInventoryPort,
    │                 ContractScrollPort, ListingLimitConfigPort,
    │                 AuctionConfigRepository
    └── userside/
        ├── shop/     ShopCreationService, ShopManagementService, ShopTradeService,
        │             ShopDirectoryService, ShopAccessService
        └── auction/  AuctionListingService, AuctionListingWithdrawalService, AuctionListingPurgeService,
                      AuctionPurchaseService, AuctionBrowsingService, AuctionTaxService, RetrievalBoxService,
                      ContractScrollValidityService
```

```mermaid
flowchart LR
    CRE[ShopCreationService] --> SREPO[ShopRepository]
    CRE --> TER[TerritoryPort]
    CRE --> PRANK[PlayerRankPort]
    CRE --> GRANK[GuildRankPort]
    CRE --> LIM[ShopLimitConfigPort]
    MAN[ShopManagementService] --> DIR[ShopDirectoryService]
    MAN --> ACC[ShopAccessService]
    TRA[ShopTradeService] --> DIR
    TRA --> ACC
    TRA --> STOCK[ShopStockPort]
    TRA --> MONEY[PlayerMoneyPort]
    TRA --> BANK[GuildBankPort]
    LIS[AuctionListingService] --> AREPO[AuctionListingRepository]
    LIS --> INV[AuctionInventoryPort]
    LIS --> SCR[ContractScrollPort]
    LIS --> PRANK
    LIS --> LLIM[ListingLimitConfigPort]
    PUR[AuctionPurchaseService] --> AREPO
    PUR --> MONEY
    PUR --> BOX[RetrievalBoxRepository]
    PUR --> VAL[ContractScrollValidityService]
    VAL --> SCR
    WIT[AuctionListingWithdrawalService] --> AREPO
    WIT --> BOX
    PRG[AuctionListingPurgeService] --> AREPO
    PRG --> BOX
    PRG --> VAL
    RET[RetrievalBoxService] --> BOX
    RET --> VAL
    TAX[AuctionTaxService] --> CFG[AuctionConfigRepository]
```

## 2. Modèle

### Règle de validation

Les value objects sont des `record` validés dans leur constructeur. Un champ `@NonNull` à `null` lève une `NullPointerException`. Une valeur qui vient directement de la saisie d'un joueur lève l'exception métier, que l'adapter traduit en message ; toute autre valeur hors règle lève une `IllegalArgumentException`, car les services l'empêchent en amont.

| Type | Contenu | Validation |
|---|---|---|
| `ShopId`, `ListingId`, `RetrievalItemId` | `long value`, attribué par la base | au moins 1 |
| `ContractId` | `long value`, identifiant du contrat dans le module contrat | au moins 1 |
| `GuildId` | `UUID value` | non nul |
| `PlayerShopOwner`, `GuildShopOwner` | le joueur ou la guilde propriétaire | non nul |
| `ShopLocation` | monde et coordonnées du bloc ; `toChunkCoord` donne le chunk (`x >> 4`, `z >> 4`) | monde non blanc |
| `ShopTerms` | mode (`ShopMode` : `SELLING` ou `BUYING`) et prix unitaire (`MoneyValue`) ; `isSelling`, `isBuying` | non nuls ; un prix de 0 fait un shop de dons |
| `ShopTradeCapacity` | ce que le shop et le joueur peuvent échanger ; `getMaxQuantity` | aucune quantité négative |
| `ShopDraft` | propriétaire, position, matériau, conditions | non nuls |
| `ShopTrade` | shop, matériau, nombre d'items, total payé ou touché | au moins un item |
| `CustomItemLot` | matériau, qualité, quantité | au moins 1 item, sinon `InvalidLotQuantityException` |
| `ContractScroll` | `ContractId` | non nul |
| `AuctionListing`, `AuctionListingDraft` | vendeur, objet, prix, expiration (et identifiant pour l'annonce) | prix strictement positif |
| `AuctionTaxBracket` | prix de départ de la tranche, taux | taux de 0 à 100 % |
| `AuctionTax` | tranches | non vide, la première à 0, prix de départ croissants |
| `TaxedSale` | prix et taxe ; `getSellerEarnings` = prix − taxe | taxe au plus égale au prix |
| `AuctionPurchase` | annonce, `TaxedSale`, livraison dans la boîte de retrait | la vente est au prix de l'annonce |
| `RetrievalItem` | identifiant, propriétaire, objet | non nuls |
| `ListingQuota` | annonces en cours et limite du grade ; `isReached` | aucun nombre négatif |
| `ListingLimit` | nombre d'annonces autorisées ; `NONE` pour un grade absent de la configuration | pas négatif |
| `PlayerGrade` | nom du grade d'un joueur, pour ses shops et ses annonces | nom non blanc |
| `GuildRank` | nom du rang d'une guilde, pour ses shops | nom non blanc |
| `ShopLimit` | nombre de shops autorisés ; `NONE` pour un grade ou un rang absent de la configuration ; `isAboveThan` | pas négatif |

### `Shop`

L'agrégat porte son identifiant, son propriétaire, sa position, son matériau et ses conditions. Seules les conditions changent, par `changeTerms` : le prix, ou le mode quand le propriétaire bascule son shop. `computeTotal(quantité)` multiplie le prix unitaire par la quantité et lève `InvalidTradeQuantityException` pour une quantité nulle ; le total est un `MoneyValue`, qui ne déborde pas.

### `AuctionTax`

`computeTaxOn(price)` additionne, tranche par tranche, la part du prix comprise entre le départ de la tranche et celui de la suivante, multipliée par son taux, puis arrondit le total à l'unité inférieure. `applyTo(price)` renvoie le `TaxedSale` correspondant.

## 3. Services

| Service | Méthodes | Refus |
|---|---|---|
| `ShopCreationService` | `createShop(joueur, position, matériau, conditions)` : le propriétaire découle de la position (son campement, ou une ville dont il gère les shops) ; la limite est celle du grade ou du rang configuré, aucune sinon | item custom, coffre déjà shop, position interdite, limite atteinte |
| `ShopManagementService` | `changeTerms`, `deleteShop` | shop introuvable, joueur qui ne le gère pas |
| `ShopTradeService` | `getAvailableQuantity` (stock ou place libre, pour la pancarte), `getTradeCapacity`, `buy`, `sell` (au prix unitaire vu par le client) | shop introuvable, prix changé depuis l'ouverture, opération non proposée, commerce avec son propre shop, quantité nulle, stock, place ou fonds insuffisants |
| `ShopDirectoryService` | `getById`, `findShopByLocation`, `findShopsGroupByMaterial` | `getById` : shop introuvable |
| `ShopAccessService` | `canManage` : le propriétaire au campement, un gestionnaire de la guilde en ville | |
| `AuctionListingService` | `createListing`, `findSellableLotsBySeller` et `findSellableScrollsBySeller` (les lots d'items custom et les parchemins valides de l'inventaire), `getScrollMaxPrice`, `getQuota`, `findListingsBySeller` | prix nul, item vanilla, parchemin invalide ou au-dessus du plafond, quota atteint, objet absent de l'inventaire |
| `AuctionListingWithdrawalService` | `withdraw` : l'objet part dans la boîte de retrait du vendeur | annonce introuvable ou d'un autre vendeur |
| `AuctionListingPurgeService` | `purgeEndedListings` : rend les invendus dans la boîte de retrait, supprime les annonces de parchemins périmés | |
| `ContractScrollValidityService` | `findInvalidContract` : le contrat d'un parchemin périmé, vide pour un lot ou un parchemin valide | |
| `AuctionPurchaseService` | `buy` | annonce introuvable ou expirée, achat de sa propre annonce, parchemin invalide (l'annonce est supprimée), argent insuffisant |
| `AuctionTaxService` | `computeTaxedSale(prix)` : le `TaxedSale` annoncé au vendeur avant de confirmer | |
| `AuctionBrowsingService` | `findOngoingListings` : les annonces qui n'ont pas expiré, items custom et parchemins | |
| `RetrievalBoxService` | `findItemsByOwner`, `retrieve`, `retrieveAll` (ce qui rentre) ; un parchemin expiré est retiré de la boîte sans être rendu | objet introuvable ou d'un autre joueur, parchemin expiré, inventaire plein |

Le paiement, le coffre et l'inventaire ne sont pas dans une même transaction : tout s'exécute sur le thread principal, et chaque service vérifie tout avant le premier mouvement. Le débit vient en premier : un débit refusé lève l'exception du port (`NotEnoughPlayerMoneyException`, `NotEnoughGuildMoneyException`) et arrête l'opération sans rien déplacer.

## 4. Ports

Chaque port porte sa Javadoc : valeur renvoyée quand rien n'est trouvé, et effets. Les montants sont des `MoneyValue`.

## 5. Exceptions

`MarketException` est scellée ; ses 31 sous-classes sont dans `model/exception` et portent les données du refus (identifiants, quantités, montants en `MoneyValue`). Le domaine ne formate aucun message pour le joueur.

## 6. Tests

Chaque règle a un test JUnit 5 + Mockito : un fichier par service, `AuctionModelTest` et `ShopModelTest` pour les validations des value objects, et un fichier par modèle porteur de calculs (`AuctionTaxTest`, `ShopModeTest`, `ShopTermsTest`, `ShopTest`, `ShopTradeCapacityTest`, `ListingQuotaTest`, `ShopLimitTest`, `PlayerGradeTest`, `GuildRankTest`, `ListingLimitTest`).
