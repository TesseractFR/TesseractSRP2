# Reste à faire — `job-domain`

- [ ] Récolte : chance d'un objet = somme de ses talents `LOOT_CHANCE` (0 tant qu'il n'est pas débloqué), qualité à 5 % de base plus les bonus `QUALITY`, bornes des chances, expérience de chaque objet obtenu multipliée par 1 + les bonus `XP`, `JobItemHarvestedEvent`, `RandomGenerator` injecté.
- [ ] Sources : casser, tuer, pêcher, et un type d'action par sorte d'interaction (tondre, récolter une ruche, écorcer…) ; plusieurs métiers par source, chacun tire ses propres objets.
- [ ] Règles de monde (mondes ressources seulement) et d'origine (culture pas mûre, mob de spawner ou de ferme).
- [ ] Remplacer `Material` par `MaterialName` de `common-domain`.
