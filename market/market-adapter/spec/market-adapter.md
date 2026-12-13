# Spec — `market-adapter`

## Objectif

Relier le domaine marché au serveur. Le module implémente les ports `serverside` de `market-domain` avec JPA, YAML, Bukkit et les services des autres domaines. Il expose les services du domaine aux joueurs par des coffres de shop, des affichages flottants, des formulaires, des menus et des commandes. Il ne contient aucune règle métier : chaque décision (création, achat, rachat, annonce, taxe) est prise par un service du domaine.

Le module compile avec Paper 26.3, la version du serveur : les formulaires utilisent l'API Dialog, et l'affichage des shops une pancarte et un item au sol. La fenêtre d'enclume de l'hôtel des ventes, qui filtre les annonces à chaque lettre tapée, utilise InvUI 2.5.2 (licence MIT) : la bibliothèque de menus du projet ne gère pas l'enclume. InvUI utilise le code interne de Minecraft, propre à chaque version : la série 2.4 et suivantes vise Minecraft 26.3. Elle est embarquée dans le jar du plugin, sans relocalisation. Passer le serveur à une autre version de Minecraft demande de changer InvUI en même temps.

## Organisation

```
onl.tesseract.srp.market.adapter
├── serverside
│   ├── jpa         shops, annonces, boîtes de retrait
│   ├── yaml        configuration market.yml
│   ├── bukkit      coffres des shops, inventaires des joueurs
│   ├── rank        grade du joueur, rang de la guilde
│   └── …           ports vers player, territory, customItem, contract
└── userside
    ├── config      déclaration Spring des services du domaine
    └── controller
        ├── event   création et protection des coffres, clics, avis de la boîte de retrait
        ├── display pancarte et item flottant des shops
        ├── dialog  formulaires de création, de modification et de quantité
        ├── menu    annuaire, hôtel des ventes, annonces du joueur, boîte de retrait
        ├── command /shops, /hdv
        ├── task    purge des annonces expirées
        └── message textes affichés aux joueurs
```

## Implémentation des ports

| Port du domaine | Implémentation | Source |
|---|---|---|
| `ShopRepository` | `JpaShopRepository` | table `t_market_shops` |
| `AuctionListingRepository` | `JpaAuctionListingRepository` | table `t_market_listings` |
| `RetrievalBoxRepository` | `JpaRetrievalBoxRepository` | table `t_market_retrieval_items` |
| `ShopStockPort` | `BukkitChestShopStockPort` | contenu du coffre du shop |
| `PlayerInventoryPort` | `BukkitPlayerInventoryPort` | inventaire Bukkit du joueur |
| `AuctionInventoryPort` | `BukkitAuctionInventoryPort` | inventaire Bukkit du joueur ; un lot d'items custom est recréé par `CustomItemService` à partir du matériau, de la qualité et de la quantité, et sa taille de stack est celle de l'item recréé ; un parchemin est lu, retiré et recréé par `ContractScrollService` à partir de son contrat |
| `PlayerMoneyPort` | `PlayerServiceMoneyPort` | `PlayerMoneyService` |
| `GuildBankPort` | `GuildServiceBankPort` | `GuildService.payFromBank` et `depositToBank` |
| `TerritoryPort` | `TerritoryServiceTerritoryPort` | `CampementService.getByChunk` et `GuildService.getByChunk` |
| `GuildShopPermissionPort` | `GuildServiceShopPermissionPort` | rôle du joueur : chef ou adjoint |
| `PlayerRankPort` | `ServicePlayerRankPort` | grade du joueur, par `SrpPlayerProfileService` |
| `GuildRankPort` | `ServiceGuildRankPort` | rang de la guilde, par `GuildService` |
| `ShopLimitConfigPort`, `ListingLimitConfigPort` | `YamlMarketConfigRepository` | limites de `market.yml` par grade ou par rang |
| `CustomItemPort` | `CustomItemServiceItemPort` | `CustomItemService` |
| `ContractScrollPort` | `ContractServiceScrollPort` | `ContractScrollService.findValidContract` : un parchemin est valide tant que son contrat existe et n'a pas expiré |
| `AuctionConfigRepository` | `YamlMarketConfigRepository` | `plugins/Tesseract/market/market.yml` |

