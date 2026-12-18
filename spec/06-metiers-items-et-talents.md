# Métiers, items custom et talents

[← Retour à la vision globale](./main.md)

## Métiers, items custom et talents

Les métiers de récolte donnent des items custom, récoltés uniquement dans les mondes ressources. Chaque métier a son propre arbre de talents, ce qui différencie les joueurs sans leur interdire quoi que ce soit.

**Métiers.** Mineur, Terrassier, Bûcheron, Pêcheur, Chasseur, Gardien, Agriculteur, Fleuriste. Éleveur et Apiculteur viendront plus tard ; en attendant, leurs sources (tondre, récolter une ruche) reviennent à l'Agriculteur ou au Chasseur.

**Item custom.** Un item custom a un matériau, une rareté fixe (nom en couleur) et une qualité variable (de `POOR` à `EXCEPTIONAL`). La rareté est surtout honorifique. La qualité est tirée à la récolte et améliorée par les talents. Un item custom ne peut pas servir d'ingrédient dans un craft vanilla. Renommé à l'enclume, il reste utilisable à l'artisanat et dans les contrats.

**Paliers d'items.** 4 items de palier 0 par métier (environ 32 au total). Comme tous les autres, chacun a un nœud de déblocage dans l'arbre : sans lui, sa chance de loot vaut 0 %. Le palier d'un item est le nombre de nœuds de déblocage traversés entre la racine et son propre nœud de déblocage : un item débloqué sans passer par un autre déblocage est de palier 0. Le palier est un repère de design, ni configuré ni calculé par le plugin : il sert à concevoir l'arbre et à choisir le tier de table qui utilise l'item.

**Sources de loot.** Une source est un couple action + bloc ou mob. L'action peut être : casser un bloc, tuer un mob, pêcher, ou une interaction, chaque sorte d'interaction étant un type d'action à part (tondre, récolter une ruche, écorcer…). Une même source peut donner plusieurs items et servir à plusieurs métiers : chaque métier tire ses propres items, indépendamment. Chaque item a sa propre chance de loot, déterminée par l'arbre. Elle vaut 0 % tant que l'item n'est pas débloqué. Si une même action fait tomber plusieurs items différents, le joueur touche l'XP de chacun. Exemple : tondre un mouton donne de la laine fine à l'éleveur, le tuer donne de la viande au chasseur.

Le butin custom tombe au sol à l'endroit de la récolte, comme le butin vanilla, et tout joueur peut le ramasser. L'XP va toujours à celui qui a récolté.

Pas de loot custom hors des mondes ressources, ni sur une culture pas mûre, ni sur un mob de spawner ou de ferme. Dans les mondes ressources, poser un bloc qui est une source de métier est interdit, ce qui empêche de reposer un bloc pour le recasser. Planter une culture reste permis.

**Arbre de talents.** Un nœud d'arbre fait l'une de ces choses : débloquer un item, augmenter sa chance de loot, augmenter la qualité, augmenter l'XP ou le gain d'argent. Le joueur commence chaque métier avec 1 point de talent, de quoi débloquer un premier item, puis reçoit un point de talent par niveau de métier. L'XP est gagnée à chaque item custom récolté, pas à la livraison, pour que la revente à un autre joueur ne fasse rien perdre.

**XP et niveau.** Chaque métier a son propre niveau et sa propre XP. Un proc de loot (une source qui donne un ou plusieurs items custom d'un coup) rapporte le montant d'XP fixe de l'item, multiplié par les bonus d'XP du joueur. Ce montant est défini item par item ; il ne dépend ni de la quantité lootée ni de la qualité. La courbe et le niveau maximal sont les mêmes pour tous les métiers : le niveau 10 de mineur vaut autant que le niveau 10 de pêcheur, soit 10 points de talent. La courbe est définie à la main, niveau par niveau, dans un fichier YAML commun, qui porte aussi le niveau maximal. Le passage de niveau est automatique dès que le joueur atteint l'XP requise : le coût du niveau est retiré de son XP, et le surplus est conservé. Le joueur en est averti par un message et un son : métier, niveau atteint et points de talent à dépenser. Si un gain fait passer plusieurs niveaux d'un coup, seul le niveau final est annoncé.

**Achat d'un talent.** Le joueur achète un niveau de talent à la fois, au prix en points défini pour ce niveau dans la configuration du talent ; les points sont retirés tout de suite. Un talent est achetable dès qu'au moins un de ses parents a un niveau (un talent sans parent l'est toujours). Pour l'instant, seul le staff peut réinitialiser les talents d'un joueur, métier par métier : tous ses points lui sont rendus, son niveau et son XP sont conservés.

**Bonus.** Un talent porte un bonus sur un item précis, de l'un de ces quatre types : `LOOT_CHANCE` (chance de loot), `QUALITY` (qualité), `XP` et `MONEY`. `MONEY` augmente les gains d'argent liés à l'item ; le module job se contente d'exposer sa valeur, ce sont les autres modules (contrats, ventes…) qui l'appliquent. Débloquer un item n'est pas un type à part : c'est le premier talent `LOOT_CHANCE` de l'item, qui fait passer sa chance de 0 à une valeur positive. Les bonus d'un même type s'additionnent ; pour l'XP, le multiplicateur vaut 1 plus la somme des bonus (+10 % et +5 % donnent ×1,15).

**Choix du métier.** `/jobs` ouvre un menu avec un panneau par métier. Le joueur y voit son niveau, son XP et ses points de talent à dépenser dans chaque métier. Un clic ouvre l'arbre du métier, d'où un bouton ramène à ce choix.

**Forme de l'arbre.** L'arbre de chaque métier est dessiné dans un fichier texte (`<Métier>.skills`). La racine est au centre et l'arbre peut grandir dans les quatre directions, sans limite de taille. Le menu montre une fenêtre de 9 colonnes sur 6 lignes, centrée sur la racine à l'ouverture, et se déplace avec les flèches haut, bas, gauche et droite.

**Qualité.** Cinq rangs : Médiocre, Normale, Bonne, Très bonne, Exceptionnelle (`POOR` à `EXCEPTIONAL`). Un item tombe en Médiocre, puis on tente de le monter d'un rang, encore et encore, jusqu'au premier échec ou jusqu'à Exceptionnelle. Chaque tentative réussit avec une chance égale à 5 % (chance de base, la même pour tous les items) plus la somme des bonus `QUALITY` de l'item. Sans talent, on obtient donc 95 % de Médiocre, 4,75 % de Normale, 0,24 % de Bonne, 0,012 % de Très bonne et une Exceptionnelle sur 160 000.

**Vocabulaire.** « Talents » et « points de talent » désignent l'arbre des métiers de récolte, « compétences » désigne l'artisanat, partout : specs, menus et code. Les noms de modules et le Miro mélangent encore les deux : à aligner.
