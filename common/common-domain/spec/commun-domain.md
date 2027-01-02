# Spec — `commun-domain`

## Objectif

Fournir les concepts partagés par les autres domaines : identité des joueurs (`PlayerId`), monnaie (`MoneyValue`), identifiant de compte (`AccountId`), coordonnées, qualité d’objet, monde SRP, événements et quelques résultats/erreurs métier. Le module ne porte pas d’API Bukkit dans ses modèles.

## Modèle et règles

- Le profil SRP du joueur (`SrpPlayer`, `PlayerRank`, grades, points d’illumination) vit dans le module dédié [player-domain](../../../player/player-domain/spec/player-domain.md), et les comptes d’argent dans [economy-domain](../../../economy/economy-domain/spec/economy-domain.md). `commun-domain` ne garde que les identifiants `PlayerId` et `AccountId` et l’exception générique `NotEnoughMoneyException`.
- `Coordinate` et `ChunkCoord` représentent les coordonnées monde et chunk utilisées par les domaines spatiaux. `WorldName` encapsule un nom de monde ; `SrpWorld` associe les mondes SRP à leur nom Bukkit.
- `Quality` est un référentiel partagé. `InteractionAllowResult` et `StaffSetRoleResult` codifient des résultats d’opérations métier.
- `EventPublisher` définit le port de publication sans imposer de bus d’événements.
- `PlayerLocationPort` (position d’un joueur, `Optional` vide s’il n’est pas connecté, et présence en ligne) et `TaskSchedulerPort` (timer récurrent arrêtable par le `Cancellable` renvoyé) sont des ports serveur génériques, réutilisables par tout domaine. La téléportation différée, qui s’en sert, vit dans le module dédié [teleportation-domain](../../../teleportation/teleportation-domain/spec/teleportation-domain.md).
- `SrpWorld.findByWorldName` recherche un monde par égalité de nom Bukkit et renvoie `Optional.empty()` en l’absence de correspondance.

## Interfaces et dépendances

Le domaine expose `EventPublisher`. Les autres modules peuvent réutiliser ses types. Le cœur des modèles ne doit pas dépendre d’une implémentation Bukkit ; les adaptateurs fournissent les intégrations concrètes.

## Critères d’acceptation

1. La résolution d’un nom Bukkit connu renvoie le `SrpWorld` correspondant ; un nom inconnu renvoie un `Optional` vide.

## Limites constatées

## Types partagés complémentaires

`Quality` est une échelle ordonnée de qualité dont `next()` progresse jusqu’à la qualité maximale (au maximum, elle reste plafonnée selon le code de l’enum). `InteractionAllowResult` encode les résultats d’autorisation d’interaction consommés par les domaines territoriaux. `StaffSetRoleResult` distingue succès, rôle identique, nécessité de désigner un nouveau chef et tentative de choisir la cible actuelle. `ItemTag` porte un identifiant d’objet, tandis que `WorldName`, `Coordinate` et `ChunkCoord` donnent des types explicites pour les emplacements et chunks. Le port `EventPublisher` laisse le mécanisme de publication à l’adaptateur.
