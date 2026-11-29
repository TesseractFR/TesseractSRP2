# Spécification — `teleportation-adapter`

## Périmètre et dépendances

Ce module branche `teleportation-domain` sur Bukkit, Spring et les services Tesseract. Il déclare `TeleportationService` et implémente les trois ports serveur propres à la téléportation. Il s’appuie sur `common-adapter` (`LocationMapper`, ports de position et de planification) et sur le service `SrpPlayerProfileService` de [player-domain](../../../player/player-domain/spec/player-domain.md) pour le délai du grade.

```mermaid
flowchart LR
    D[teleportation-domain] --> A[teleportation-adapter]
    A --> B[Bukkit]
    A --> C[Tesseract Core : boutique et animations]
    A --> P[player-domain : SrpPlayerProfileService]
```

## Assemblage

`TeleportationServiceProvider` déclare le bean `TeleportationService` avec ses cinq ports : les trois de ce module, plus `PlayerLocationPort` et `TaskSchedulerPort` fournis par `common-adapter`. Les adapters des autres fonctionnalités (menus et commandes de campement et de guilde dans `territory-adapter`) injectent ce service.

## Ports Bukkit

- `BukkitTeleportationPort` (`TeleportationPort`) : téléporte le joueur vers la `Location` reconstruite et vérifie si le chunk de destination est chargé.
- `BukkitTeleportationEffectsPort` (`TeleportationEffectsPort`) : applique cécité pendant `duration + 20` ticks et nausée pendant `duration * 1,75`, niveau d’effet 1 ; joue le son `BLOCK_PORTAL_TRIGGER` à volume et hauteur 1 ; résout `animationId` en `TeleportationAnimation` par `valueOf` puis lance l’animation au lieu ciblé ; retire la cécité ou envoie le message d’annulation.

Les opérations dépendant du joueur utilisent une recherche Bukkit par UUID et deviennent sans effet si le joueur est absent. L’accès à un monde de destination absent n’est pas protégé par `LocationMapper`.

## Réglages du joueur

`CoreTeleportationSettingsPort` (`TeleportationSettingsPort`) combine le délai de téléportation du grade SRP, lu via `SrpPlayerProfileService`, et le nom de l’animation active dans les informations de boutique du joueur (`BoutiqueService` de Tesseract Core).

## Limites

Un `animationId` inconnu lève une `IllegalArgumentException` (`valueOf`). Un monde de destination absent n’est pas géré.
