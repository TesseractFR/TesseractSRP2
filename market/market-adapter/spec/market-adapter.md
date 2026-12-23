# Spec — `market-adapter` : hôtel des ventes

*À lire avec `market-domain.md`, qui décrit les règles.*

## Périmètre

`market-adapter` relie l'hôtel des ventes au serveur : il implémente les ports `serverside` du domaine et ouvre les menus aux joueurs. Il ne contient aucune règle métier.

## Persistance

Hibernate crée la table `t_market_listings` au démarrage, avec une ligne par annonce : vendeur (indexé), objet, prix, expiration. Les joueurs et les contrats sont référencés par leur identifiant, sans relation JPA vers un autre module.

`item_kind` dit si l'objet est un lot d'items custom (`material`, `quality`, `quantity`) ou un parchemin (`contract_id`).

Les annonces d'un vendeur sont servies par le cache commun ; la liste de toutes les annonces est relue en base.

## Configuration

La section `auction` de `market.yml` donne la durée des annonces, leur nombre par grade, le dépôt par stack et le taux de la taxe. Elle est lue une fois au démarrage ; une clé absente ou une valeur invalide empêche le démarrage.

## Inventaire

`BukkitAuctionInventoryPort` lit et modifie l'inventaire par `CustomItemService` pour les lots et par `ContractScrollService` pour les parchemins. Un lot n'est donné que s'il tient dans les cases vides : une pile entamée peut être d'une autre qualité.

## Interface

| Commande | Effet |
|---|---|
| `/hdv sell` | Choisir un item custom de l'inventaire à mettre en vente |

**Mise en vente** : le menu montre un lot par item et qualité, trié par nom. Un clic ouvre un formulaire de quantité et de prix, puis une confirmation avec le dépôt, la taxe et la somme que le vendeur touchera. Un refus du domaine s'affiche dans le chat et ne met rien en vente.
