# glass-hud

Projet personnel : une application Android affichant un HUD (heure,
notifications, météo courante, cap/waypoint) sur des lunettes XREAL One Pro,
branchées en USB-C à un téléphone Android.

## État réel au 2026-08-15

**Rien n'est encore construit.** Ce dépôt ne contient, à cette date, aucun
code d'application — seulement de la documentation de cadrage
(`CLAUDE.md`, `docs/glass-hud-facts.md`) et les fichiers de base d'un dépôt
Git. Aucune chaîne d'outils Android n'a encore été installée sur le poste de
développement ; aucun appareil n'a encore été connecté.

## Ce que ce n'est pas

- Ce n'est pas une application utilisant le SDK XREAL pour du rendu
  stéréoscopique immersif : l'hypothèse de travail actuelle (à confirmer
  matériellement, voir `docs/glass-hud-facts.md`) est que les lunettes
  fonctionnent comme un écran externe ordinaire, et que `glass-hud` est une
  application Android classique sans dépendance à un SDK propriétaire.
- Ce n'est pas un produit fini ni un projet visant nécessairement une
  publication sur un store d'applications — cette question est ouverte, non
  tranchée.

## Dépôt public

**Ce dépôt est public dès son premier commit.** L'application visée écoute
les notifications système du téléphone ; aucune trace de journal, capture
d'écran, vidage d'appareil ou clé d'API n'est committée ici — voir la
politique détaillée dans `CLAUDE.md`.

## Documentation

- `CLAUDE.md` — règles de travail sur ce dépôt, avec leur motif.
- `docs/glass-hud-facts.md` — faits sourcés, décisions datées et points
  ouverts du projet.
