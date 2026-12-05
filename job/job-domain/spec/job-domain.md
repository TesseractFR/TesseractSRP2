# Spec — `job-domain`

## Objectif

Modéliser les métiers, leurs sources de récolte, la progression des joueurs (niveau, expérience, points de talent), les talents et les arbres de talents. Le domaine transforme les événements de récolte en éventuelles récompenses, et gère l'achat des talents et le gain d'expérience.

## Modèle et règles

- Un `Job` regroupe un nom, un libellé d'affichage, une courbe de progression (`JobProgressionCurve`), des objets récoltables (`JobItem`), des talents et des sources. Son constructeur refuse une configuration incohérente (`InvalidJobConfigurationException`) : parent de talent inconnu, cycle de prérequis, objet d'un talent ou d'une source non déclaré dans les objets, plus d'un talent `UNLOCK` par objet.
- Un `Talent` déclare son bonus (`UNLOCK`, `LOOT_CHANCE`, `QUALITY`, `XP`, `MONEY`), l'objet visé, son niveau maximal (au moins 1), le prix de chaque niveau, la valeur de chaque niveau (aucune pour `UNLOCK`, qui a exactement 1 niveau) et ses prérequis. `findPriceForLevel` renvoie vide au-delà du niveau maximal ; `getValue` compte un niveau au-delà du maximum comme le maximum.
- `PlayerJobProgression` est l'agrégat de la progression d'un joueur dans un métier : `PlayerId`, `JobName`, `JobLevel`, `JobExperience`, points disponibles (`TalentPoints`) et niveau de chaque talent (absent = 0). Il n'a pas de setter : il change par `purchaseTalent` et `addExperience`.
- **Départ** : niveau 1, aucune expérience, 1 point de talent. Chaque niveau gagné rapporte 1 point : le total de points vaut le niveau, il n'est pas stocké.
- **Expérience** : passer du niveau n à n+1 coûte `xp-per-level × n`. Un gain peut faire passer plusieurs niveaux. Au niveau maximal, l'expérience gagnée est perdue et reste à 0.
- **Achat d'un talent** : refusé si un prérequis n'est pas acquis (`TalentLockedException`), si le talent est à son niveau maximal (`TalentMaxLevelReachedException`) ou si les points ne couvrent pas le prix (`NotEnoughTalentPointsException`). Sinon le prix est débité et le talent gagne 1 niveau. Un talent sans parent est disponible ; sinon chacun de ses parents doit avoir au moins 1 niveau.
- **Déblocage** : un objet visé par un talent `UNLOCK` est verrouillé tant que ce talent n'est pas acheté ; sans tel talent, il est disponible (`isItemUnlocked`).
- Les refus faits au joueur héritent de la classe scellée `JobException` (avec `JobNotFoundException` et `TalentNotFoundException`), pour que leur traduction en message soit exhaustive. `InvalidJobConfigurationException` est à part : c'est une erreur de configuration.

## Services (port userside)

| Service | Rôle |
|---|---|
| `JobTalentPurchaseService.purchaseTalent` | Métier et talent introuvables → exception ; délègue la règle à l'agrégat ; enregistre ; publie `JobTalentPurchasedEvent` (niveau du talent après l'achat). En cas de refus, rien n'est enregistré ni publié. |
| `JobExperienceService.addExperience` | Ajoute l'expérience selon la courbe du métier ; enregistre à chaque appel ; publie un `JobLevelUpEvent` par niveau atteint, dans l'ordre croissant. |
| `JobPlayerProgressionService` | Lecture : `getProgression` (affichage du menu) et `getTalentLevel`. |
| `JobCatalogService` | Catalogue des métiers et index source → métier, lus une seule fois dans le dépôt, même s'il n'en donne aucun ; `getJob` lève `JobNotFoundException`. |
| `JobTalentBonusService` | Somme des valeurs des talents d'un bonus sur un objet, au niveau du joueur ; 0 si le métier est inconnu. Utilisé par les contrats (`MONEY`). |
| `JobTalentTreeService.findTalentTree` | Arbre de talents d'un métier, vide s'il n'en a pas. |
| `JobHarvestService.process` | Tirage de récolte (voir plus bas). |

L'enregistrement précède la publication : si l'écriture échoue, aucun événement n'est publié.

## Ports (serverside)

- `JobPlayerProgressionRepository` : `getPlayerJobProgression` renvoie la progression enregistrée, ou celle de départ ; `save` remplace entièrement la progression enregistrée (niveaux de talent compris).
- `JobRepository`, `JobTalentTreeRepository`, `JobRewardPort` : lecture des métiers, des arbres, remise des objets.
- `EventPublisher` (`common-domain`) : publication des événements.

## Récolte (état actuel, revu en Phases 4 et 5)

`JobHarvestService.process` ignore une source inconnue ou sans sorties. Chaque sortie reçoit un tirage indépendant comparé au bonus cumulé `LOOT_CHANCE` ; si le tirage réussit, un objet est remis et la qualité part de `POOR` et monte d'un rang tant que le tirage est inférieur au bonus `QUALITY`, jusqu'à `EXCEPTIONAL`. Les bonus ne sont pas encore bornés, la chance de base (`base-chance`) et le verrouillage `UNLOCK` ne sont pas encore appliqués, aucune expérience n'est donnée, et l'index ne garde qu'un métier par source.

## Critères d'acceptation

1. Un nouveau joueur est au niveau 1 avec 1 point de talent.
2. Un achat refusé n'enregistre rien et ne publie rien ; un achat réussi débite le prix du niveau suivant.
3. Un gain d'expérience suffisant fait passer un ou plusieurs niveaux, chacun rapportant 1 point et un `JobLevelUpEvent`.
4. Un talent sans parent est disponible ; un talent à prérequis ne l'est que si chacun de ses parents a au moins 1 niveau.
