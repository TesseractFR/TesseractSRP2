# Spec — `economy-domain`

## Modèle

- Un `Account` a un identifiant (`AccountId`) et un solde (`AccountBalance`), tous deux obligatoires.
- `AccountId` contient un UUID, obligatoire.
- `AccountBalance` contient un montant en lys, un `BigDecimal` obligatoire. Il peut être négatif.
