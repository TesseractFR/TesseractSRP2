# Spec — `market-domain`

## Objectif

Gérer tous les échanges d'items contre des lys entre joueurs, guildes et serveur. Le module ne crée jamais d'argent : il en déplace d'un joueur ou d'une guilde à l'autre, ou en retire du jeu (taxe de l'hôtel des ventes). Chaque catégorie d'items a son lieu, pour que les lieux ne se fassent pas concurrence :

| Lieu | Qui vend à qui | Items | Effet sur l'argent |
|---|---|---|---|
| Shop de campement | Un joueur vend et rachète | Vanilla | Déplacé entre joueurs |
| Shop de ville | Une guilde vend et rachète | Vanilla | Déplacé entre la banque de guilde et les joueurs |
| Hôtel des ventes | Les joueurs vendent aux joueurs, de partout | Custom et parchemins de contrat | Déplacé, et le dépôt et la taxe en retirent du jeu |

**Items custom et vanilla.** Un item custom est un item du module `customItem` : un matériau et une qualité. Tout le reste est vanilla, et le marché n'accepte que les items vanilla **simples** : un `Material` sans aucune donnée (ni enchantement, ni nom, ni effet de potion). Un item vanilla est désigné par son `MaterialName`. Un objet vanilla qui porte des données ne peut pas être vendu.

Le domaine ne dépend que de `common-domain` (`PlayerId`, `MaterialName`, `Quality`, `MoneyValue`, `ChunkCoord`), et de Lombok pour `@NonNull`. Il atteint les joueurs, les guildes, les territoires, les items et les contrats par ses ports `serverside`.

## Organisation

```
onl.tesseract.srp.market.domain
├── model
│   ├── shop        shops de campement et de ville
│   ├── auction     hôtel des ventes et boîte de retrait
│   └── exception   refus métier, sous la racine scellée MarketException
└── port
    ├── userside    un service par cas d'usage
    │   ├── shop, auction
    └── serverside  persistance, argent, territoires, items, contrats, configuration
        ├── shop, auction
        └── à la racine : les ports communs (argent du joueur, inventaire, items custom)
```

Les exceptions restent toutes dans `model/exception` : une classe scellée doit avoir ses sous-classes dans le même package.

## Shops de campement et de ville

Un seul système de shop. Seul le propriétaire change : un joueur au campement, une guilde en ville. Sur l'ancien serveur, les joueurs vendaient dans leurs parcelles et les guildes en ville ; le campement remplace la parcelle.

### Modèle

- Un `Shop` est un coffre posé dans le monde, simple ou agrandi en double coffre. Il porte son identifiant (`ShopId`), son propriétaire (`ShopOwner` : un joueur ou une guilde), sa position, l'item échangé (un seul par shop, toujours un item vanilla simple) et ses conditions (`ShopTerms`) :
  - un **mode** (`ShopMode`) : le shop **vend** l'item aux joueurs (`SELLING`), ou il le leur **rachète** (`BUYING`). Un shop ne fait qu'une des deux, pour qu'un joueur sache toujours ce qu'il fait devant un coffre ; pour vendre et racheter le même item, on pose deux shops ;
  - un **prix unitaire**, positif ou nul : à 0 lys, l'item s'échange gratuitement (shop de dons).
