# Spécification — `player-adapter`

## Périmètre et dépendances

Ce module branche `player-domain` sur Bukkit, Spring, JPA et le module économie. Il déclare les services du domaine dans `PlayerProvider`, implémente la persistance du profil SRP et l’accès au compte du joueur, et porte les commandes et le menu des grades.

```mermaid
flowchart LR
    D[player-domain] --> A[player-adapter]
    E[economy-domain] --> A
    A --> C[Commandes et menu Bukkit]
    A --> J[Spring Data JPA]
    J --> DB[(t_srp_player)]
```

## Assemblage

`PlayerProvider` déclare un bean par service du domaine : `SrpPlayerProfileService`, `PlayerRankService`, `PlayerMoneyService` et `PlayerIlluminationService`. `EventPublisher` est fourni par `common-adapter`.

## Argent du joueur

`EconomyPlayerMoneyRepository` implémente `PlayerMoneyRepository` avec les services de `economy-domain` : `AccountCreationService` crée le compte, `AccountTransactionService` donne le solde et fait les mouvements. C’est l’économie qui écrit l’historique. L’achat d’un grade y est inscrit avec le motif `Player`, le sous-motif `Rank` et le nom du grade en détail.

## Persistance du profil SRP

`SrpPlayerEntity` mappe la table `t_srp_player` : UUID (clé), grade stocké comme chaîne d’enum, argent, identifiant de titre et points d’illumination. L’entité est cacheable avec la stratégie Hibernate `READ_WRITE`. `toDomain` et `fromDomain` convertissent entre l’entité et `SrpPlayer`. L’entité garde encore l’ancien solde et ne stocke pas l’`AccountId` du joueur : voir [todo](./todo.md).

`SrpPlayerJpaRepository` est le dépôt Spring Data JPA. `JpaPlayerRepository` implémente `PlayerRepository` : `findById` cherche par UUID et retourne un `Optional` vide en l’absence de ligne ; `save` mappe vers l’entité, persiste, puis retourne le modèle reconstruit.

## Commandes et menu

- `/rank` (`RankCommand`) ouvre `PlayerRankProgressMenu`, qui affiche les grades en ligne défilante avec la progression du solde vers le grade suivant. Un clic sur le grade suivant appelle `PlayerRankService.buyNextRank` ; en cas de succès, un son de montée de niveau est joué et la vue défile vers le nouveau grade.
- Sous-commandes de `/staffSrp`, déclarées dans `SrpStaffCommand` (plugin) :
  - `rank set <joueur> <grade>` (`PlayerRankStaffCommand`) appelle `PlayerRankService.changeRank`. `PlayerRankArg` analyse le nom du grade et propose la complétion.
  - `money get|give|take` (`MoneyStaffCommand`) lit le solde ou appelle `PlayerMoneyService.addMoneyAsStaff` ou `removeMoneyAsStaff`. Le mouvement est inscrit dans l’historique de l’économie.
  - `illumination get|give|take` (`IlluminationPointStaffCommand`) lit les points ou appelle `PlayerIlluminationService.addIlluminationPoints` ou `removeIlluminationPoints`.
  - Pour `give` et `take`, un montant nul ou négatif est refusé avec un message au staff, sans appel au service.
