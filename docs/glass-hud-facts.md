# glass-hud — journal de faits

Synthèse relue à chaque session : définitions, décisions, points ouverts,
frontière de validation, statut des prémisses. Le détail des preuves (sorties
de commandes, citations, tableaux datés par livrable) vit dans
`docs/glass-hud-evidence.md`, consulté au besoin, pas relu systématiquement —
une information vit à un seul endroit, l'autre document y renvoie.

L'historique se marque (`ÉTAIT : …` puis `[RÉVISÉE le AAAA-MM-JJ]`), il ne
s'efface pas.

## 0. Étiquettes de provenance (définitions littérales)

Toute affirmation technique doit être retraçable jusqu'à un artefact lu ; à
défaut elle porte `@VERIF : <où le confirmer>`. `CLAUDE.md` n'en contient
volontairement aucune occurrence, pour qu'un `grep` de ce marqueur sur
`CLAUDE.md` reste un contrôle exploitable.

Décision (livrable 2c, motif : `docs/glass-hud-evidence.md`) : seule
occurrence littérale délibérée hors des points réellement en attente
(règle 14 de `CLAUDE.md`) — sinon l'auto-documentation d'un comptage se
compte elle-même. Le compte ici vaut donc toujours (points en attente) + 1,
voir « 0b ».

- `[MESURÉ-AGENT]` — mesuré par l'agent sur ce poste (ou via un outil réseau
  qu'il pilote directement), rejouable.
- `[MESURÉ-PILOTE]` — mesuré par le pilote sur le téléphone ou les lunettes,
  recollé ici. Authentique, NON rejouable par l'agent, périmable, à redater.
- `[PILOTE-DÉCLARÉ]` — affirmé par le pilote, pas une mesure ; hypothèse tant
  que rien ne l'a recoupé.
- `[EXTERNE : <source nommée>]` — documentation ou publication tierce, avec
  le nom de la source et si possible l'URL.

Nuance (une requête HTTP agent porte les deux étiquettes à la fois,
acte + contenu) : détail, `docs/glass-hud-evidence.md`, livrable 4 §0.

## 0b. Ce que garantit le comptage de l'étiquette d'attente — et ce qu'il ne garantit pas

Invariant (livrable 2c), à relire avant tout comptage cité dans un rapport :
`CLAUDE.md` = **0** toujours ; `docs/glass-hud-facts.md` = (points
réellement en attente) **+ 1** (la définition, §0) ; `docs/glass-hud-
evidence.md` = exactement (points réellement en attente), sans décalage.

**Ce que ce comptage ne peut PAS détecter** : une affirmation non sourcée
JAMAIS marquée — il voit le bruit, pas l'absence. Un compte juste prouve
seulement qu'aucun point identifié n'a perdu son marqueur, jamais que tout
est sourcé.

## 1. Décisions initiales (datées, numérotées, avec motif)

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
  identifiant durable. `package`/arborescence Kotlin NON renommés
  (`com/example/glasshud/`) — pas requis par la build (vérifié), dette
  assumée, §3.
- **D010** (2026-08-19, livrable 19) — `minSdk` : `34`. **ÉTAIT** `24`.
  Motif de principe (pilote) : l'app n'a de sens qu'avec DisplayPort
  alt-mode + DeX ; `34` garde deux versions de marge sous `compileSdk 36`.
  `@VERIF : version Android minimale documentée pour DeX/DisplayPort
  alt-mode — non trouvée (pages Samsung Developer/Knox FAQ, HTML brut,
  2026-08-19) ; 34 reste un choix de principe, pas une exigence établie.`

## 2. Décisions candidates — non arrêtées

- Mécanisme de persistance des préférences d'affichage (`SharedPreferences`,
  `DataStore`, autre).
- Comportement du cap à l'arrêt (rien afficher, dernière valeur, ou
  indicateur explicite de non-validité — cf. P7).
- Publication sur le Play Store — subordonnée à la levée de `@VERIF` sur P6.

## 3. Points ouverts

(Un point résolu n'apparaît plus ici — l'historique de sa résolution vit
dans `docs/glass-hud-evidence.md`, pas dans la liste active.)

