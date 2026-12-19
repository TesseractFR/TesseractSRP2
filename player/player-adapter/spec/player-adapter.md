# Spécification — `player-adapter`

## Périmètre et dépendances

Ce module branche `player-domain` sur Bukkit, Spring et JPA. Il déclare les services du domaine dans `PlayerProvider`, implémente la persistance du profil SRP et de la boîte aux lettres, et porte les commandes et les menus des grades et de la boîte aux lettres.

```mermaid
flowchart LR
    D[player-domain] --> A[player-adapter]
    A --> C[Commandes et menu Bukkit]
    A --> J[Spring Data JPA]
    J --> DB[(t_srp_player, t_player_mailbox_item)]
```

## Assemblage

`PlayerProvider` déclare un bean par service du domaine : `SrpPlayerProfileService`, `PlayerRankService`, `PlayerMoneyService`, `PlayerIlluminationService`, `MailboxDepositService` et `MailboxRetrievalService`. Le port `PlayerLedgerPort` est fourni par `plugin` (`MoneyLedgerPlayerLedgerPort`), et `EventPublisher` par `common-adapter`.

## Persistance du profil SRP

`SrpPlayerEntity` mappe la table `t_srp_player` : UUID (clé), grade stocké comme chaîne d’enum, argent, identifiant de titre et points d’illumination. L’entité est cacheable avec la stratégie Hibernate `READ_WRITE`. `toDomain` et `fromDomain` convertissent entre l’entité et `SrpPlayer`.

`SrpPlayerJpaRepository` est le dépôt Spring Data JPA. `JpaPlayerRepository` implémente `PlayerRepository` : `findById` cherche par UUID et retourne un `Optional` vide en l’absence de ligne ; `save` mappe vers l’entité, persiste, puis retourne le modèle reconstruit.

## Boîte aux lettres

- `MailboxItemEntity` mappe la table `t_player_mailbox_item` : identifiant, UUID du joueur et pile sérialisée (`MEDIUMTEXT`). `MailboxItemRepositoryJpaAdapter` s’appuie sur `CachedRepositoryJpaAdapter`, avec un cache par identifiant et par joueur. Une ligne modifiée à la main en base n’est vue qu’après une heure sans lecture ou un redémarrage.
- `SerializedItemMapper` convertit une pile Bukkit avec la sérialisation de Paper, en Base64. Toutes les données sont gardées (nom, qualité, identifiant de contrat…), et Paper met à jour les items d’une ancienne version de Minecraft. Un autre module l’utilise pour déposer ses objets avec `MailboxDepositService`, une pile à la fois.
- `BukkitItemReceptionPort` compte les cases vides et la place restante des piles identiques.
- `/mailbox` (`MailboxCommand`) ouvre `MailboxMenu`, un `PagedMenu` : un clic récupère un objet, un bouton récupère tout ce qui rentre.
- `MailboxJoinListener` prévient le joueur à sa connexion si des objets l’attendent.
- Un parchemin de contrat expiré pendant son attente est rendu, puis retiré de l’inventaire par `ContractScrollCleanupListener` (contract-adapter). Ce listener nettoie aussi les inventaires qui s’ouvrent : l’icône d’un parchemin expiré peut manquer dans le menu.

## Commandes et menu

- `/rank` (`RankCommand`) ouvre `PlayerRankProgressMenu`, qui affiche les grades en ligne défilante avec la progression du solde vers le grade suivant. Un clic sur le grade suivant appelle `PlayerRankService.buyNextRank` ; en cas de succès, un son de montée de niveau est joué et la vue défile vers le nouveau grade.
- Sous-commandes de `/staffSrp`, déclarées dans `SrpStaffCommand` (plugin) :
  - `rank set <joueur> <grade>` (`PlayerRankStaffCommand`) appelle `PlayerRankService.changeRank`. `PlayerRankArg` analyse le nom du grade et propose la complétion.
  - `money get|give|take` (`MoneyStaffCommand`) lit le solde ou appelle `PlayerMoneyService.addMoneyAsStaff` ou `removeMoneyAsStaff`, qui journalisent le mouvement.
  - `illumination get|give|take` (`IlluminationPointStaffCommand`) lit les points ou appelle `PlayerIlluminationService.addIlluminationPoints` ou `removeIlluminationPoints`.
  - Pour `give` et `take`, un montant nul ou négatif est refusé avec un message au staff, sans appel au service.
