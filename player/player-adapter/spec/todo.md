# Reste à faire — `player-adapter`

- [x] Décider la politique de lecture d’un joueur absent : `SrpPlayerProfileService` lui crée un compte et sauvegarde son profil par défaut.
- [ ] Remplacer l’argent par l’`AccountId` dans `SrpPlayerEntity`.
- [ ] Créer un compte pour chaque joueur déjà enregistré et y reporter son solde actuel.
- [ ] Adapter `MoneyStaffCommand` et `PlayerRankProgressMenu` : lire le solde avec `PlayerMoneyService.getBalance` et passer des `MoneyValue`.
