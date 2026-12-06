# Reste à faire — `job-adapter`

## Implémentation à compléter

- [ ] Brancher le clic du menu des talents sur `JobTalentPurchaseService` (aujourd'hui `upgradeSkill` ne fait rien), avec un message pour chaque refus.
- [ ] Décider si les fichiers métier et arbres doivent être rechargés à chaud; corriger le pseudo-cache de `YamlJobTalentTreeRepository` (`&& false`) si le cache est voulu.
- [ ] Valider les fichiers YAML (champs requis, enum `Bonus`, matériaux, nombre de prix et de valeurs par niveau) avec une erreur qui nomme le fichier et la clé.
- [ ] Vérifier si le listener de casse doit ignorer les événements annulés et les mondes/blocs non concernés avant d’appeler le domaine.

## Interface

- [ ] Afficher des messages d’erreur ou de succès lors d’un clic de talent selon le résultat réel de l’achat.
