# Spec — `teleportation-domain`

## Objectif

Orchestrer la téléportation différée d’un joueur : effets et animation au départ, déplacement à la fin d’un délai, annulation si le joueur bouge. Le domaine dépend uniquement de `common-domain` (`PlayerId`, `Coordinate`, `PlayerLocationPort`, `TaskSchedulerPort`). Il ne dépend ni de Bukkit, ni de Spring, ni de JPA, ni d’un autre domaine : le délai du grade et l’animation choisie lui arrivent par `TeleportationSettingsPort`.

## Cas d’usage

`TeleportationService` est le seul service du domaine. Il propose quatre surcharges de `teleport` :

- `teleport(player, destination)` et `teleport(player, destination, callback)` lisent la durée et l’animation du joueur via `TeleportationSettingsPort`, puis utilisent la surcharge complète.
- `teleport(player, destination, duration, animationId)` et `teleport(player, destination, duration, animationId, callback)` prennent la durée et l’animation en paramètres.

Les surcharges sans callback passent une action vide ; dans les autres, le callback est obligatoire. La surcharge complète valide les références (`NullPointerException`) et rejette une durée négative (`IllegalArgumentException`).

## Déroulement

1. Si le joueur n’est pas connecté (position introuvable), rien n’est lancé et le callback n’est pas exécuté.
2. Sinon, le service mémorise la position de départ, applique les effets et le son, lance l’animation au départ et, si le chunk de destination est déjà chargé, à destination également.
3. Un timer déclenché immédiatement puis toutes les 10 ticks accumule le temps par tranches de 10. À expiration, il s’arrête, téléporte le joueur et exécute le callback.
4. Avant l’expiration, la déconnexion du joueur arrête le timer sans message. Un changement de bloc (monde ou coordonnées entières), ou une position courante introuvable, annule la téléportation : le timer s’arrête, la cécité est retirée et le message d’annulation est envoyé. Une simple rotation ou un déplacement dans le même bloc ne l’annule pas.

Les durées ne sont pas nécessairement multiples de 10 : l’expiration est arrondie au prochain tick de vérification.

## Ports

| Port | Rôle | Implémentation |
| --- | --- | --- |
| `TeleportationPort` (serverside) | déplacer le joueur et savoir si le chunk de destination est chargé | `BukkitTeleportationPort` dans `teleportation-adapter` |
| `TeleportationEffectsPort` (serverside) | effets de potion, son de portail, animation, retrait de la cécité et message d’annulation | `BukkitTeleportationEffectsPort` dans `teleportation-adapter` |
| `TeleportationSettingsPort` (serverside) | délai du grade et animation choisie par le joueur | `CoreTeleportationSettingsPort` dans `teleportation-adapter` |
| `PlayerLocationPort` (de `common-domain`) | position du joueur, vide s’il n’est pas connecté, et présence en ligne | `BukkitPlayerLocationPort` dans `common-adapter` |
| `TaskSchedulerPort` (de `common-domain`) | timer récurrent, arrêtable par le `Cancellable` renvoyé | `BukkitTaskSchedulerPort` dans `common-adapter` |

## Critères d’acceptation

1. Un joueur non connecté n’est pas téléporté et aucun effet n’est joué.
2. Le joueur est téléporté une fois le délai écoulé, puis le callback est exécuté.
3. Un changement de bloc avant la fin du délai annule la téléportation, retire la cécité et prévient le joueur ; le callback n’est pas exécuté.
4. Un callback absent ou une durée négative sont refusés.