- **Le stock est le contenu du coffre.** Une vente retire les items du coffre, un rachat les y dépose. Le domaine lit et modifie ce stock par un port ; il ne le garde pas en base. Un coffre agrandi en double coffre compte en entier.
- Un shop de campement est posé dans le campement de son propriétaire. Un shop de ville est posé dans la ville de la guilde, par un joueur qui peut gérer les shops de la guilde (aujourd'hui le chef et les adjoints, via un port, en attendant la refonte des permissions de guilde).
- Le nombre de shops est limité : par le grade du joueur au campement, par le rang de la guilde en ville. Le marché ne connaît pas les grades et les rangs des autres modules : il les désigne par leur nom (`PlayerGrade` pour le joueur, `GuildRank` pour la guilde), et la configuration donne la limite de chacun (`ShopLimit`). Un grade ou un rang absent de la configuration n'a droit à aucun shop.
- Une transaction porte sur un nombre d'items au moins égal à 1 ; son prix est le prix unitaire multiplié par la quantité, en `MoneyValue`, qui ne déborde pas. Une quantité au-delà du stock ou de la place est refusée avant tout mouvement.

### Règles

- **Création** (`ShopCreationService.createShop`) : le joueur fixe l'item, le mode et le prix unitaire. Refusée si l'item est custom, si le coffre est déjà un shop, si l'emplacement n'est pas dans son campement (ou dans la ville de sa guilde avec le droit de la gérer), ou si la limite de shops est atteinte.
- **Modification et suppression** (`ShopManagementService`) : changer le prix, basculer entre vente et rachat, ou supprimer le shop, réservés au propriétaire du shop de campement ou à un gestionnaire des shops de la guilde. Supprimer un shop laisse le coffre et son contenu au propriétaire.
- **Disponibilité** (`ShopTradeService.getAvailableQuantity`) : ce que le shop peut encore échanger, affiché sur sa pancarte : son stock s'il vend, la place libre de son coffre s'il rachète.
- **Capacité d'échange** (`ShopTradeService.getTradeCapacity`) : avant de choisir sa quantité, le joueur voit ce que le shop peut fournir (stock) ou recevoir (place libre), et ce que lui-même peut recevoir (place) ou fournir (items possédés).
- **Prix accepté** : le client achète ou vend au prix qu'il a vu en ouvrant l'échange. Si le propriétaire l'a changé entre-temps, l'échange est refusé (`ShopPriceChangedException`) et rien ne bouge.
- **Achat** (`ShopTradeService.buy`) : le client achète un nombre d'items. Refusé si le prix a changé, si le shop ne vend pas, si la quantité est nulle, si le stock ne la couvre pas, si le client n'a pas l'argent ou la place dans son inventaire. Le client paie, l'argent va au propriétaire (solde du joueur ou banque de la guilde), les items passent du coffre à l'inventaire du client.
- **Rachat** (`ShopTradeService.sell`) : le client vend un nombre d'items. Refusé si le prix a changé, si le shop ne rachète pas, si la quantité est nulle, si le client n'a pas les items, si le coffre n'a pas la place, ou si le propriétaire n'a pas les fonds. L'argent est pris au propriétaire **au moment du rachat** : rien n'est réservé d'avance. Un coffre plein ou un propriétaire sans fonds arrête simplement le rachat.
- On ne commerce pas avec son propre shop, ni avec un shop de sa guilde quand on peut le gérer.
- **Annuaire** (`ShopDirectoryService`) : liste les items vendus ou rachetés en shop, et pour chacun les shops qui le vendent ou le rachètent, avec leur lieu et leur prix. Il retrouve aussi un shop par son identifiant ou par la position de son coffre.

## Hôtel des ventes

Le marché des producteurs : les joueurs y vendent les items custom et les parchemins de contrat qu'ils ont produits ou obtenus. On y cherche un item parmi toutes les annonces du serveur, et on les trie et les filtre par qualité, ce qu'aucun shop ne peut faire.

### Modèle

- Une `AuctionListing` porte son identifiant (`ListingId`), son vendeur, l'objet vendu, son prix et sa date d'expiration. L'objet vendu est soit un lot d'items custom (matériau, qualité, quantité), soit un parchemin de contrat (identifiant du contrat).
- La boîte de retrait d'un joueur, faite de `RetrievalItem`, garde les objets qui ne peuvent pas aller dans son inventaire : invendus, annonces retirées, achats faits avec un inventaire plein.

### Règles

- **Mise en vente** (`AuctionListingService.createListing`) : le vendeur paie le dépôt, puis l'objet quitte son inventaire et reste attaché à l'annonce. Refusée si l'objet n'est ni un item custom ni un parchemin, si un lot compte moins d'un item, si le prix est nul, si le vendeur a atteint son nombre d'annonces (fixé par grade dans la configuration), s'il n'a pas l'objet dans son inventaire dans la quantité annoncée, ou s'il ne peut pas payer le dépôt : l'objet reste alors dans son inventaire. La durée d'une annonce vient de la configuration (par exemple 3 jours).
- **Quota d'annonces** (`AuctionListingService.getQuota`) : les annonces en cours du vendeur et le nombre que son grade autorise (`ListingQuota`). Comme pour les shops, le marché désigne le grade par son nom (`PlayerGrade`, le même que pour les shops) et la configuration donne la limite de chacun (`ListingLimit`) ; un grade absent de la configuration n'a droit à aucune annonce. Le quota est atteint quand les annonces en cours égalent ou dépassent la limite ; les menus l'affichent.
- **Parchemins** : le prix est plafonné à une part de la récompense du contrat (configuration, 70 % proposé). Un parchemin dont le contrat a expiré ou n'existe plus ne peut pas être mis en vente. Le plafond est affiché au vendeur avant qu'il saisisse son prix (`AuctionListingService.getScrollMaxPrice`). Un parchemin est un simple item qui porte l'identifiant de son contrat : il n'appartient à personne et change de main librement.
- **Achat** (`AuctionPurchaseService.buy`) : refusé si l'annonce n'existe plus, si l'acheteur est le vendeur, s'il n'a pas l'argent, ou si le parchemin n'est plus valide (l'annonce est alors retirée). L'acheteur paie le prix ; le vendeur touche le prix moins la taxe, même hors ligne ; la taxe est retirée du jeu. L'objet va dans l'inventaire de l'acheteur, ou dans sa boîte de retrait s'il manque de place.
- **Dépôt** (`AuctionListingService.getDeposit`) : un montant fixe par stack mis en vente, payé à la mise en vente et jamais rendu, même si l'annonce se vend. Un lot compte ses stacks selon la taille de stack de son item, le dernier pouvant être incomplet ; un parchemin compte pour un stack. Une annonce à un prix que personne ne paiera coûte donc quelque chose à son vendeur.
- **Taxe** : un taux fixe de la configuration (5 % proposé), prélevé sur le prix à la vente et arrondi à l'unité inférieure. La taxe est la même pour tous les grades ; un grade plus élevé donne plus d'annonces, pas moins de taxe.
- **Retrait et expiration** : le vendeur retire sa propre annonce quand il veut (`AuctionListingWithdrawalService.withdraw`, `ListingNotOwnedException` pour l'annonce d'un autre), et l'objet part dans sa boîte de retrait. Une tâche régulière (`AuctionListingPurgeService.purgeEndedListings`) rend aussi dans la boîte de retrait les objets des annonces expirées, et supprime les annonces de parchemins dont le contrat n'est plus valide : un tel parchemin ne vaut plus rien, il n'est pas rendu.
- **Frais annoncés** (`AuctionListingService.getDeposit`, `AuctionTaxService.computeTaxedSale`) : avant de confirmer une mise en vente, le vendeur voit le dépôt, la taxe et la somme qu'il touchera. Le prix, la taxe et le gain forment un `TaxedSale`, le même que celui de l'achat : le gain du vendeur n'est calculé qu'à un endroit.
- **Boîte de retrait** (`RetrievalBoxService`) : le joueur récupère ses objets quand il a la place, un par un ou tous ceux qui rentrent. Il ne retire que les siens (`RetrievalItemNotOwnedException`). Un parchemin dont le contrat a expiré ne vaut plus rien et ne peut plus être recréé : il disparaît de la boîte au lieu d'être rendu, comme partout ailleurs.
- **Consultation** (`AuctionBrowsingService.findOngoingListings`) : les annonces qui n'ont pas expiré, items custom et parchemins ; l'hôtel des ventes les filtre et les trie ensuite, selon le choix du joueur.
- **Objets vendables** (`AuctionListingService.findSellableLotsBySeller` et `findSellableScrollsBySeller`) : les items custom de l'inventaire du vendeur, un lot par matériau et qualité, et ses parchemins dont le contrat est encore valide.

