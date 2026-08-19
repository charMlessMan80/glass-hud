# glass-hud

Projet personnel : une application Android affichant un HUD (heure,
notifications, météo courante, cap/waypoint) sur des lunettes XREAL One Pro,
branchées en USB-C à un téléphone Android.

## État réel au 2026-08-18

**Squelette généré, premier APK construit sur le poste — rien d'implémenté.**
Le projet Android vit dans `android/` (`./gradlew assembleDebug` y
fonctionne, chaîne d'outils fournie par `workstation-config`). C'est le
template par défaut (« Empty Activity » de `android create`), sans code
métier : ni HUD, ni notifications, ni météo, ni cap. Identifiant
d'application encore un placeholder (`com.example.glasshud`), non tranché.
Aucun appareil n'a encore été connecté ; aucun `adb`.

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
- `docs/glass-hud-evidence.md` — preuves détaillées par livrable (sorties de
  commandes, tableaux, historique complet).
