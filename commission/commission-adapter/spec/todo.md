# Reste à faire — `commission-adapter`

## Affichage

- [ ] Lore d'une commission : indiquer comment obtenir l'item (métier ou compétence, et sa source) pour que les joueurs ne soient pas perdus. L'information n'existe pas encore pour les items de récolte : elle viendra des configurations de métier.

## Territory (branche séparée)

- [ ] `GuildService` : lire et débiter la banque sans joueur, puis relier `GuildServiceBankPort`.
- [ ] `GuildService` : verser argent et XP de guilde (avec les montées de niveau), puis relier `GuildServiceIncomePort`.
- [ ] `GuildService` : lister les membres d'une guilde, puis relier `GuildServiceMembershipPort.findMembersByGuild`.
- [ ] Publier un événement à la suppression d'une guilde et appeler `CommissionBoardService.deleteGuildBoard`.
- [ ] `NatureProtectionListener` : laisser le staff poser le tableau du spawn dans la nature.
