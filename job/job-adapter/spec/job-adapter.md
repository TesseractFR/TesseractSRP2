# Spécification — `job-adapter`

## Périmètre

L'adaptateur relie les services du domaine des métiers aux fichiers du serveur, à JPA, aux objets personnalisés et à Bukkit. `JobProvider` assemble `JobTalentTreeService`, `JobPlayerProgressionService`, `JobCatalogService`, `JobTalentBonusService`, `JobTalentPurchaseService`, `JobExperienceService` et `JobHarvestService` avec les dépôts correspondants et l'`EventPublisher` commun.

```mermaid
flowchart LR
    YAML[plugins/Tesseract/job/*.yaml et *.skills] --> S[Services job-domain]
    Bukkit[Commandes / menus / casse de blocs] --> S
    S --> JPA[JPA progressions]
    S --> ITEMS[CustomItemService]
```

## Chargement de métiers et talents

`YamlJobRepository` lit les fichiers `*.yaml` directement sous `plugins/Tesseract/job` et met les `Job` en cache à la première lecture, sans rechargement à chaud. Les champs lus sont `name`, `display-name`, `progression` (`xp-per-level`, 100 par défaut ; `max-level`, 50 par défaut), `items`, `talents` et `break`. Un métier dont la configuration est refusée par le modèle (`InvalidJobConfigurationException`, ou valeur refusée par un value object : niveau maximal à 0, prix négatif, nom vide, bonus inconnu ou absent) n'est pas chargé, avec une erreur qui nomme le fichier ; les autres se chargent. La lecture n'a lieu qu'une fois, même si aucun métier n'est chargé.

Chaque entrée de talent fournit sa clé (nom), `maxLevel` (défaut 1), `bonus`, `parents`, `prices`, `item` et `values`. La liste `prices` est indexée en niveaux à partir de 1. Chaque entrée `break` associe un nom de matériau source à la liste des objets de sortie.

`YamlJobTalentTreeRepository` lit `plugins/Tesseract/job/<métier>.skills`, nom du métier en minuscules (le fichier du mineur est `mineur.skills`). Les lignes `caractère=talent` précèdent le dessin, qui se termine à `END` ; `ROOT` désigne la racine. Le dessin devient une matrice de cases vides, racine, talents et flèches. Un arbre est lu une seule fois puis gardé en mémoire jusqu'à l'arrêt du serveur. Un métier sans fichier n'a pas d'arbre (`Optional` vide) ; une erreur de lecture du fichier lève `UncheckedIOException`, et une ligne de correspondance mal écrite (autre chose que `caractère=talent`, ou un caractère associé à deux talents) lève `InvalidJobConfigurationException`. Dans ces deux cas, le menu prévient le joueur que l'arbre est illisible et se ferme.

## Progressions JPA

- Table `t_job_player_progression`, clé composée (UUID du joueur, nom du métier) : points disponibles, niveau, expérience, et total de points (plus lu, toujours écrit et égal au niveau, la colonne étant non nulle). Les niveaux de talent sont dans `t_job_player_talent_progressions`.
- Le schéma est mis à jour par Hibernate (`hbm2ddl.auto=update`) : les colonnes du niveau et de l'expérience, ajoutées après coup, valent 0 dans les lignes plus anciennes. Une ligne au niveau 0 est lue comme une progression de départ : niveau 1, avec le point de talent de ce niveau, que l'ancien code ne donnait pas. Le point n'est ajouté qu'une fois : l'enregistrement suivant écrit le niveau 1.
- L'enregistrement remplace toute la progression, niveaux de talent compris.
- Cache `playerJobProgression` (Caffeine, 10 000 entrées, 10 minutes après écriture, déclaré dans `CacheConfig` du `plugin`). La progression étant modifiable, le cache garde sa propre copie et chaque lecture renvoie une nouvelle copie ; l'enregistrement met le cache à jour une fois l'écriture validée. Une progression modifiée sans être enregistrée ne touche donc jamais le cache.

## Objets et déclencheurs Bukkit

`CustomItemJobRewardPort` traduit un matériau métier, un joueur, une quantité et une qualité en appel `CustomItemService.addItem`.

`JobBlockBreakListener` capte `BlockBreakEvent` et transmet au `JobHarvestService` la source du bloc cassé avec l'UUID du joueur. Le tirage est délégué au domaine.

## Interface joueur

- `/jobskill` ouvre un sélecteur de métier à deux rangées ; cliquer sur un métier ouvre son arbre de talents.
- `JobSkillMenu` dessine la matrice renversée verticalement (racine, flèches, talents) et défile verticalement. Le bas du menu montre le niveau du joueur dans le métier, son expérience sur celle du niveau suivant (ou « Niveau maximal atteint ») et ses points de talent disponibles.
- Une case de talent montre la description de son bonus, son niveau actuel (talents à plusieurs niveaux), le coût du niveau suivant (bleu si l'achat est possible, rouge sinon), « Bloqué » si un prérequis manque, « Acquis » au niveau maximal.
- Un clic sur un talent appelle `JobTalentPurchaseService`. Succès : message « Talent … acquis ». Refus : chaque `JobException` est traduite par `JobMessageFormatter.formatRefusal` (switch exhaustif). Le menu est redessiné dans les deux cas.
- Un métier sans arbre : message d'erreur au joueur, erreur en console, menu fermé.

## Messages

`JobChatFormats` (préfixe `[Métier]`, neutre, erreur, succès) et `JobMessageFormatter` dans `userside/controller/message`, sur le modèle des contrats. Le domaine ne formate aucun message.

## Commande staff

`/staffSrp job xp <joueur> <métier> <quantité>` donne de l'expérience de métier à un joueur connecté, par `JobExperienceService`, puis affiche son niveau, son expérience et ses points. Quantité nulle ou négative refusée ; métier inconnu traduit par `JobMessageFormatter`.

## Limites

Pas de rechargement à chaud des fichiers. La validation des YAML (champs manquants, enum inconnue, nombre invalide) et les actions autres que la casse viennent en Phase 4. Le passage de niveau n'est pas encore annoncé au joueur.
