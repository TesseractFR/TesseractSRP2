# Spécification — `job-adapter`

## Périmètre

L’adaptateur relie les services du domaine des métiers aux fichiers du serveur, à JPA, aux objets personnalisés et à Bukkit. `JobProvider` assemble `JobTalentTreeService`, `JobPlayerProgressionService`, `JobCatalogService`, `JobTalentBonusService` et `JobHarvestService` avec les dépôts correspondants.

```mermaid
flowchart LR
    YAML[plugins/Tesseract/job/*.yaml et *.skills] --> S[Services job-domain]
    Bukkit[Commandes / casse de blocs] --> S
    S --> JPA[JPA progressions]
    S --> ITEMS[CustomItemService]
```

## Chargement de métiers et talents

`YamlJobRepository` lit les fichiers `*.yaml` directement sous `plugins/Tesseract/job` et met les `Job` en cache à la première lecture, sans rechargement à chaud. Les champs lus sont `name`, `display-name`, `items` (pour chaque objet, son `xp`), `talents` et `break`. Un métier dont la configuration est refusée par le modèle (`InvalidJobConfigurationException`, ou valeur refusée par un value object : niveau maximal à 0, prix négatif, nom vide, bonus inconnu ou absent) n'est pas chargé, avec une erreur qui nomme le fichier ; les autres se chargent. La lecture n'a lieu qu'une fois, même si aucun métier n'est chargé.

`name` et `display-name` sont obligatoires, ainsi que l'`xp` (entier) de chaque objet. Chaque entrée de `items` et de `talents` doit être une section : une entrée simple (`TITANE: 5`) refuse le métier. Chaque entrée de talent fournit sa clé (nom), `maxLevel` (défaut 1), `bonus` et `item` (obligatoires), `parents`, `prices` et `values` ; un champ obligatoire absent refuse le métier avec une erreur qui le nomme. La liste `prices` est indexée en niveaux à partir de 1. Chaque entrée `break` associe un nom de matériau source à la liste des objets de sortie. `parents` et les entrées de `break` doivent être des listes : une valeur simple (`parents: X` au lieu de `parents: [X]`) refuse le métier au lieu d'être ignorée.

`YamlJobProgressionCurveRepository` lit la courbe de progression commune à tous les métiers dans `plugins/Tesseract/job-progression.yaml`, hors du dossier `job/` dont chaque `*.yaml` est un métier : `max-level`, puis sous `experience-to-reach` l'expérience à accumuler pour atteindre chaque niveau, de 2 à `max-level` (par exemple `2: 100`). La courbe est lue au premier besoin et gardée en cache, sans rechargement à chaud. Un fichier absent, un champ manquant ou une valeur refusée lève `InvalidJobConfigurationException`, qui nomme le fichier et la clé ; l'erreur est journalisée une fois, puis chaque appel la lève de nouveau sans relire le fichier. Le fichier livré (`plugin/src/main/resources/Tesseract/job-progression.yaml`) porte des valeurs provisoires, `100 × (niveau − 1)` jusqu'au niveau 50.

`YamlJobTalentTreeRepository` lit `plugins/Tesseract/job/<jobName>.skills`. Les lignes de correspondance caractère=talent précèdent les lignes du dessin; le dessin se termine à `END`. Il construit une matrice de cellules avec cases vides, racine, cellules de talent et flèches typées. Un fichier absent ou un nom nul déclenche `IllegalArgumentException`; les erreurs de lecture deviennent `RuntimeException`. Bien qu’une map statique soit présente, la condition de cache contient `&& false`, donc le fichier est relu à chaque appel.

## Progressions JPA

- Table `t_job_player_progression`, clé composée (UUID du joueur, nom du métier) : points disponibles, niveau, expérience, et total de points (plus lu, toujours écrit et égal au niveau, la colonne étant non nulle). Les niveaux de talent sont dans `t_job_player_talent_progressions`, reliée par `player_id` (UUID du joueur) et `job_name` (nom du métier). Ces colonnes de jointure nomment la colonne de clé visée : sans cela, Hibernate inversait le joueur et le métier. Une base où la table a été créée avant ce correctif (`player_id varchar`, `job_name binary(16)`) doit la supprimer pour qu'Hibernate la recrée.
- Le schéma est mis à jour par Hibernate (`hbm2ddl.auto=update`) : les colonnes du niveau et de l'expérience, ajoutées après coup, valent 0 dans les lignes plus anciennes. Une ligne au niveau 0 est lue comme une progression de départ : niveau 1, avec le point de talent de ce niveau, que l'ancien code ne donnait pas. Le point n'est ajouté qu'une fois : l'enregistrement suivant écrit le niveau 1.
- L'enregistrement remplace toute la progression, niveaux de talent compris.
- Cache `playerJobProgression` (Caffeine, 10 000 entrées, 10 minutes après écriture, déclaré dans `CacheConfig` du `plugin`). La progression étant modifiable, le cache garde sa propre copie et chaque lecture renvoie une nouvelle copie ; l'enregistrement met le cache à jour une fois l'écriture validée. Une progression modifiée sans être enregistrée ne touche donc jamais le cache.

## Objets et déclencheurs Bukkit

`CustomItemJobRewardPort` traduit un matériau métier, un joueur, une quantité et une qualité en appel `CustomItemService.addItem`. Il utilise le système d’objets partagés, qui choisit entre item personnalisé et vanilla.

`JobBlockBreakListener` capte `BlockBreakEvent` et transmet au `JobHarvestService` une `Source` constituée du type du bloc cassé et de `SourceType.BLOCK`, avec l’UUID du joueur. Le traitement de récompense, incluant les tirages de loot et de qualité, est délégué au domaine.

## Interface joueur

- `/jobskill` ouvre un sélecteur de métier à deux rangées. Il liste les métiers chargés, avec un bouton par nom; cliquer ouvre l’arbre de talents du métier choisi.
- `JobSkillMenu` dessine la matrice renversée verticalement, affiche les racines, flèches et talents, et permet de faire défiler verticalement. Une cellule de talent montre sa description de bonus, son état acquis ou son coût prochain, indique si les points disponibles suffisent et si les prérequis bloquent l’achat. Le clic appelle `upgradeSkill`; le menu se rafraîchit uniquement si la méthode retourne vrai. Une erreur de chargement de l’arbre est journalisée, notifiée au joueur et ferme le menu.

## Limites

Le domaine `JobPlayerProgressionService.upgradeSkill` ne fait encore rien et renvoie toujours `false` : le clic d'achat du menu n'aboutit pas encore. L'achat existe dans le domaine (`JobTalentPurchaseService`) ; le menu y sera branché ensuite. Le dépôt YAML n'observe pas les modifications de fichiers à chaud. Un métier mal configuré n'est pas chargé (voir plus haut). Les champs absents, les entrées qui ne sont pas des sections et les listes attendues sont nommés dans l'erreur ; les autres refus (nombre de prix ou de valeurs, objets non déclarés) donnent le message du modèle, sans la clé.