## Intégrité du modèle

- Tous les montants sont des `MoneyValue` : prix, totaux, dépôts, taxes, gains, et les montants des ports et des refus. Ils ne débordent jamais ; un montant qui dépasse un solde est simplement impayable.
- Les value objects sont des `record` dont le constructeur vérifie tout : `@NonNull` sur chaque objet, identifiants (`ShopId`, `ListingId`, `RetrievalItemId`, `ContractId`) au moins égaux à 1, monde d'un coffre renseigné, taux de la taxe entre 0 et 100 %, taxe au plus égale au prix, prix d'une annonce strictement positif, au moins un item par transaction.
- Une valeur qui vient directement de la saisie d'un joueur et que le modèle refuse lève l'exception métier, pour que l'adapter l'affiche : `CustomItemLot` (`InvalidLotQuantityException`), `AuctionListingDraft` et `TaxedSale` (`InvalidListingPriceException`, prix nul) et le calcul de prix de `Shop` (`InvalidTradeQuantityException`). Les services ne répètent pas ces contrôles. Les autres invariants lèvent une `IllegalArgumentException` : ce sont des erreurs de programmation.
- `Shop` ne change que par `changeTerms`.

## Refus métier

Tous les refus sont des exceptions métier qui héritent de la classe scellée `MarketException` : item interdit dans ce lieu, coffre déjà shop, emplacement hors du campement ou de la ville, limite de shops ou d'annonces atteinte, quantité ou prix invalide ou au-dessus du plafond, stock ou place insuffisants, prix du shop changé, fonds insuffisants, commerce avec soi-même, annonce disparue, annonce ou objet de boîte de retrait d'un autre joueur, parchemin invalide. Le domaine n'envoie aucun message : les adapters userside les traduisent pour le joueur.

