# glass-hud — journal de faits

Synthèse relue à chaque session : définitions, table de renvoi des décisions,
points ouverts, frontière de validation, statut des prémisses. Deux documents
consultés au besoin, pas relus systématiquement — une information vit à un
seul endroit, celui-ci y renvoie : `docs/glass-hud-evidence.md` (preuves,
sorties de commandes, citations, tableaux datés par livrable) et `docs/
glass-hud-decisions.md` (texte complet des décisions, motif, historique de
révision — scindé au livrable 24).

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
compte elle-même. Ce que le comptage garantit réellement : voir « 0b »
(invariant numérique retiré au livrable 24, il ne tenait pas).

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

**[RÉVISÉE le 2026-08-20, livrable 24]** — **ÉTAIT** un invariant
numérique (`facts.md` = points+1, `evidence.md` = points, posé livrable
2c) : signalé comme non vérifié depuis le livrable 4, jamais audité,
retiré ici après vérification qu'il ne tenait pas — un invariant faux
donne l'illusion d'un contrôle. Cause établie (`docs/glass-hud-
evidence.md`, livrable 24) : `facts.md` compte des CITATIONS littérales,
pas des points distincts — un même point cité plusieurs fois (P2, P6)
gonfle le total au-delà de « points + 1 ». `evidence.md` est un journal
jamais réédité rétroactivement (l'historique se marque, il ne s'efface
pas) : la citation d'un point depuis résolu ailleurs y reste, étiquette
d'attente comprise (vérifié : P1/sous-point bouton, clos dans ce fichier,
encore marqué en attente dans evidence.md, livrable 1) — son compte ne
peut structurellement pas égaler les points actuellement ouverts.

Ce qui tient réellement, sur les quatre documents (`docs/glass-hud-
decisions.md` inclus depuis la scission) : `CLAUDE.md` = **0** toujours
(construction, règle 14) — seule égalité vérifiable. Ailleurs, le compte
est un plancher bruyant, pas une mesure exacte des points ouverts.

**Ce que ce comptage ne peut PAS détecter** : une affirmation non sourcée
JAMAIS marquée — il voit le bruit, pas l'absence. Un compte juste prouve
seulement qu'aucun point identifié n'a perdu son marqueur, jamais que tout
est sourcé.

## 1. Décisions — table de renvoi

Texte complet, motif, historique de révision : `docs/glass-hud-
decisions.md`, pas relu à chaque session (contrairement à ce fichier-ci).
Scindé au livrable 24 — motif : treize décisions occupaient l'essentiel de
la croissance du fichier pour la relecture la moins fréquente.

| # | Intitulé | Statut |
|---|----------|--------|
| D001 | Dépôt public dès le premier commit | En vigueur |
| D002 | Outillage Android dans `workstation-config`, jamais ici | En vigueur |
| D003 | Périmètre MVP (heure, notifications, météo, cap, menu) | Révisée (livrable 4) |
| D004 | Clé d'API météo hors du dépôt | En vigueur |
| D005 | Cible d'affichage 1920×1080, 16:9 | En vigueur |
| D006 | Aucun SDK XREAL utilisé | En vigueur |
| D007 | Projet généré dans `android/`, jamais à la racine | En vigueur |
| D008 | Fournisseur météo : Open-Meteo | En vigueur, réserve non levée |
| D009 | `applicationId`/`namespace`/`package` alignés | Révisée (livrable 23) |
| D010 | `minSdk` : `34` | En vigueur, réserve non levée |
| D011 | Centre de l'écran libre (contrainte durable) | En vigueur |
| D012 | Mécanismes d'affichage (plein écran/veille/mise à jour) | En vigueur |
| D013 | Squelette Navigation3/ViewModel/`DataRepository` retiré | En vigueur |

## 2. Décisions candidates — non arrêtées

Restent ici, pas dans `docs/glass-hud-decisions.md` (livrable 24, argumenté
`docs/glass-hud-evidence.md`) : ni date, ni numéro, ni motif définitif —
plus proches par nature d'un point ouvert (§3) que d'une décision arrêtée.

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
  révisée (`docs/glass-hud-decisions.md`) répond à « que doit apporter le
  HUD ». Reste ouvert : la bulle s'affichera-t-elle par-dessus le HUD sans
  que l'app la contrôle ?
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
  livrable 19 §4. Mesure supplémentaire non résolutive (livrable 23) :
  30,0 → 28,4 Mio après retrait de D013 — sens inverse, ne tranche pas.
- Verrouillage d'orientation (`android:screenOrientation="landscape"`,
  livrable 23) : `@VERIF : effet réel en session DeX/lunettes — API 36
  ignore cette valeur sur grand écran (sw ≥ 600dp), non vérifiable sans
  appareil.` Détail : `docs/glass-hud-evidence.md`, livrable 23 §2d.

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
livrable 24, décisions D001-D013 scindées vers `docs/glass-hud-
decisions.md` (table de renvoi ici), invariant de comptage `§0b` corrigé
après vérification qu'il ne tenait pas.
