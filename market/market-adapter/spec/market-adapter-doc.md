# Documentation du code — `market-adapter`

Ce document décrit ce que fait le code actuel : chaque classe, ses appels et ses cas particuliers. La spec `market-adapter.md` décrit l'intention. La documentation du domaine (`market-domain/spec`) décrit les services, les ports et les exceptions métier dont il est question ici.

## 1. Carte du module

```
onl.tesseract.srp.market.adapter
├── mapper/                      MaterialMapper (matériau du domaine vers Bukkit)
├── serverside/                  implémentations des ports du domaine
│   ├── bukkit/                  BukkitChestShopStockPort            → ShopStockPort
│   │                            BukkitPlayerInventoryPort           → PlayerInventoryPort
│   │                            BukkitAuctionInventoryPort          → AuctionInventoryPort
│   ├── contract/                ContractServiceScrollPort           → ContractScrollPort, ContractIdMapper
│   ├── customitem/              CustomItemServiceItemPort           → CustomItemPort
│   ├── jpa/                     JpaShopRepository, JpaAuctionListingRepository, JpaRetrievalBoxRepository
│   │   ├── ShopMapper, AuctionItemMapper
│   │   ├── entity/              ShopEntity, AuctionListingEntity, RetrievalItemEntity, AuctionItemEmbeddable, AuctionItemKind
│   │   └── repository/          ShopJpaRepository, AuctionListingJpaRepository, RetrievalItemJpaRepository
│   ├── player/                  PlayerServiceMoneyPort              → PlayerMoneyPort
│   ├── rank/                    ServicePlayerRankPort               → PlayerRankPort
│   │                            ServiceGuildRankPort                → GuildRankPort
│   ├── territory/               TerritoryServiceTerritoryPort, GuildServiceShopPermissionPort, GuildServiceBankPort
│   └── yaml/                    YamlMarketConfigRepository          → ShopLimitConfigPort, ListingLimitConfigPort,
│                                                                      AuctionConfigRepository
│                                MarketConfig
└── userside/
    ├── config/                  MarketProvider (services du domaine, horloge, démarrage de la purge)
    └── controller/
        ├── chest/               ShopContainers (identifiant du shop dans le coffre et la pancarte), ShopFinder
        ├── command/             AuctionHouseCommand (/hdv), ShopDirectoryCommand (/shops)
        ├── dialog/              ShopCreationDialog, ShopManagementDialog, ShopTradeDialog, ShopFormInput, ListingDialog,
        │                        ListingInput, ConfirmationDialog, DialogLayout, DialogNumberReader
        ├── display/             ShopDisplay (pancarte et item flottant), SignWood
        ├── event/               ShopCreationListener, ShopManagementListener, ShopTradeListener,
        │                        ShopBlockProtectionListener, ShopFloatingItemListener, ShopContainerCloseListener,
        │                        RetrievalBoxJoinListener
        ├── menu/                MarketMenuIcons,
        │   │                    MarketMenuLayout et TexturedTitle (InvUI, enclume de l'hôtel des ventes)
        │   ├── auction/         AuctionHouseMenu, AuctionSellerMenus, AuctionSellMenu, AuctionListingsMenu, RetrievalBoxMenu,
        │   │                    AuctionItemIcons, AuctionItemView, AuctionSearch, AuctionSort
        │   └── directory/       ShopDirectoryMenu, ItemShopsMenu, ShopOwnerDisplay, ShopOwnerTeleporter, ShopWaypoint
        ├── message/             MarketMessageFormatter, MarketChatFormats
        └── task/                AuctionListingPurgeTask
```

## 2. Ports du domaine

| Classe | Ce qu'elle fait |
|---|---|
| `BukkitChestShopStockPort` | lit et modifie le contenu du coffre d'un shop, items simples seulement ; un double coffre compte en entier |
| `BukkitPlayerInventoryPort`, `BukkitAuctionInventoryPort` (dont `findCustomItemLotsByPlayer`, par `CustomItemService`) | inventaire d'un joueur connecté ; un joueur hors ligne lève une `IllegalStateException` (les menus ne s'ouvrent qu'en ligne) ; un parchemin passe par `ContractScrollService` du module contrat |
| `PlayerServiceMoneyPort` | `PlayerMoneyService` du module player ; un débit refusé ou au-delà de `Integer.MAX_VALUE` lève `NotEnoughPlayerMoneyException`, aucun solde ne pouvant le payer |
| `GuildServiceBankPort` | `GuildService.payFromBank` et `depositToBank` ; un débit refusé ou au-delà de `Integer.MAX_VALUE` lève `NotEnoughGuildMoneyException`. Son bean s'appelle `marketGuildBankPort`, car le module des commissions a une classe du même nom |
| `TerritoryServiceTerritoryPort`, `GuildServiceShopPermissionPort` | services du module territory : campement ou ville d'un chunk, chef ou adjoint |
| `ServicePlayerRankPort`, `ServiceGuildRankPort` | nom du `PlayerRank` du joueur et du `GuildRank` de la guilde, en `PlayerGrade` et `GuildRank` du marché |
| `ContractServiceScrollPort` | `ContractScrollService.findValidContract` : `isValid` si le contrat existe et n'a pas expiré |
| `JpaShopRepository`, `JpaAuctionListingRepository`, `JpaRetrievalBoxRepository` | tables `t_market_shops`, `t_market_listings`, `t_market_retrieval_items` ; les montants sont stockés en `int` et redeviennent des `MoneyValue` dans les mappers |