## Interfaces et dépendances

Services côté utilisateur, un par cas d'usage : `ShopCreationService`, `ShopManagementService` (modifier et supprimer), `ShopTradeService`, `ShopDirectoryService`, `ShopAccessService` (qui gère un shop), `AuctionListingService`, `AuctionListingWithdrawalService`, `AuctionListingPurgeService`, `AuctionPurchaseService`, `AuctionBrowsingService`, `AuctionTaxService`, `RetrievalBoxService`, et `ContractScrollValidityService`, partagé par les services qui détectent un parchemin périmé.

Ports côté serveur :

| Port | Rôle |
|---|---|
| `ShopRepository`, `AuctionListingRepository`, `RetrievalBoxRepository` | Persistance des shops, des annonces et des boîtes de retrait |
| `ShopStockPort` | Lire, retirer et déposer des items dans le coffre d'un shop, connaître sa place libre |
| `PlayerInventoryPort` | Lire, retirer et donner des items vanilla au joueur, connaître sa place libre (shops) |
| `AuctionInventoryPort` | Savoir si le joueur a l'objet et la place pour le recevoir, le lui retirer et le lui donner, et la taille de stack d'un item |
| `PlayerMoneyPort` | Débiter et créditer le solde d'un joueur |
| `GuildBankPort` | Débiter et créditer la banque d'une guilde |
| `TerritoryPort` | Dire si une position est dans le campement d'un joueur ou dans la ville d'une guilde |
| `GuildShopPermissionPort` | Dire si un joueur peut gérer les shops de sa guilde |
| `PlayerRankPort` | Grade d'un joueur, par son nom (shops de campement et hôtel des ventes) |
| `GuildRankPort` | Rang d'une guilde, par son nom |
| `ShopLimitConfigPort` | Nombre de shops autorisés pour un grade ou un rang, lu dans la configuration |
| `ListingLimitConfigPort` | Nombre d'annonces autorisées pour un grade, lu dans la configuration |
| `CustomItemPort` | Dire si un matériau est un item custom |
| `ContractScrollPort` | Dire si un parchemin est valide, et donner la récompense de son contrat |
| `AuctionConfigRepository` | Durée des annonces, taux de la taxe, dépôt par stack, plafond des parchemins |

