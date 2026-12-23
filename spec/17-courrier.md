# Courrier et boîte aux lettres

[← Retour à la vision globale](./main.md)

## Le courrier

Les joueurs s'envoient des lettres, qu'ils soient connectés ou non. Une lettre a un destinataire, un expéditeur, un sujet et un texte. Plus tard, elle pourra porter des objets.

Le courrier est rangé **par joueur**, pas dans un meuble : une lettre attend son destinataire jusqu'à ce qu'il la supprime, même si sa boîte aux lettres a été cassée entre-temps.

**Règles de la v1.**

- Le sujet n'est pas vide et fait au plus 32 caractères. Le texte fait au plus 500 caractères.
- On ne peut pas s'écrire à soi-même.
- Pour écrire à un joueur, il faut cliquer sur sa boîte aux lettres, dans son campement. On ne peut écrire ni depuis sa propre boîte, ni avec `/courrier`, ni en répondant à une lettre. Un joueur sans boîte en service ne peut donc pas recevoir de lettre d'un autre joueur.
- Si l'envoi est refusé, le formulaire revient avec le texte déjà saisi et la raison du refus.
- Une lettre arrive non lue. L'ouvrir la marque lue.
- Seul le destinataire peut lire ou supprimer une lettre.
- Le joueur est prévenu à la réception s'il est connecté, et à sa connexion sinon.

**Courrier système.** Le serveur (hôtel des ventes, contrats, staff, events) peut aussi envoyer des lettres. Elles s'affichent avec une icône à part, un livre, et arrivent même si le joueur n'a pas posé de boîte. Le staff écrit à un joueur avec `/staffSrp courrier envoyer <joueur>` : la lettre est signée « l'équipe du serveur ».

## La boîte aux lettres

La boîte aux lettres est un meuble ItemsAdder.

- Chaque joueur a une seule boîte, posée dans son propre campement.
- Le propriétaire y lit son courrier. Un visiteur qui clique dessus écrit une lettre au propriétaire.
- `/courrier` ouvre la boîte à distance, comme un clic du joueur sur la sienne. La commande est réservée à la permission `tesseract.srp.mail`.
- Seul le propriétaire peut casser sa boîte. Pour la déplacer, il la casse et la repose.
- Si le campement est supprimé ou si le chunk de la boîte est abandonné, elle n'est plus en service : le joueur peut en poser une autre, et n'importe qui peut casser l'ancienne là où il a le droit de casser.
- Casser la boîte ne perd aucune lettre : elle n'est qu'un point d'accès.

## Plus tard

Objets joints, capacité de la boîte, expiration des lettres, frais de port, drapeau sur la boîte quand du courrier attend, et remplacement de la boîte de retrait de l'hôtel des ventes par du courrier système.
