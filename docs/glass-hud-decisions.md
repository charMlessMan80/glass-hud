# glass-hud — décisions

Décisions arrêtées, datées et numérotées (`D001`, `D002`, …), avec leur
motif complet et leur historique de révision (`ÉTAIT : …` puis `[RÉVISÉE
le AAAA-MM-JJ]` — l'historique se marque, il ne s'efface pas). **Consulté
au besoin, pas relu à chaque session** — contrairement à `docs/glass-
hud-facts.md`, qui en tient la table de renvoi (numéro, intitulé d'une
ligne, statut) et reste le document relu à chaque tour.

Une décision candidate (non arrêtée : pas de date, pas de numéro, motif
non définitif) n'a pas sa place ici — elle reste dans `docs/glass-hud-
facts.md` §2 tant qu'elle n'est pas tranchée.

Scindé de `docs/glass-hud-facts.md` au livrable 24 (`docs/glass-hud-
evidence.md`, livrable 24) : les treize décisions ci-dessous sont reprises
telles quelles, sans reformulation ni compression.

## Décisions (D001–D013)

- **D001** (2026-08-15) — Le dépôt est public dès le premier commit. Motif :
  état déjà constaté (`docs/glass-hud-evidence.md`, livrable 1 §1), à
  intégrer dans toute règle de confidentialité.
- **D002** (2026-08-15) — Chaîne d'outils Android spécifiée/installée dans
  `workstation-config`, jamais dans `glass-hud`. Motif : redéployabilité du
  poste ; `glass-hud` reste un dépôt applicatif pur.
- **D003** (2026-08-15) — Périmètre MVP : heure, notifications, météo
  courante, cap/waypoint, plus un menu d'activation/désactivation de chacun.
  **ÉTAIT** « à réexaminer » (livrable 3b, O7 : DeX affiche déjà les
  notifications, en bulle). **[RÉVISÉE le 2026-08-18, livrable 4]**
  `[PILOTE-DÉCLARÉ]` : le HUD construit son propre panneau, persistant/
  filtrable/positionné, distinct de la bulle native (sous-question restante,
  §3). Renvois à D003 rejoués : `docs/glass-hud-evidence.md`, livrable 4 §1.
- **D004** (2026-08-15) — La clé d'API météo reste hors du dépôt. Motif :
  conséquence de D001 — une clé committée reste exposée même après
  suppression ultérieure du fichier.
- **D005** (2026-08-16) — Cible d'affichage : 1920×1080, ratio 16:9. Motif :
  DeX expose cette résolution (O8 `[MESURÉ-PILOTE]`) ; les modes 21:9/32:9
  des lunettes ne sont pas exploitables en DeX. Réserve de datation :
  `docs/glass-hud-evidence.md`, livrable 3b.
- **D006** (2026-08-16) — Aucun SDK XREAL n'est utilisé.
  Motif : conséquence de P3 (§5 ci-dessous), établie par O2 + la lecture
  NRSDK/XREAL SDK du livrable 1 (voir P3 pour le détail de ce qui l'établit
  et de ce qui la rendrait fausse).
- **D007** (2026-08-18, livrable 4) — Projet généré dans `android/`, jamais
  à la racine. Motif mesuré : `android create -o .` refuse d'écrire dans un
  répertoire non vide (le générateur produit son propre `.gitignore`
  racine, en conflit avec celui du dépôt) ; `android/` évite aussi la
  confusion `app/app/` avec le module Gradle `app` que le template crée
  lui-même. Détail : `docs/glass-hud-evidence.md`, livrable 4 §2.
- **D008** (2026-08-18, livrable 4) — Fournisseur météo : Open-Meteo.
  `[PILOTE-DÉCLARÉ]`. **Réserve non levée** : « sans clé, gratuit pour usage
  non commercial » vient du pilote via l'agent, jamais lu sur une source
  officielle — `@VERIF : conditions d'usage Open-Meteo (clé, gratuité,
  limites), à vérifier sur la doc officielle avant toute implémentation ;
  si une clé s'avère nécessaire, la question de son stockage (D004) se
  rouvre.`
- **D009** (2026-08-19, livrable 19) — `applicationId`/`namespace` :
  `io.github.charmlessman80.glasshud`. **ÉTAIT** `com.example.glasshud`
  (placeholder). Motif (pilote) : domaine inversé sur le compte GitHub,
  identifiant durable. **ÉTAIT** aussi : `package`/arborescence Kotlin NON
  renommés, dette assumée. **[RÉVISÉE le 2026-08-19, livrable 23]**
  Renommés (`io/github/charmlessman80/glasshud/`) : la divergence n'était
  pas neutre — `aapt`+`dexdump` croisés montraient que le manifeste
  fusionné résolvait `.MainActivity` vers une classe absente du dex,
  l'app ne se serait pas lancée. Détail : `docs/glass-hud-evidence.md`,
  livrable 23 §4.
- **D010** (2026-08-19, livrable 19) — `minSdk` : `34`. **ÉTAIT** `24`.
  Motif de principe (pilote) : l'app n'a de sens qu'avec DisplayPort
  alt-mode + DeX ; `34` garde deux versions de marge sous `compileSdk 36`.
  `@VERIF : version Android minimale documentée pour DeX/DisplayPort
  alt-mode — non trouvée (pages Samsung Developer/Knox FAQ, HTML brut,
  2026-08-19) ; 34 reste un choix de principe, pas une exigence établie.`
- **D011** (2026-08-19, livrable 23) — Contrainte durable : le centre de
  l'écran doit rester libre (ne gêne pas la vision directe). Motif
  (pilote) : un élément central occulte en continu, contrairement à un
  élément périphérique. Exception ponctuelle assumée pour ce livrable
  seul : l'heure y est placée pour juger lisibilité et transparence,
  sera déplacée. Détail : `docs/glass-hud-evidence.md`, livrable 23.
- **D012** (2026-08-19, livrable 23) — Mécanismes d'affichage retenus,
  sourcés sur `developer.android.com` : plein écran par
  `WindowInsetsControllerCompat.hide(systemBars())` (remplace l'ancien
  `SYSTEM_UI_FLAG_FULLSCREEN`) ; écran maintenu allumé par
  `FLAG_KEEP_SCREEN_ON` (aucune permission) ; heure mise à jour par une
  boucle `LaunchedEffect`/`delay` recalée sur l'horloge réelle, sans les
  secondes pour ce premier test (moins de recompositions/clignotement,
  réglage isolé dans `ClockDisplay`). Détail : `docs/glass-hud-
  evidence.md`, livrable 23 §2.
- **D013** (2026-08-19, livrable 23) — Squelette Navigation3/ViewModel/
  `DataRepository` du template retiré (jamais utilisé par un écran unique
  statique), dépendances correspondantes retirées de `build.gradle.kts`.
  Motif : « pas de structure pour des éléments qui n'existent pas
  encore » (objet de ce livrable) ; reviendra si un second écran l'exige.

