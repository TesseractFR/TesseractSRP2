# Courrier et boîte aux lettres

[← Retour à la vision globale](./main.md)

## Le courrier

Les joueurs s'envoient des lettres, qu'ils soient connectés ou non. Une lettre a un destinataire, un expéditeur, un sujet et un texte. Elle peut aussi porter des objets.

Le courrier est rangé **par joueur**, pas dans un meuble : une lettre attend son destinataire jusqu'à ce qu'il la supprime ou qu'elle expire, même si sa boîte aux lettres a été cassée entre-temps.

**Règles de la v1.**

- Le sujet n'est pas vide et fait au plus 32 caractères. Le texte fait au plus 500 caractères.
- On ne peut pas s'écrire à soi-même.
- Pour écrire à un joueur, il faut cliquer sur sa boîte aux lettres, dans son campement. On ne peut écrire ni depuis sa propre boîte, ni avec `/courrier`, ni en répondant à une lettre. Un joueur sans boîte en service ne peut donc pas recevoir de lettre d'un autre joueur.
- Si l'envoi est refusé, le formulaire revient avec le texte déjà saisi et la raison du refus.
- Une lettre arrive non lue. L'ouvrir la marque lue.
- Seul le destinataire peut lire ou supprimer une lettre.
- Une lettre qui contient encore des objets ne peut pas être supprimée par le joueur.
- Une lettre expire 90 jours après son envoi (`lifetime-days` dans `mail/mail.yml`), lue ou non, qu'elle vienne d'un joueur ou du serveur. Elle est alors supprimée, et les objets qui n'ont pas été récupérés sont détruits. Le menu de lecture affiche la date et prévient s'il reste des objets. La suppression passe toutes les heures.
- La boîte n'a pas de limite de capacité.
- Le joueur est prévenu à la réception s'il est connecté, et à sa connexion sinon.

**Objets joints.**

- Une lettre porte au plus 9 objets (9 piles). « Objets joints » dans le formulaire ouvre l'inventaire : un clic sur une pile la joint, un second clic la retire.
- Les objets restent dans l'inventaire de l'expéditeur jusqu'à l'envoi : abandonner la lettre ne fait rien perdre. Si un objet a disparu entre-temps, l'envoi est refusé.
- Sont interdits les parchemins de contrat, qui expirent, et les contenants remplis (boîtes de Shulker, sacs).
- L'expéditeur paie des frais de port pour chaque pile jointe : 10 lys par défaut, `postage-per-attachment` dans `mail/mail.yml`. Le formulaire et le menu de choix des objets affichent le total. S'il n'a pas assez de lys, l'envoi est refusé et rien n'est pris. Une lettre sans objet est gratuite.
- Si l'envoi échoue, l'expéditeur récupère ses objets et ses lys.
- Le destinataire récupère les objets un par un ou tous à la fois, dans la lettre ou depuis la liste du courrier. Ce qui ne rentre pas dans son inventaire reste dans la lettre.

**Courrier système.** Le serveur (hôtel des ventes, contrats, staff, events) peut aussi envoyer des lettres. Elles arrivent même si le joueur n'a pas posé de boîte. Le staff écrit à un joueur avec `/staffSrp mail send <joueur>` : la lettre est signée « l'équipe du serveur ». Elle peut porter des objets, avec les mêmes règles qu'entre joueurs : ils sont pris dans l'inventaire du membre du staff. Elle ne coûte pas de frais de port.

## La boîte aux lettres

La boîte aux lettres est un meuble ItemsAdder.

- Chaque joueur a une seule boîte, posée dans son propre campement.
- Le propriétaire y lit son courrier. Un visiteur qui clique dessus écrit une lettre au propriétaire.
- `/courrier` ouvre la boîte à distance, comme un clic du joueur sur la sienne. La commande est réservée à la permission `tesseract.srp.mail`.
- Seul le propriétaire peut casser sa boîte. Pour la déplacer, il la casse et la repose.
- Si le campement est supprimé ou si le chunk de la boîte est abandonné, elle n'est plus en service : le joueur peut en poser une autre, et n'importe qui peut casser l'ancienne là où il a le droit de casser.
- Casser la boîte ne perd aucune lettre : elle n'est qu'un point d'accès.

## Plus tard

Drapeau sur la boîte quand du courrier attend, et remplacement de la boîte de retrait de l'hôtel des ventes par du courrier système.
