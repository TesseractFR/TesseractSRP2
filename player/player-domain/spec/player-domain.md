# Spec — `player-domain`

## Objectif

Porter le profil SRP du joueur : grade, compte d’argent, points d’illumination et titre affiché, ainsi que les cas d’usage qui les modifient. Le domaine dépend uniquement de `common-domain` (`PlayerId`, `AccountId`, `MoneyValue`) et de la classe `Title` de Tesseract Core pour le titre associé à chaque grade. Il ne dépend ni de Bukkit, ni de Spring, ni de JPA.

## Modèle et règles

- `SrpPlayer` est identifié par un `PlayerId` et porte un grade, l’identifiant de son compte (`AccountId`), des points d’illumination et un identifiant de titre. Il ne connaît pas son solde : l’argent est sur le compte.
- Un joueur créé avec son identifiant et celui de son compte reçoit le grade `Survivant`, le titre associé et zéro point d’illumination.
- `addIlluminationPoints` accepte les variations positives ou négatives, mais rejette toute opération qui ferait passer les points sous zéro (`NotEnoughIlluminationPointsException`). La valeur mise à jour est retournée.
- `MoneyMovementReason` est le motif d’un mouvement d’argent : un motif, un sous-motif et un détail, qui peut être vide. Le module qui demande le mouvement le choisit.
- `PlayerRank` ordonne onze grades, de `Survivant` à `Empereur`. Chaque grade associe un titre, un coût d’accès, un délai de téléportation et un niveau de campement. `next()` retourne le grade suivant ou `null` au sommet.
- `PlayerRankChangedEvent` est l’événement de changement de grade (achat du grade suivant, ou grade donné par le staff, qui peut être inférieur) : il transporte l’UUID du joueur et le nouveau grade.

## Cas d’usage

Les opérations sur le joueur sont réparties en quatre services, un par cas d’usage, qui prennent tous un `PlayerId` :

- `SrpPlayerProfileService` lit et sauvegarde le joueur via `PlayerRepository`. Un joueur inconnu reçoit un nouveau compte (`PlayerMoneyRepository.initAccount`) et un profil par défaut, sauvegardé aussitôt.
- `PlayerRankService` :
  - `changeRank` synchronise le titre au grade, persiste et publie `PlayerRankChangedEvent`, seulement si le grade change.
  - `buyNextRank` achète le grade suivant au coût défini par ce grade. Il retourne `false`, sans rien modifier, si le grade est déjà maximal ou si le solde ne couvre pas le coût. Sinon il paie d’abord (`PlayerMoneyRepository.payRank`), puis change le grade et le titre, sauvegarde le joueur et publie `PlayerRankChangedEvent` avec le nouveau grade.
- `PlayerMoneyService` agit sur le compte du joueur, avec des montants en `MoneyValue`, donc jamais négatifs :
  - `getBalance` renvoie le solde ;
  - `addMoney` ajoute de l’argent et n’est jamais refusé ;
  - `removeMoney` retourne `false`, sans rien modifier, si le solde ne couvre pas le montant ;
  - `addMoney` et `removeMoney` demandent un `MoneyMovementReason`, inscrit dans l’historique avec le mouvement ;
  - `addMoneyAsStaff` et `removeMoneyAsStaff` appliquent les mêmes règles avec les motifs `Staff`/`Give` et `Staff`/`Take`.
- `PlayerIlluminationService` expose `addIlluminationPoints` et `removeIlluminationPoints`, qui refusent un montant négatif (`IllegalArgumentException`). Le retrait refuse un total final négatif (retour `false`, rien n’est modifié) ; l’ajout n’est jamais refusé et le dépassement de la valeur maximale n’est pas contrôlé. Toute modification acceptée est sauvegardée.

## Ports

| Port | Rôle | Implémentation |
| --- | --- | --- |
| `PlayerRepository` (serverside) | lecture (`findById`, vide si le joueur n’a rien enregistré) et sauvegarde du profil | `PlayerRepositoryJpaAdapter` dans `player-adapter` |
| `PlayerMoneyRepository` (serverside) | compte du joueur : création (`initAccount`), solde (`getBalance`, `canPay`), mouvements inscrits dans l’historique (`credit`, `debit`, `payRank`). `debit` et `payRank` ne contrôlent pas le solde : le service appelle `canPay` avant | `EconomyPlayerMoneyRepository` dans `player-adapter`, au-dessus du module économie |
| `EventPublisher` (de `common-domain`) | publication de `PlayerRankChangedEvent` | `DomainEventPublisher` dans `common-adapter` |

## Critères d’acceptation

1. Un joueur neuf possède les valeurs initiales décrites ci-dessus.
2. Un retrait d’argent ou de points d’illumination qui laisserait un solde négatif est refusé et ne modifie rien.
3. L’achat d’un grade disponible débite exactement son coût ; l’achat impossible ne modifie ni le grade ni le solde.
4. Le paiement et `PlayerRankChangedEvent` reçoivent le grade acheté, pas l’ancien.
5. Si le paiement échoue, le grade ne change pas et le joueur n’est pas sauvegardé.

## Limites constatées

Les bornes supérieures des points d’illumination et les règles de cohérence titre/grade ne sont pas spécifiées par les modèles actuels. Les services du domaine n’ouvrent pas de transaction : le paiement d’un grade et la sauvegarde du joueur ne sont pas atomiques. Si la sauvegarde échoue après le paiement, le joueur a payé sans que son grade soit enregistré.