Un adapter utilise le service d'un autre domaine, jamais son repository.

## Comportement attendu

### Créer un shop

- Le joueur pose un conteneur — un coffre (simple ou double), un coffre piégé ou un tonneau — puis fait un clic gauche accroupi dessus avec l'item en main ; un simple clic gauche reste libre pour casser le coffre. L'item doit être simple (ni enchantement, ni nom, ni effet), et un côté du conteneur doit être libre pour la pancarte : la face cliquée, sinon l'avant, sinon un autre côté libre.
- Un formulaire (Dialog) demande le prix d'un item et le bois de la pancarte (chêne par défaut), puis propose deux boutons : « Vendre aux joueurs » ou « Racheter aux joueurs ». Le shop ne fait que l'opération choisie.
- À la validation, `ShopCreationService.createShop` décide. Un refus s'affiche en message ; une réussite pose la pancarte et l'item flottant.

### Pancarte et item flottant

- Comme sur l'ancien SRP, rien de lisible ne flotte au-dessus des coffres : plusieurs shops côte à côte restent lisibles. Une pancarte cirée, dans le bois choisi par le propriétaire, est posée contre le conteneur. Le texte s'écrit en couleurs sombres sur un bois clair et en couleurs claires sur un bois sombre (sapin, chêne noir, palétuvier, carmin, biscornu). Ses quatre lignes : ce que le joueur fait ici (« [ Acheter ] » ou « [ Vendre ] »), l'item, le prix unitaire (`12 lys / u`) et le stock (« Stock : 42 » ou « Rupture » pour un shop qui vend, « Place : 128 » ou « Complet » pour un shop qui rachète).
- L'item du shop repose sur le dessus, au centre du conteneur ou du double coffre : c'est un item au sol, petit, qui tourne sur lui-même comme tout item lâché. Personne ne le ramasse (joueurs, mobs, entonnoirs), il ne fusionne pas avec d'autres items et ne disparaît pas.
- La pancarte et l'item se mettent à jour après chaque transaction, chaque changement de conditions, chaque fermeture du coffre (`ShopContainerCloseListener`) et chaque agrandissement ou réduction du coffre.

### Commercer avec un shop

- Un clic droit d'un autre joueur sur la pancarte ou sur le coffre ouvre un seul formulaire, pour la seule opération du shop : « Acheter : <item> » ou « Vendre : <item> ». Il affiche le prix unitaire, ce que le shop peut fournir ou recevoir, ce que le joueur peut recevoir ou fournir, et la quantité maximale (`ShopTradeService.getTradeCapacity`). Le joueur saisit sa quantité et confirme.
- À la confirmation, `ShopTradeService.buy` ou `sell` décide, et le résultat s'affiche en message.
- La protection des territoires interdit aux étrangers d'ouvrir un coffre ou de cliquer une pancarte. Le listener des clics passe donc avant elle (`EventPriority.LOW`) : il annule le clic d'un client, que la protection ignore ensuite. Le clic d'un gestionnaire reste soumis à la protection.

### Gérer un shop

- Le gestionnaire ouvre le coffre normalement pour remplir le stock ou récupérer les items rachetés.
- Un clic droit du gestionnaire sur la pancarte ouvre la gestion : le prix et le bois de la pancarte (préremplis), « Enregistrer », « Passer en rachat » ou « Passer en vente », et « Supprimer le shop ». Changer de bois remplace la pancarte au même endroit.

### Protéger les shops

