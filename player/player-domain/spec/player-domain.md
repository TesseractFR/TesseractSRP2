# Spec — `player-domain`

## Objectif

Porter le profil SRP du joueur : grade, solde d’argent, points d’illumination et titre affiché, ainsi que les cas d’usage qui les modifient. Porter aussi sa boîte aux lettres, où l’attendent les objets qu’il n’a pas pu recevoir. Le domaine dépend uniquement de `common-domain` (`PlayerId`, `NotEnoughMoneyException`) et de la classe `Title` de Tesseract Core pour le titre associé à chaque grade. Il ne dépend ni de Bukkit, ni de Spring, ni de JPA.

## Modèle et règles

- `SrpPlayer` est identifié par un `PlayerId` et porte un grade, un solde d’argent, des points d’illumination et un identifiant de titre.
- Un joueur créé avec son seul identifiant reçoit le grade `Survivant`, le titre associé et des soldes à zéro.
- `addMoney` et `addIlluminationPoints` acceptent les variations positives ou négatives, mais rejettent toute opération qui ferait passer le solde correspondant sous zéro (`NotEnoughMoneyException`, `NotEnoughIlluminationPointsException`). La valeur mise à jour est retournée.
- `buyNextRank` achète le grade suivant au coût défini par ce grade. L’opération retourne `false` si le grade est déjà maximal ou si le joueur n’a pas les fonds ; sinon le coût est débité et le grade est modifié.
- `PlayerRank` ordonne onze grades, de `Survivant` à `Empereur`. Chaque grade associe un titre, un coût d’accès, un délai de téléportation et un niveau de campement. `next()` retourne le grade suivant ou `null` au sommet.
- `PlayerRankChangedEvent` est l’événement de changement de grade (achat du grade suivant, ou grade donné par le staff, qui peut être inférieur) : il transporte l’UUID du joueur et le nouveau grade.
- `MailboxItem` est une pile d’items qui attend son propriétaire. Son contenu est un `SerializedItem` opaque : le domaine ne sait pas si c’est un item vanilla, un item custom ou un parchemin, et ne dépend donc d’aucun autre module.
- La boîte aux lettres n’a ni limite de taille ni date d’expiration.

## Cas d’usage

Les opérations sur le joueur sont réparties en services, un par cas d’usage :

- `SrpPlayerProfileService` lit et sauvegarde le joueur via `PlayerRepository`. Une lecture absente renvoie un joueur neuf avec grade survivant, titre associé et soldes à zéro, sans sauvegarde immédiate.
- `PlayerRankService` :
  - `changeRank` synchronise le titre au grade, persiste et publie `PlayerRankChangedEvent`, seulement si le grade change.
  - `buyNextRank` appelle la logique du modèle, synchronise le titre et persiste uniquement en cas d’achat réussi. Il journalise alors le paiement du grade acheté via `PlayerLedgerPort` et publie `PlayerRankChangedEvent` avec ce nouveau grade.
- `PlayerMoneyService` et `PlayerIlluminationService` exposent deux méthodes strictes, une pour ajouter (`addMoney`, `addIlluminationPoints`) et une pour retirer (`removeMoney`, `removeIlluminationPoints`), qui passent par une méthode privée d’ajustement. Elles refusent un montant négatif (`IllegalArgumentException`). Le retrait refuse un solde final négatif (retour `false`, rien n’est modifié) ; l’ajout n’est jamais refusé et le dépassement de la valeur maximale n’est pas contrôlé. Toute modification acceptée est sauvegardée. `addMoney` et `removeMoney` ne journalisent rien : c’est à l’appelant de tracer le mouvement s’il le faut. `addMoneyAsStaff` et `removeMoneyAsStaff` appliquent les mêmes règles et journalisent le mouvement accepté via `PlayerLedgerPort` (montant négatif pour un retrait).
- `MailboxDepositService.deposit` dépose une pile dans la boîte d’un joueur, même hors ligne. C’est le service qu’appellent les adapters des autres modules.
- `MailboxRetrievalService` liste et compte les objets d’un joueur, en rend un (`retrieve`) ou tous ceux qui rentrent dans l’inventaire (`retrieveAll`). Sans place, l’objet reste dans la boîte (`NotEnoughInventorySpaceException`) ; un objet déjà récupéré lève `MailboxItemNotFoundException`. L’objet est retiré de la boîte avant d’être donné, pour qu’une erreur ne puisse pas le dupliquer.

## Ports

| Port | Rôle | Implémentation |
| --- | --- | --- |
| `PlayerRepository` (serverside) | lecture (`findById`, vide si le joueur n’a rien enregistré) et sauvegarde du profil | `JpaPlayerRepository` dans `player-adapter` |
| `PlayerLedgerPort` (serverside) | journal des achats de grade et des ajustements de solde du staff | `MoneyLedgerPlayerLedgerPort` dans `plugin`, au-dessus de `MoneyLedgerService` |
| `MailboxItemRepository` (serverside) | objets des boîtes aux lettres, du plus ancien au plus récent | `MailboxItemRepositoryJpaAdapter` dans `player-adapter` |
| `ItemReceptionPort` (serverside) | place dans l’inventaire d’un joueur connecté et remise d’une pile | `BukkitItemReceptionPort` dans `player-adapter` |
| `EventPublisher` (de `common-domain`) | publication de `PlayerRankChangedEvent` | `DomainEventPublisher` dans `common-adapter` |

## Critères d’acceptation

1. Un joueur neuf possède les valeurs initiales décrites ci-dessus.
2. Un débit d’argent ou de points d’illumination qui laisserait un solde négatif échoue et ne modifie pas le solde.
3. L’achat d’un grade disponible débite exactement son coût ; l’achat impossible ne modifie ni le grade ni le solde.
4. Après un achat réussi, le journal et `PlayerRankChangedEvent` reçoivent le grade acheté, pas l’ancien.
5. Un ajustement de solde du staff refusé n’est pas journalisé.
6. Un objet de la boîte aux lettres qui ne rentre pas dans l’inventaire reste dans la boîte.

## Limites constatées

La validation des montants négatifs en entrée, les bornes supérieures de solde et les règles de cohérence titre/grade ne sont pas spécifiées par les modèles actuels. Les services du domaine n’ouvrent pas de transaction : la sauvegarde du joueur et l’écriture du journal ne sont pas atomiques.
