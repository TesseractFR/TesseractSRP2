# Spec — `market-adapter` : hôtel des ventes

*À lire avec `market-domain.md`, qui décrit les règles.*

## Périmètre

`market-adapter` relie l'hôtel des ventes au serveur : il implémente les ports `serverside` du domaine et ouvre les menus aux joueurs. Il ne contient aucune règle métier.

## Persistance

Hibernate crée la table `t_market_listings` au démarrage, avec une ligne par annonce : vendeur (indexé), objet, prix, expiration. Les joueurs et les contrats sont référencés par leur identifiant, sans relation JPA vers un autre module.

`item_kind` dit si l'objet est un lot d'items custom (`material`, `quality`, `quantity`) ou un parchemin (`contract_id`).

Les annonces d'un vendeur sont servies par le cache commun ; la liste de toutes les annonces est relue en base.
