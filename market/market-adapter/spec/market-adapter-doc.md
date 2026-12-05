# Documentation du code — `market-adapter`

Ce document décrit ce que fait le code actuel : chaque classe, ses appels et ses cas particuliers. La spec `market-adapter.md` décrit l'intention. La documentation du domaine (`market-domain/spec`) décrit les services, les ports et les exceptions métier dont il est question ici.

## 1. Carte du module

```
onl.tesseract.srp.market.adapter
├── serverside/                  implémentations des ports du domaine
│   ├── bukkit/                  BukkitChestShopStockPort            → ShopStockPort
│   │                            BukkitPlayerInventoryPort           → PlayerInventoryPort
│   │                            BukkitAuctionInventoryPort          → AuctionInventoryPort
│   │                            VanillaInventory (comptage des items simples)
│   ├── contract/                ContractServiceScrollPort           → ContractScrollPort
│   ├── customitem/              CustomItemServiceItemPort           → CustomItemPort
│   ├── jpa/                     JpaShopRepository, JpaAuctionListingRepository, JpaRetrievalBoxRepository
│   │   ├── ShopMapper, AuctionItemMapper
│   │   ├── entity/              ShopEntity, AuctionListingEntity, RetrievalItemEntity, AuctionItemEmbeddable
│   │   └── repository/          ShopJpaRepository, AuctionListingJpaRepository, RetrievalItemJpaRepository
│   ├── limit/                   YamlShopLimitPort, YamlListingLimitPort
│   ├── player/                  PlayerServiceMoneyPort              → PlayerMoneyPort
│   ├── territory/               TerritoryServiceTerritoryPort, GuildServiceShopPermissionPort, GuildServiceBankPort
│   └── yaml/                    YamlMarketConfigRepository          → AuctionConfigRepository, MarketLimitConfig
│                                MarketConfig
└── userside/
    ├── config/                  MarketProvider (services du domaine, horloge, démarrage de la purge)
    └── controller/
        ├── chest/               ShopContainers (identifiant du shop dans le coffre et la pancarte, moitiés d'un double coffre)
        ├── command/             AuctionHouseCommand (/hdv), ShopDirectoryCommand (/shops)
        ├── dialog/              ShopCreationDialog, ShopManagementDialog, ShopTradeDialog, ListingDialog,
        │                        ConfirmationDialog, DialogNumberReader
        ├── display/             ShopDisplay (pancarte et item flottant)
        ├── event/               ShopInteractListener, ShopProtectionListener,
        │                        ShopContainerCloseListener, RetrievalBoxNoticeListener
        ├── menu/                MarketMenuPages, MarketMenuEntry, MarketMenuIcons, MenuLore,
        │   │                    MarketMenuLayout et TexturedTitle (InvUI, enclume de l'hôtel des ventes)
        │   ├── auction/         AuctionHouseMenu, AuctionListingsMenu, AuctionSellMenu, RetrievalBoxMenu,
        │   │                    AuctionItemIcons, AuctionItemView, AuctionSearch, AuctionSort
        │   └── directory/       ShopDirectoryMenu, ShopOwnerMenu, ShopOwnerNavigation
        ├── message/             MarketMessageFormatter, MarketChatFormats
        └── task/                AuctionListingPurgeTask
```

## 2. Ports du domaine

