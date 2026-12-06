# Spec — `job-domain`

## Objectif

Modéliser les métiers, leurs sources de récolte, la progression des joueurs (niveau, expérience, points de talent), les talents et les arbres de talents. Le domaine transforme les événements de récolte en éventuelles récompenses, et gère l'achat des talents et le gain d'expérience.

## Modèle et règles

- Un `Job` regroupe un nom, un libellé d'affichage, des objets récoltables (`JobItem` : l'objet et l'expérience qu'il rapporte), des talents et des sources. Son constructeur refuse une configuration incohérente (`InvalidJobConfigurationException`) : parent de talent inconnu, objet d'un talent ou d'une source non déclaré dans les objets, objet sans talent `LOOT_CHANCE` (il ne pourrait jamais tomber), talent qui ne peut jamais devenir achetable (aucun chemin depuis un talent sans parent).
- Un `Talent` déclare son bonus (`LOOT_CHANCE`, `QUALITY`, `XP`, `MONEY`), l'objet visé, son niveau maximal (au moins 1), le prix de chaque niveau, la valeur de chaque niveau (positive ou nulle, strictement positive pour `LOOT_CHANCE`) et ses parents. `findPriceForLevel` renvoie vide au-delà du niveau maximal ; `getValue` compte un niveau au-delà du maximum comme le maximum.
- `PlayerJobProgression` est l'agrégat de la progression d'un joueur dans un métier : `PlayerId`, `JobName`, `JobLevel`, `JobExperience`, points disponibles (`TalentPoints`) et niveau de chaque talent (absent = 0). Il n'a pas de setter : il change par `purchaseTalent` et `addExperience`.
- **Départ** : niveau 1, aucune expérience, 1 point de talent. Chaque niveau gagné rapporte 1 point : le total de points vaut le niveau, il n'est pas stocké.
- **Expérience** : la courbe de progression (`JobProgressionCurve`) est commune à tous les métiers. Elle donne, niveau par niveau, l'expérience à accumuler pour atteindre chaque niveau de 2 au niveau maximal ; elle refuse un niveau manquant, hors de cet intervalle ou à 0. Au passage d'un niveau, son coût est retiré de l'expérience et le surplus est gardé ; un gain peut faire passer plusieurs niveaux. Au niveau maximal, l'expérience gagnée est perdue et reste à 0.
- **Achat d'un talent** : refusé si aucun parent n'est acquis (`TalentLockedException`), si le talent est à son niveau maximal (`TalentMaxLevelReachedException`) ou si les points ne couvrent pas le prix (`NotEnoughTalentPointsException`). Sinon le prix est débité et le talent gagne 1 niveau. Un talent sans parent est disponible ; sinon il suffit qu'un de ses parents ait au moins 1 niveau.
- **Déblocage** : il n'y a pas de bonus à part. Un objet est débloqué dès que le joueur a un niveau dans un de ses talents `LOOT_CHANCE` (`isItemUnlocked`) ; avant, sa chance vaut 0.
- Les refus faits au joueur héritent de la classe scellée `JobException` (avec `JobNotFoundException` et `TalentNotFoundException`), pour que leur traduction en message soit exhaustive. `InvalidJobConfigurationException` est à part : c'est une erreur de configuration.

## Services (port userside)

| Service | Rôle |
|---|---|
| `JobTalentPurchaseService.purchaseTalent` | Métier et talent introuvables → exception ; délègue la règle à l'agrégat ; enregistre ; publie `JobTalentPurchasedEvent` (niveau du talent après l'achat). En cas de refus, rien n'est enregistré ni publié. |
| `JobExperienceService.addExperience` | Métier introuvable → exception ; ajoute l'expérience selon la courbe commune (courbe absente ou invalide → `InvalidJobConfigurationException`) ; enregistre à chaque appel ; publie un `JobLevelUpEvent` par niveau atteint, dans l'ordre croissant. |
| `JobPlayerProgressionService` | Lecture : `getProgression` et `getTalentLevel`. En attendant que le menu des talents passe par `getProgression` et `JobTalentPurchaseService`, il garde les lectures du menu actuel, réécrites sur l'agrégat : `isAvailable` (prérequis), `getTalentCost` (prix du niveau suivant, `TalentMaxLevelReachedException` au niveau maximal), `canBuyUpgrade` (prérequis, niveau maximal et points), `getAvailableTalentPoints`, et `upgradeSkill`, qui ne fait encore rien. |
| `JobCatalogService` | Catalogue des métiers et index source → métier, lus une seule fois dans le dépôt, même s'il n'en donne aucun ; `getJob` lève `JobNotFoundException`. |
| `JobTalentBonusService` | Somme des valeurs des talents d'un bonus sur un objet, au niveau du joueur ; 0 si le métier est inconnu. Utilisé par les contrats (`MONEY`). |
| `JobTalentTreeService.getTalentTree` | Arbre de talents d'un métier (disposition du menu). |
| `JobHarvestService.process` | Tirage de récolte (voir plus bas). |

L'enregistrement précède la publication : si l'écriture échoue, aucun événement n'est publié.

## Ports (serverside)

- `JobPlayerProgressionRepository` : `getPlayerJobProgression` renvoie la progression enregistrée, ou celle de départ ; `save` remplace entièrement la progression enregistrée (niveaux de talent compris).
- `JobProgressionCurveRepository.getCurve` : la courbe commune ; `InvalidJobConfigurationException` si elle est absente ou mal configurée.
- `JobRepository`, `JobTalentTreeRepository`, `JobRewardPort` : lecture des métiers, des arbres, remise des objets.
- `EventPublisher` (`common-domain`) : publication des événements.

## Récolte (état actuel, revu en Phases 4 et 5)

`JobHarvestService.process` ignore une source inconnue ou sans sorties. Chaque sortie reçoit un tirage indépendant comparé au bonus cumulé `LOOT_CHANCE` ; si le tirage réussit, un objet est remis et la qualité part de `POOR` et monte d'un rang tant que le tirage est inférieur au bonus `QUALITY`, jusqu'à `EXCEPTIONAL`. Les bonus ne sont pas encore bornés, la chance de base de qualité (5 %, la même pour tous les objets) n'est pas encore appliquée, aucune expérience n'est donnée, et l'index ne garde qu'un métier par source.

## Critères d'acceptation

1. Un nouveau joueur est au niveau 1 avec 1 point de talent.
2. Un achat refusé n'enregistre rien et ne publie rien ; un achat réussi débite le prix du niveau suivant.
3. Un gain d'expérience suffisant fait passer un ou plusieurs niveaux, chacun rapportant 1 point et un `JobLevelUpEvent`.
4. Un talent sans parent est disponible ; un talent à parents l'est dès qu'un de ses parents a au moins 1 niveau.
5. Un objet ne peut tomber qu'après l'achat d'un niveau d'un de ses talents `LOOT_CHANCE`.
