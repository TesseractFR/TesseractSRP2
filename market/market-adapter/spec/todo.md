# Reste à faire — `market-adapter`

## Remplacements provisoires

- [ ] `GuildServiceBankPort` : relier à `GuildService` quand la MR des commissions (#195) sera sur master (`payFromBank` pour le retrait ; pour le crédit, `addIncome` fait aussi monter la guilde de niveau, à voir), puis rendre à `YamlShopLimitPort` les limites par rang de guilde.

## À vérifier en jeu

- [ ] Fenêtre d'enclume de l'hôtel des ventes avec InvUI 2.5.2 sur Paper 26.3.
- [ ] Commerce d'un client avec un shop posé dans un campement ou une ville : la protection des territoires ne doit pas bloquer le clic.
- [ ] Calage des textures des sous-menus de l'hôtel des ventes avec `ItemAdderMenu`, et `y_position` de la texture de l'enclume.
- [ ] Masquage du libellé « Inventaire » par `inventory_label.yml` dans le pack ItemsAdder.
- [ ] Vente d'un parchemin de contrat : mise en vente sous le plafond, achat, retrait dans la boîte de retrait, et disparition d'un parchemin expiré.