- Seul le propriétaire, ou un gestionnaire des shops de la guilde en ville, ouvre et casse un coffre de shop. Casser le coffre d'origine supprime le shop ; casser l'autre moitié d'un double coffre le ramène à un coffre simple.
- Coller un coffre au coffre d'un shop l'agrandit en double coffre (un tonneau reste toujours simple) : le stock et la place de rachat doublent. Seul un gestionnaire peut le faire ; les autres joueurs ne peuvent pas poser de coffre contre un coffre de shop.
- La pancarte ne se casse pas (on casse le coffre pour supprimer le shop) et ne se modifie pas.
- Les entonnoirs et wagonnets à entonnoir ne prennent ni ne déposent rien dans un coffre de shop, double compris, et les explosions ne détruisent ni le coffre ni la pancarte. L'identifiant du shop est inscrit dans les données du coffre d'origine et de la pancarte ; l'autre moitié d'un double coffre est reconnue par le double coffre. Ces protections le lisent sans passer par la base, et sans copier le bloc (`getState(false)`) : elles reviennent à chaque transfert d'entonnoir du serveur.

### Annuaire des shops

- `/shops` ouvre l'annuaire : les items vendus ou rachetés en shop, les plus échangés en premier, avec le nombre de shops qui les vendent et qui les rachètent.
- Un clic sur un item ouvre ses shops : les ventes à gauche, de la moins chère à la plus chère, les rachats à droite, du mieux payé au moins bien payé (vingt au plus de chaque), avec le lieu, le prix et la position du coffre.
- Un clic sur un shop téléporte au spawn de son lieu, sauf si le joueur s'y trouve déjà, et pose pendant cinq minutes une balise dorée sur le coffre dans sa barre de repères (`ShopWaypoint`).
- La téléportation passe par le module territory (`resolveSpawnDestination`, `TeleportationService`), qui prévient le joueur si le lieu n'a pas de spawn.

### Hôtel des ventes

- `/hdv` ouvre une fenêtre d'enclume. Son champ de texte sert de recherche : à chaque lettre, les annonces sont filtrées sur le nom de l'item ou du vendeur, sans tenir compte des majuscules ni des accents. Un parchemin se trouve aussi par le nom de l'item que son contrat demande : chercher un item montre ses lots et les contrats qui le demandent.
- Les cases du haut de l'enclume : une loupe (case vide, dessinée par la texture), le tri (plus récentes, prix croissant, prix décroissant, nom, expirent bientôt) et la qualité affichée (toutes, puis une à une). Par défaut, items custom et parchemins sont mélangés, de l'annonce la plus récente à la plus ancienne. Le filtre de qualité retient un parchemin dont le contrat demande au moins cette qualité.
- L'emplacement de l'inventaire montre trois lignes d'annonces paginées, avec le prix, le vendeur et le temps restant ; un clic demande confirmation avant l'achat. Sa dernière ligne porte les pages, un résumé, « Mes annonces », « Vendre un item », la boîte de retrait et « Effacer la recherche ».
- La recherche, le tri et la qualité sont conservés quand la fenêtre se rouvre, après un achat ou au retour d'un sous-menu.
- Le contrat d'un parchemin se lit en base : il est lu une fois par annonce à l'ouverture de la fenêtre, avec son icône (`AuctionItemView`). Une lettre tapée, un tri ou un filtre ne fait que filtrer et trier ces annonces, sans requête.
- La texture ItemsAdder `tesseract:auction_house_menu` (`gui/auction_house.png`, déclarée dans `configs/gui/guis.yml` du pack) couvre la fenêtre : son image de titre est décalée de 60 pixels vers la gauche, la position du titre d'une enclume. Sans ItemsAdder, la fenêtre reste une enclume vanilla.
- `/hdv sell` ouvre directement « Vendre un item » ; son bouton de retour mène à la fenêtre de l'hôtel des ventes.
- « Mes annonces », « Vendre un item » et la boîte de retrait sont des coffres de six lignes habillés des textures `tesseract:auction_listings_menu`, `tesseract:auction_sell_menu` et `tesseract:auction_retrieval_menu` (`gui/auction_listings.png`, `gui/auction_sell.png`, `gui/auction_retrieval.png`), décalées de 8 pixels comme les autres menus en coffre. Ce sont des `PagedMenu` de common-adapter, dont le titre vient de `TexturedMenuTitle`.
- « Vendre un item » liste les items custom de l'inventaire, par matériau et qualité, avec la quantité possédée, puis les parchemins dont le contrat est encore valide. Un clic ouvre un formulaire (quantité et prix du lot, ou prix seul pour un parchemin), puis une confirmation qui affiche le prix, le dépôt payé tout de suite, la taxe prélevée à la vente et la somme que le vendeur touchera.
- Un parchemin s'affiche comme dans l'inventaire : même texture, même nom et même description, construits par `ContractScrollDisplay` de contract-adapter, la seule classe qui les décrit. La ligne du PNJ à qui livrer reste propre à l'item du module contrat.
- Le quota d'annonces du joueur, « en cours / limite du grade », s'affiche en rouge une fois atteint : sur « Mes annonces », « Vendre un item » et l'information de l'hôtel des ventes, et sur l'information des deux sous-menus. « Vendre un item » remplace alors son action par « Limite de ton grade atteinte ».
- « Mes annonces » liste les annonces du joueur ; un clic retire l'annonce et l'objet part dans la boîte de retrait.
- La boîte de retrait rend un objet par clic, ou tous ceux qui rentrent dans l'inventaire. Le joueur est prévenu à la connexion s'il y a des objets à récupérer.
- `AuctionListingPurgeTask` rend les invendus toutes les cinq minutes, et une fois au démarrage du serveur.
- Un parchemin dont le contrat a expiré disparaît : son annonce est supprimée sans être rendue, et il est retiré de la boîte de retrait au lieu d'être récupéré, avec un message au joueur.
- Ces menus utilisent la bibliothèque de menus du projet : cinq lignes paginées et une ligne de boutons dont les coins changent de page (`PagedMenu`).