- Débogage `adb` sans fil (USB-C occupé) ; piste : Wi-Fi plutôt qu'USB.
  Outillage installé (livrable 4) — M4 différée à un livrable de
  déploiement, plus par manque d'outillage (`docs/procedures/03-mesures-
  materiel.md`).
- Fournisseur météo et mécanisme de stockage local de la clé (D004 dit
  « hors du dépôt », pas « où »).
- Sous-point `@VERIF` de P6 (déclaration restreinte Play Store, en attente),
  à retraiter si la publication redevient d'actualité.
- Sous-point `@VERIF` de P2 (statut Nebula, série One/X1) — corroboré par
  O3 `[PILOTE-DÉCLARÉ]` sans refermer : une déclaration n'est pas une source
  lue.
- `.claude/agent-memory/` documenté comme destiné à être committé
  (`docs/glass-hud-evidence.md`, livrable 2b §4), n'existe pas encore —
  surface de fuite potentielle sur un dépôt public, non tranché.
- **(1/2 résolue livrable 4)** DeX affiche la bulle native (O7) ; D003
  révisée répond à « que doit apporter le HUD » (§1). Reste ouvert : la
  bulle s'affichera-t-elle par-dessus le HUD sans que l'app la contrôle ?
- Lancement de l'app dans la session DeX au branchement : manuel ou
  automatique ? Aucune observation ne le renseigne (livrable 3b).
- Portée de l'indépendance DeX/téléphone (O4) pour un service en
  arrière-plan : non renseignée (livrable 3b).
- **(O11 ajoutée livrable 4)** O9/O11 : app au premier plan et session DeX
  survivent au verrouillage, des heures pour O11 `[MESURÉ-PILOTE]`. Ce que
  devient un SERVICE en arrière-plan reste NON établi — deux mécanismes
  distincts.
- Composants SDK installés par la build (303 Mio) : ancrage TLS + empreinte
  **sha1** (pas sha256) publiée par Google dans le même manifeste que le
  fichier qu'elle authentifie — jamais examiné avant ce livrable. Détail :
  `docs/glass-hud-evidence.md`, livrable 4 §6.
- **Incident de méthode (livrable 19)** : le rapport du livrable 4 (16 août)
  a été écrasé au suivant (numéro réutilisé, aucun instantané Btrfs, perte
  acceptée — `docs/glass-hud-evidence.md`, livrable 19 §4). Corollaire
  jamais énoncé avant : hors dépôt = hors contrôle de version, sans
  protection à l'écrasement. Correctif appliqué : un prompt désignant un
  chemin de rapport exige qu'il n'existe pas — garde côté rédacteur, pas une
  garantie. Ce qui le lèverait, non tranché : dépôt de rapports versionné,
  ou refus d'écrasement par construction.
- `namespace`/`applicationId` (D009) divergent du `package` Kotlin réel
  (`com/example/glasshud/`) — build réussie ainsi (vérifié), incohérence
  assumée : renommer le code source est une implémentation, hors périmètre.
- **Rapatrié depuis `docs/glass-hud-evidence.md` (livrable 19 §2, refoulé
  faute de place, ramené ici au livrable 20)** :
  `@VERIF : différences d'API 24→34 pertinentes pour le périmètre MVP —
  ACCESS_BACKGROUND_LOCATION (API 29), POST_NOTIFICATIONS (API 33, ne
  concerne que les notifications émises par l'app, pas l'écoute système),
  canaux de notification (API 26) — non creusé, trop large pour le
  livrable qui l'a soulevé.` Point distinct, déjà établi (pas en
  attente) : un service en premier plan doit déclarer un type dès API 34
  **ciblée** — déclenché par `targetSdk` (déjà 36), pas par `minSdk`, à
  ne pas confondre dans une future implémentation.