## 3. Configuration

`YamlMarketConfigRepository` lit `market.yml` une fois, à la création du bean ; au premier démarrage, le plugin n'a pas encore copié le fichier et la configuration livrée avec le plugin est lue à sa place. Les noms des grades et des rangs sont vérifiés sur `PlayerRank` et `GuildRank`, puis les limites sont indexées par `PlayerGrade` et `GuildRank` du marché. Une section ou une clé absente, un nom inconnu, ou une valeur refusée par `MarketConfig` ou le domaine lève une `IllegalArgumentException` qui nomme la clé et empêche le démarrage.

## 4. Entrées des joueurs

- Les formulaires refusent un nombre négatif ou illisible (« nombre invalide ») ; les montants passent ensuite en `MoneyValue`.
- Toute action appelle un service du domaine dans un `try`, et `MarketMessageFormatter` traduit chaque `MarketException` ; le `switch` est exhaustif sur la classe scellée. Le refus s'affiche sous le préfixe « [Shop] » (`formatRefusal`) ou « [Hôtel des ventes] » (`formatAuctionRefusal`).
- Un client n'a qu'un formulaire, celui de l'opération du shop (`ShopTradeDialog`), avec la quantité maximale que donne `ShopTradeService.getTradeCapacity`.
- `AuctionSellMenu` affiche les lots de `AuctionListingService.findSellableLotsBySeller`, triés par nom, puis une confirmation avec le prix, le dépôt de `AuctionListingService.getDeposit` et le `TaxedSale` de `AuctionTaxService` : le dépôt, la taxe et le gain du vendeur ne sont calculés que dans le domaine.
- Une mise en vente faite ouvre « Mes annonces ».
- Les montants s'affichent tous par `MarketMessageFormatter.formatAmount` (« 1200 lys ») ou `formatPrice`.

## 5. Menus

Seule la fenêtre d'enclume de l'hôtel des ventes (`AuctionHouseMenu`) utilise InvUI, pour filtrer à chaque lettre tapée. Les autres menus utilisent la bibliothèque du projet : les listes étendent `PagedMenu` de common-adapter, qui pagine sur cinq lignes et place les flèches dans les coins de la ligne de boutons, et les menus texturés de l'hôtel des ventes composent leur titre avec `TexturedMenuTitle`. Les descriptions sont construites avec `ItemLoreBuilder` de TesseractLib (`bullet`, `action`, `addField`). Les menus lisent l'heure dans l'horloge `marketClock`, la même que celle des services.

`AuctionItemIcons.view` lit une fois ce que les menus montrent d'un objet (`AuctionItemView` : nom, noms de recherche, qualités du filtre, icône et description) ; pour un parchemin, c'est la seule lecture de son contrat, affiché en français par `ContractScrollDisplay` tant que les menus du marché ne sont pas traduits. `AuctionHouseMenu` construit à l'ouverture la vue et l'élément de menu de chaque annonce ; la recherche, le tri et le filtre de qualité ne font ensuite que filtrer et trier.

## 6. Listeners

| Listener | Sujet |
|---|---|
| `ShopCreationListener` | clic gauche accroupi sur un conteneur : formulaire de création |
| `ShopManagementListener` | clic droit du gestionnaire sur la pancarte : formulaire de gestion |
| `ShopTradeListener` | clic droit d'un client : formulaire de commerce ; priorité `LOW`, avant la protection des territoires |
| `ShopBlockProtectionListener` | casse du coffre (suppression ou réduction), agrandissement, pancarte, explosions, entonnoirs |
| `ShopFloatingItemListener` | item flottant : ni ramassé, ni fusionné, ni disparu |
| `ShopContainerCloseListener` | met à jour la pancarte quand le coffre se referme |
| `RetrievalBoxJoinListener` | prévient à la connexion qu'il y a des objets à récupérer |