## Configuration

Le fichier `plugins/Tesseract/market/market.yml` est lu une fois au démarrage. Une section ou une clé absente, un grade ou un rang inconnu (les noms sont ceux de `PlayerRank` et de `GuildRank`), ou une valeur invalide empêche le démarrage, avec un message qui nomme la clé : une faute de frappe ne donne jamais une limite de zéro sans prévenir. Toutes les valeurs d'équilibrage y sont.

| Clé | Rôle |
|---|---|
| `shops.max-by-grade.<Grade>` | nombre de shops de campement par grade ; un grade absent n'a droit à aucun shop |
| `shops.max-by-guild-rank.<Rang>` | nombre de shops de ville par rang de guilde (`HAMEAU` à `CAPITALE`) ; un rang absent n'a droit à aucun shop |
| `auction.listing-duration-hours` | durée d'une annonce |
| `auction.max-listings-by-grade.<Grade>` | nombre d'annonces par grade ; un grade absent ne peut rien mettre en vente |
| `auction.deposit-per-stack` | coût de dépôt de chaque stack mis en vente, jamais rendu (10) |
| `auction.tax-percent` | taxe prélevée sur le prix à la vente, en pourcentage (5) |

## Contraintes

- Les formulaires refusent un nombre négatif comme une saisie illisible : les montants deviennent des `MoneyValue`, qui ne sont jamais négatifs. Le domaine refuse ensuite les valeurs hors règle (lot, prix nul, nombre de lots).
- Un débit plus grand qu'un solde (`int`) est impayable : `PlayerServiceMoneyPort.withdraw` lève `NotEnoughPlayerMoneyException` sans appeler le module player.

- Les messages du chat et les lignes des pancartes sont dans le formateur de messages du module ; les libellés d'un formulaire ou d'un menu vivent avec ce formulaire ou ce menu, qui les met en page (`DialogLayout`, `ItemLoreBuilder` de TesseractLib).
- Toute action d'un joueur qui touche le monde ou un inventaire s'exécute sur le thread principal.
