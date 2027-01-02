# Reste à faire — `player-adapter`

- [x] Décider la politique de lecture d’un joueur absent : `SrpPlayerProfileService` lui crée un compte et sauvegarde son profil par défaut.
- [x] Remplacer l’argent par l’`AccountId` dans `SrpPlayerEntity`.
- [x] Adapter `MoneyStaffCommand` et `PlayerRankProgressMenu` à `PlayerMoneyService`.

## Au déploiement

- [ ] Recréer la base : supprimer les tables, pas seulement les vider, sinon l’ancienne colonne `money` de `t_srp_player` resterait.
