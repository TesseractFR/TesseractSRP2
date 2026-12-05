# Décisions ouvertes et TODO

[← Retour à la vision globale](./main.md)

## Décisions ouvertes et TODO

Des décisions de design restent à trancher avant d'écrire les specs, puis une liste de travaux techniques qui bloquent la v1.

**Décisions de design.**

- [ ] Contrats du spawn : tableau personnel de 6, un nouveau contrat toutes les 2 à 3 heures, 2 à 5 slots (commentaire ouvert).
- [ ] Contrats de guilde : individuels, communs à la guilde, ou mixtes. Rythme de renouvellement et écart de revenu avec le spawn.
- [ ] Taxe de guilde sur les contrats du spawn : oui ou non, et taux maximal.
- [ ] Recraft et catalyseur : dans la v1 ou plus tard.
- [ ] Tables de guilde : membres gratuits ; l'accès des autres guildes est probablement inutile, à confirmer (interdit ou payant).
- [ ] Coût de création d'une guilde, et avantages de rejoindre plutôt que créer.
- [ ] Mineurs automatiques de colonie : rendement, items custom exclusifs par biome.
- [ ] Plafond du niveau de guilde selon le nombre de membres.
- [x] Liste finale des métiers : les 8, Éleveur et Apiculteur plus tard (`06`).
- [x] Nombre de paliers de qualité : cinq rangs, de POOR à EXCEPTIONAL (`06`).
- [ ] Nombre de disciplines d'artisanat.
- [ ] Contenu exact des grades et des grades VIP.
- [ ] Premiers crafts utiles : armes, armures, potions, déco.
- [ ] Les 2 ou 3 premiers events et leurs récompenses.
- [ ] Shop du spawn : liste des items vendus, confirmer qu'il ne rachète rien.
- [ ] Différence concrète entre shops de campement et shops de ville.
- [ ] Période du classement de guildes (pas de saison en v1, seulement les réinitialisations des mondes ressources).

**Travaux techniques bloquants.**

- [ ] Achat de talents : sans lui, aucun item de palier 1 ou plus n'est accessible.
- [ ] Sauvegarde des chunks de territoire et recherche d'un campement par chunk.
- [ ] Brancher la monnaie au solde réel (création de guilde, banque).
- [ ] Sauvegarder le butin de craft.
- [ ] Drops custom à la casse de bloc et à la mort de mob, avec de nouveaux types de source : tuer et interagir.
- [ ] Craft : récupération de composants, craft double, qualité des ingrédients (nécessaire au recraft).
- [ ] Aligner le vocabulaire entre talents (métiers) et compétences (artisanat), dans les modules comme dans le Miro.
- [ ] Rechargement à chaud des fichiers de configuration.

**Bêta (un mois).** Limitée au tier 1. Mesurer la cadence de récolte et le revenu horaire de chaque métier, les flux d'argent, les drops par heure, puis ajuster les valeurs.