| Classe | Ce qu'elle fait |
|---|---|
| `BukkitChestShopStockPort` | lit et modifie le contenu du coffre d'un shop, items simples seulement  ; un double coffre compte en entier |
| `BukkitPlayerInventoryPort`, `BukkitAuctionInventoryPort` (dont `findCustomItemLotsByPlayer`, par `CustomItemService`) | inventaire d'un joueur connecté ; un joueur hors ligne lève une `IllegalStateException` (les menus ne s'ouvrent qu'en ligne) ; un parchemin passe par `ContractScrollService` du module contrat |
| `PlayerServiceMoneyPort` | `PlayerMoneyService` du module player ; un débit refusé ou au-delà de `Integer.MAX_VALUE` lève `NotEnoughPlayerMoneyException`, aucun solde ne pouvant le payer |
| `GuildServiceBankPort` | `TODO` : refuse tout débit (`NotEnoughGuildMoneyException`) tant que la banque de guilde n'est pas reliée ; les shops de ville restent fermés. Son bean s'appelle `marketGuildBankPort`, car le module des commissions a une classe du même nom |
| `TerritoryServiceTerritoryPort`, `GuildServiceShopPermissionPort` | services du module territory : campement ou ville d'un chunk, chef ou adjoint |
| `ContractServiceScrollPort` | `ContractScrollService.findValidContract` : `isValid` si le contrat existe et n'a pas expiré, `findReward` sa récompense |
| `JpaShopRepository`, `JpaAuctionListingRepository`, `JpaRetrievalBoxRepository` | tables `t_market_shops`, `t_market_listings`, `t_market_retrieval_items` ; les montants sont stockés en `int` et redeviennent des `MoneyValue` dans les mappers |
| `YamlShopLimitPort`, `YamlListingLimitPort` | grade du joueur (`PlayerRank`) et limites de `market.yml` ; aucun shop de ville tant que la banque n'est pas reliée (`TODO`) |

## 3. Configuration

`YamlMarketConfigRepository` lit `market.yml` une fois, à la création du bean ; le plugin copie le fichier avant de démarrer Spring. Les limites sont des `EnumMap` indexées par `PlayerRank` et `GuildRank`. Une section ou une clé absente, un nom de grade ou de rang inconnu, une tranche de taxe sans `from` ou `rate` numérique, ou une valeur refusée par `MarketConfig` ou le domaine lève une `IllegalArgumentException` qui nomme la clé et empêche le démarrage.

## 4. Entrées des joueurs

- Les formulaires refusent un nombre négatif ou illisible (« nombre invalide ») ; les montants passent ensuite en `MoneyValue`.
- Toute action appelle un service du domaine dans un `try`, et `MarketMessageFormatter.formatRefusal` traduit chaque `MarketException` ; le `switch` est exhaustif sur la classe scellée.
- Un client n'a qu'un formulaire, celui de l'opération du shop (`ShopTradeDialog`), avec la quantité maximale que donne `ShopTradeService.getTradeCapacity`.
- `AuctionSellMenu` affiche les lots de `AuctionListingService.findSellableLotsBySeller`, triés par nom, puis le `TaxedSale` renvoyé par `AuctionTaxService` avant la confirmation ; le gain du vendeur n'est calculé que dans le domaine.
- Les montants s'affichent tous par `MarketMessageFormatter.formatAmount` (« 1200 lys ») ou `formatPrice`.

## 5. Menus

Seule la fenêtre d'enclume de l'hôtel des ventes (`AuctionHouseMenu`) utilise InvUI, pour filtrer à chaque lettre tapée. Les autres menus utilisent la bibliothèque du projet : `ItemAdderMenu` pour les menus texturés de l'hôtel des ventes, `Menu` pour l'annuaire et le commerce en shop. `MarketMenuPages` pagine sur cinq lignes et place les flèches dans les coins de la ligne de boutons. Les menus lisent l'heure dans l'horloge `marketClock`, la même que celle des services.

`AuctionItemIcons.view` lit une fois ce que les menus montrent d'un objet (`AuctionItemView` : nom, noms de recherche, qualités du filtre, icône et description) ; pour un parchemin, c'est la seule lecture de son contrat. `AuctionHouseMenu` construit à l'ouverture la vue et l'élément de menu de chaque annonce ; la recherche, le tri et le filtre de qualité ne font ensuite que filtrer et trier.

## 6. Listeners

| Listener | Sujet |
|---|---|
| `ShopInteractListener` | clics sur un coffre ou une pancarte : création, gestion, commerce ; priorité `LOW`, avant la protection des territoires |
| `ShopProtectionListener` | casse du coffre (suppression ou réduction), agrandissement, pancarte, explosions, entonnoirs, item flottant |
| `ShopContainerCloseListener` | met à jour la pancarte quand le coffre se referme |
| `RetrievalBoxNoticeListener` | prévient à la connexion qu'il y a des objets à récupérer |
