# Spécification — `common-adapter`

## Périmètre et dépendances

Ce module implémente des intégrations réutilisables des ports de `commun-domain` avec Bukkit, Spring, JPA et les services Tesseract. Il contient les conversions de coordonnées, les ports Bukkit génériques (position des joueurs, planificateur), des utilitaires d’entités et les composants de menus partagés.

```mermaid
flowchart LR
    D[Ports / types communs] --> A[common-adapter]
    A --> B[Bukkit et services Tesseract]
```

## Publication d’événements et commandes

- `DomainEventPublisher` implémente le port commun `EventPublisher` en transmettant chaque objet événement à Spring `ApplicationEventPublisher`.
- `SrpCommandInstanceProvider` implémente `CommandInstanceProvider` et résout les instances de classes via le contexte Spring, afin que le framework de commandes puisse obtenir des composants gérés et leurs dépendances injectées.

## Coordonnées

- `CoordinateMapper.toCoordinate(Location)` copie les coordonnées flottantes X/Y/Z et ajoute le chunk calculé à partir du bloc et du monde Bukkit.
- `ChunkCoordMapper.toChunkCoord(Location)` calcule X/Z de chunk par décalage de quatre bits des coordonnées de bloc; la surcharge `Chunk` prend directement les indices Bukkit. Les deux incluent le nom du monde.
- `LocationMapper.toLocation(Coordinate)` résout le monde par son nom via `Bukkit.getWorld` et reconstruit la `Location`. Il ne vérifie pas que le monde a été trouvé.

## Position des joueurs et planificateur

- `BukkitPlayerLocationPort` (`PlayerLocationPort`) : lit la position actuelle d’un joueur, renvoyée dans un `Optional` vide s’il n’est pas connecté, et sa présence en ligne.
- `BukkitTaskSchedulerPort` (`TaskSchedulerPort`) : planifie un timer récurrent avec le `TaskScheduler` de la lib ; l’objet `Cancellable` annule la tâche Bukkit associée.

Ces deux ports servent aujourd’hui à la téléportation différée, dont les adaptateurs Bukkit vivent dans [teleportation-adapter](../../../teleportation/teleportation-adapter/spec/teleportation-adapter.md).

## Menus partagés

- `BiMenu` gère un menu à inventaire supérieur et inférieur, l’ouverture, les clics, la fermeture, la boucle de rafraîchissement (`run`), les boutons du bas et les actions retour/fermer. Il permet d’ajouter un `AButton` à l’inventaire supérieur ou inférieur, de vider les deux zones séparément et de déléguer le cycle de vie aux hooks de menu.
- `CustomInventoryView` implémente Bukkit `InventoryView` autour de deux inventaires et d’un joueur, en exposant les inventaires, le type, le titre, le curseur, les lectures/écritures d’items et les conversions de slots. Les propriétés d’inventaire non prises en charge retournent `false`.
- `ItemAdderMenu` et `ItemAdderBiMenu` spécialisent les menus pour les fonds et boutons graphiques définis par namespace ItemAdder. Les boutons prédéfinis (`CustomMenuButton`) couvrent navigation, retour/fermeture, quantité, incréments/décréments et aides de recette/structure/information; leurs tags ont le préfixe `tesseract:`.

## Utilitaires Bukkit

- `MountableEntityChecker.isMountable` (package `entity`) reconnaît les montures vivantes : Pig, Strider, Horse, Donkey, Mule et Camel.
- `PlayerActorResolver.findPlayer` (package `player`) renvoie le joueur derrière un acteur : le `Player` lui-même, ou le tireur joueur d’un projectile ; sinon un `Optional` vide.
- `QualityDisplay` (package `userside.display`) associe à chaque `Quality` son libellé français et sa couleur ; `from` lève une `IllegalArgumentException` pour une qualité sans affichage.
- `ChestplateSlotFreer.tryFree` (package `player`) considère le slot libéré si vide ou si l’ajout du plastron à l’inventaire ne laisse aucun surplus. Le code tente une copie via l’ajout d’item, sans vider explicitement le slot d’armure.

## Limites

Les menus graphiques supposent les APIs ItemAdder et Tesseract disponibles. La conversion vers `Location` ne valide pas la résolution du monde.