- **APK plus volumineux après `applicationId`/`minSdk` (livrable 19)** :
  11,9 → 30,0 Mio, reproduit identique après `clean` complet — effet réel,
  pas un artefact incrémental. **Contre-intuitif** : monter `minSdk`
  réduit normalement la taille (moins de compatibilité, plus de code
  fourni par la plateforme) — direction observée contraire au mécanisme
  attendu. Deux variables ont changé ensemble (`applicationId`/`namespace`
  ET `minSdk`), aucune isolée. Ce qui trancherait : une build de contrôle
  changeant une seule variable — non lancée ici, `android/` hors
  périmètre de ce livrable. Détail : `docs/glass-hud-evidence.md`,
  livrable 19 §4.

## 4. Frontière : validable localement / exige l'appareil / exige les lunettes portées

- **Compilable et testable sur le poste seul** (une fois l'outillage installé
  par `workstation-config`) : logique métier pure (formatage horaire, calcul
  du cap affiché, machine à états du HUD, parsing météo) en tests JVM
  unitaires, sans émulateur. Compilation Gradle/Kotlin elle-même.
- **Exige l'appareil mais pas les lunettes** : déclenchement réel de la
  permission d'écoute des notifications (cf. P6), comportement en session DeX
  (P4), débogage `adb`, rendu du HUD sur l'écran du téléphone seul.
- **Exige les lunettes portées** : contraste noir/transparent (P5), confort
  de lecture, champ de vision, stabilité de l'ancrage en mouvement réel,
  luminosité ambiante.

Conséquence : l'agent ne valide jamais la troisième catégorie, ni la
deuxième sans que le pilote recolle des sorties `[MESURÉ-PILOTE]`.

## 5. Statut des prémisses P1–P7

Détail (citations, raisonnement complet, historique intégral des révisions
avec `ÉTAIT`/`[RÉVISÉE]`) : `docs/glass-hud-evidence.md`, livrable 1 §3 pour
l'état initial, livrable 3c pour l'historique consolidé des révisions.

| # | Statut | Établi par | Révisée |
|---|--------|-----------|---------|
| P1 | Vérifiée (affiche sans app) ; sous-point réglage au bouton **SANS OBJET POUR L'ARCHITECTURE** (2026-08-16) — propriété matérielle hors de portée de toute API Android, close via P3/D006, pas mesurée | O2 `[MESURÉ-PILOTE]` ; VR-Expert ; xreal.com | livrables 3b, 3c |
| P2 | Partiellement vérifiée + `@VERIF` (en attente : statut Nebula) | xreal.gitbook.io ; O3 `[PILOTE-DÉCLARÉ]` corrobore sans refermer | — |
| P3 | **Établie** — aucun SDK XREAL requis (D006). Réfuterait P3 : une fonctionnalité du MVP (D003) exigeant une bibliothèque XREAL plutôt que les API Android standard — rien observé en ce sens. | O2 + lecture NRSDK/XREAL SDK (livrable 1) | livrable 3b |
| P4 | **Établie** | O5 `[MESURÉ-PILOTE]` | livrable 3b |
| P5 | Établie, avec réserve (niveau d'assombrissement et luminosité ambiante non consignés) | O1 `[MESURÉ-PILOTE]` | livrable 3b |
| P6 | Vérifiée (1/2) ; **NON ÉTABLIE** (1/2) — `@VERIF`, en attente, pas réfutée | source.android.com ; support.google.com | livrable 2 |
| P7 | Vérifiée sur le principe, source primaire non lue | Sources secondaires concordantes | — |

## 6. Chaîne d'outils `workstation-config` — pour l'essentiel en place

JDK/SDK/`ANDROID_HOME`/`PATH` installés depuis D002 ; `gradlew` rend un
Gradle global inutile (confirmé livrable 4). Reste ouvert : IDE/`kotlinc`,
conteneurisation `podman`. Historique : `docs/glass-hud-evidence.md`,
livrable 4 §0.

## Historique des révisions

Journal complet, un paragraphe par livrable, daté : `docs/glass-hud-
evidence.md` (rapatrié depuis ce fichier au livrable 3c — c'est de
l'historique, pas une synthèse à relire chaque tour). Dernière entrée :
livrable 20, plafond relevé à 250 (règle 15, `CLAUDE.md`), point sur les
API 24→34 rapatrié, point ouvert sur la taille de l'APK ajouté.
