# Spécification — `job-adapter`

## Périmètre

L’adaptateur relie les services du domaine des métiers aux fichiers du serveur, à JPA, aux objets personnalisés et à Bukkit. `JobProvider` assemble `JobTalentTreeService`, `JobPlayerProgressionService`, `JobCatalogService`, `JobTalentBonusService`, `JobHarvestService` et `JobSourcePlacementService` avec les dépôts correspondants.

```mermaid
flowchart LR
    YAML[plugins/Tesseract/job/*.yaml et *.skills] --> S[Services job-domain]
    Bukkit[Commandes / casse de blocs] --> S
    S --> JPA[JPA progressions]
    S --> ITEMS[CustomItemService]
```

## Chargement de métiers et talents

`YamlJobRepository` lit les fichiers `*.yaml` directement sous `plugins/Tesseract/job` et met les `Job` en cache à la première lecture. Les champs lus sont `name`, `display-name`, `icon`, `talents` et `break`.

Chaque entrée de talent fournit sa clé/nom, `maxLevel` (défaut 1), `bonus`, `parents`, `prices`, `item` et `values`. La liste `prices` est indexée en niveaux à partir de 1. Chaque entrée `break` associe un nom de matériau source à la liste des matériaux de sortie; le type de source est fixé à `BLOCK`. `findAll` retourne une copie immuable de la collection des valeurs. La map est uniquement chargée lorsqu’elle est vide et n’est pas rechargée dynamiquement.

`YamlJobTalentTreeRepository` lit `plugins/Tesseract/job/<jobName>.skills` ; le nom du fichier reprend exactement le `name` du métier, en minuscules, car Linux distingue la casse. Les lignes de correspondance caractère=talent précèdent les lignes du dessin; le dessin se termine à `END`. Il construit une matrice de cellules avec cases vides, racine, cellules de talent et flèches typées. Un fichier absent ou un nom nul déclenche `IllegalArgumentException`; les erreurs de lecture deviennent `RuntimeException`. Chaque arbre est mis en cache à sa première lecture : modifier un fichier demande un redémarrage.

## Progressions JPA

- `JobPlayerProgressionEntity` et ses classes associées représentent une progression par joueur/métier et les niveaux de talents, avec une clé composée. L’adaptateur lit une progression pour `(PlayerID, JobName)` et la convertit en `PlayerJobProgression`.

## Objets et déclencheurs Bukkit

`CustomItemJobRewardPort` appelle `CustomItemService.dropCustomItem` : l’item custom tombe au sol, au centre du bloc cassé, et tout joueur peut le ramasser.

`JobBlockBreakListener` capte `BlockBreakEvent` et transmet au `JobHarvestService` une `Source` constituée du type du bloc cassé et de `SourceType.BLOCK`, avec l’UUID du joueur. Il passe après tous les autres listeners et ignore les casses annulées : un bloc protégé ne donne ni butin ni XP. Il ignore aussi une culture (`Tag.CROPS`) pas mûre, pour qu’on ne puisse pas la planter et la casser en boucle. Le traitement de récompense, incluant les tirages de loot et de qualité, est délégué au domaine.

`JobEntityHarvestListener` fait de même pour un mob tué, un animal tondu et un poisson pêché. Le butin de la pêche tombe aux pieds du joueur.

`JobSourcePlacementListener` capte `BlockPlaceEvent` et annule la pose refusée par `JobSourcePlacementService`, avec un message au joueur. Il laisse toujours planter une culture (`Tag.CROPS`). Poser une algue (`KELP`) transforme celle du dessous en `KELP_PLANT` : les deux doivent donc rester déclarées ensemble comme sources.

## Interface joueur

- `JobLevelUpListener` réagit à `JobLevelUpEvent` : il envoie au joueur un message (métier, niveau atteint, points de talent à dépenser) et joue le son de montée de niveau.
- `/jobs` (`JobsCommand`) ouvre `JobSelectionMenu`, sur le fond ItemsAdder `job_selection_menu` : huit panneaux, un par métier, par ordre alphabétique. L’icône vient du champ `icon` du YAML du métier ; son nombre est le niveau du joueur et elle brille quand il reste des points de talent à dépenser. Cliquer ouvre l’arbre de talents du métier. Un neuvième métier n’est pas affiché et laisse un avertissement dans les logs : il demanderait un nouveau fond.
- `JobSkillMenu` dessine la matrice renversée verticalement, centrée sur la racine à l’ouverture, affiche les racines, flèches et talents, et permet de défiler dans les quatre directions. Une flèche est dorée si elle mène à un talent acheté, émeraude s’il est accessible, sombre sinon (`BranchDisplayState`) ; à un croisement, chaque bras a la couleur de sa branche. Le talent de déblocage a l’image de son item, les autres celle de leur bonus. `TalentDescription` compose leur titre et leur infobulle : comment obtenir l’item et ses bonus pour un déblocage, le niveau et la valeur du bonus pour les autres, puis ce que le joueur peut faire. La rangée du bas liste les items du métier : un clic centre l’arbre sur l’item, et un clic sur le bouton d’information le recentre sur la racine. Un bouton ramène au choix du métier. Le clic achète le niveau suivant (`buyTalentLevel`), annonce le résultat au joueur et redessine la fenêtre. Une erreur de chargement de l’arbre est journalisée, notifiée au joueur et ferme le menu.
- `/staffSrp job resetTalents <joueur> <métier>` (`JobStaffCommand`) appelle `JobPlayerProgressionService.resetTalents`, même si le joueur est hors ligne. `JobArg` retrouve le métier par son nom et propose la complétion.

## Limites

Le dépôt YAML n’observe pas les modifications de fichiers à chaud. La configuration invalide (enum de bonus, champs manquants, matériaux) peut interrompre le chargement. Les détails des annotations JPA et des relations sont définis par les entités; les garanties métier restent celles du domaine.

Les fonds `job_selection_menu` et `job_skill_menu` et les boutons `job_menu_*_button` viennent du dépôt TesseractItemAdderContent : sans eux, les menus de métiers ne s’ouvrent pas. Les deux dépôts se déploient ensemble.