Dépendances vers les autres modules. Le module n'utilise que ce qui existe sur master : quand une fonctionnalité manque dans un autre module, l'adapter prend une valeur par défaut et porte un `TODO` qui nomme ce qu'il faudra relier.
- **territory** : l'appartenance d'une position à un campement ou à une ville, le rang de la guilde, le droit de gérer ses shops, et sa banque, débitée et créditée sans joueur (`payFromBank` et `depositToBank` de `GuildService`).
- **player** : le solde et le grade.
- **customItem** : la nature custom d'un item et sa qualité.
- **contract** : tout passe par `ContractScrollService` : le contrat d'un parchemin tant qu'il existe et n'a pas expiré (sa validité et sa récompense), et les parchemins d'un inventaire, à retirer et à recréer.

## Critères d'acceptation

1. Un item custom est refusé dans un shop ; un item vanilla est refusé à l'hôtel des ventes.
2. Un joueur ne crée pas de shop hors de son campement, ni dans une ville sans le droit d'en gérer les shops, ni au-delà de sa limite.
3. Un achat en shop transfère l'argent au propriétaire (solde ou banque) et les items du coffre au client ; sans stock, sans argent ou sans place, rien ne bouge.
4. Un rachat prend l'argent au propriétaire au moment du rachat ; si le propriétaire n'a pas les fonds ou si le coffre est plein, rien ne bouge.
5. Personne ne commerce avec son propre shop.
6. Une annonce n'est pas créée au-delà du nombre autorisé par le grade ; un parchemin n'est pas mis en vente au-dessus du plafond ni s'il est invalide.
7. À la mise en vente, le vendeur paie un dépôt par stack qui ne lui est jamais rendu ; à l'achat, il touche le prix moins la taxe. Ni le dépôt ni la taxe ne reviennent à personne.
8. Un objet qui ne rentre pas dans l'inventaire va dans la boîte de retrait, jamais au sol.
9. Une annonce expirée ou retirée rend l'objet dans la boîte de retrait du vendeur ; une annonce de parchemin expiré disparaît.

## Hors de cette spec

- Les parcelles en ville, le troc entre joueurs et les dons des membres au stock de la guilde.
- Les permissions fines de guilde et les règles de retrait de la banque de guilde (module territory).
- Les permissions des membres de confiance sur les shops de campement : en suspens.
- La barre de localisation pour guider vers un shop : à prototyper avec la dernière version de Paper.
- Les valeurs d'équilibrage : limites, durée, dépôt et taxe de l'hôtel des ventes.

## À faire plus tard : l'admin shop

L'admin shop est mis de côté ; il fera partie du module (sous-domaine `adminshop`) quand on y reviendra. Ce qui est déjà décidé :

- Le serveur vend les items de son catalogue, par lots et à prix fixe. Il ne rachète jamais.
- Le catalogue vient de la configuration et ne contient que des items introuvables en jeu (par exemple les œufs d'apparition quand les mobs sont restreints). Il ne vend jamais un item que les métiers ou l'artisanat produisent.
- L'argent payé est retiré du jeu, et n'est versé à personne. Achat refusé si le joueur n'a pas l'argent ou la place dans son inventaire.
- Un PNJ du spawn ouvre son menu : les items du catalogue, leur prix, et l'achat à la quantité.

## Valeurs par défaut retenues

- Un dépôt fixe par stack à la mise en vente (10 lys proposés), et une taxe de 5 % à la vente.
- La même durée d'annonce pour tous, réglée en configuration.
