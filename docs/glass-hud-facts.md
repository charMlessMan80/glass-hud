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

Décision (livrable 2c, motif détaillé : `docs/glass-hud-evidence.md`) :
cette définition reste la SEULE occurrence littérale délibérée hors des
points réellement en attente (règle 14 de `CLAUDE.md`) — sinon toute
auto-documentation d'un comptage se compte elle-même. Conséquence pratique :
le compte sur ce fichier vaut toujours (points réellement en attente) + 1
(cette définition) — décalage constant, voir « 0b ».

- `[MESURÉ-AGENT]` — mesuré par l'agent sur ce poste (ou via un outil réseau
  qu'il pilote directement), rejouable.
- `[MESURÉ-PILOTE]` — mesuré par le pilote sur le téléphone ou les lunettes,
  recollé ici. Authentique, NON rejouable par l'agent, périmable, à redater.
- `[PILOTE-DÉCLARÉ]` — affirmé par le pilote, pas une mesure ; hypothèse tant
  que rien ne l'a recoupé.
- `[EXTERNE : <source nommée>]` — documentation ou publication tierce, avec
  le nom de la source et si possible l'URL.

Nuance : une requête HTTP non authentifiée exécutée par l'agent est
`[MESURÉ-AGENT]` (l'acte est rejouable) ; le contenu de la page lue reste
`[EXTERNE : <site>]`. Les deux étiquettes apparaissent alors ensemble.

## 0b. Ce que garantit le comptage de l'étiquette d'attente — et ce qu'il ne garantit pas

Invariant (livrable 2c), à relire avant tout comptage cité dans un rapport :
`CLAUDE.md` = **0** toujours ; `docs/glass-hud-facts.md` = (points
réellement en attente) **+ 1** (la définition, §0) ; `docs/glass-hud-
evidence.md` = exactement (points réellement en attente), sans décalage.

**Ce que ce comptage ne peut PAS détecter** : il voit une étiquette présente
là où elle ne devrait pas être (bruit), mais il est structurellement aveugle
à une affirmation non sourcée qui n'a JAMAIS été marquée — rien ne distingue
« ce fait est solide » de « personne n'a pensé à vérifier s'il l'était ». Un
comptage qui tombe juste ne prouve donc jamais que tout est sourcé,
seulement qu'aucun point déjà identifié n'a perdu son marqueur. La sourcing
réelle reste une discipline de rédaction, pas quelque chose que ce grep peut
vérifier à la place de qui écrit.

## 1. Décisions initiales (datées, numérotées, avec motif)

- **D001** (2026-08-15) — Le dépôt est public dès le premier commit.
  Motif : état déjà constaté (`docs/glass-hud-evidence.md`, livrable 1 §1),
  pas une décision à prendre — à intégrer dans toute règle de confidentialité.
- **D002** (2026-08-15) — La chaîne d'outils Android est spécifiée et
  installée dans `workstation-config`, jamais dans `glass-hud`.
  Motif : redéployabilité du poste par un run reproductible ; `glass-hud`
  reste un dépôt applicatif pur.
- **D003** (2026-08-15) — Périmètre MVP : heure, notifications, météo
  courante, cap/waypoint, plus un menu d'activation/désactivation de chacun.
  Motif : périmètre fourni par le pilote, consigné comme point de départ, pas
  encore challengé faute de matériel.
  **À RÉEXAMINER (livrable 3b)** au vu de O7 — DeX affiche déjà les
  notifications nativement. Non modifiée ici, voir point ouvert en §3 ;
  recherche des renvois à D003 dans le dépôt : `docs/glass-hud-evidence.md`,
  livrable 3c.
- **D004** (2026-08-15) — La clé d'API météo reste hors du dépôt.
  Motif : conséquence de D001 — une clé committée dans un historique public
  reste exposée même après suppression ultérieure du fichier.
- **D005** (2026-08-16) — Cible d'affichage : 1920×1080, ratio 16:9.
  Motif : DeX expose cette résolution (O8, `[MESURÉ-PILOTE]`,
  `docs/glass-hud-evidence.md` livrable 3b) ; les modes 21:9 et 32:9 des
  lunettes ne sont pas exploitables en DeX. Réserve de datation : voir
  `docs/glass-hud-evidence.md`, livrable 3b, en tête des observations.
- **D006** (2026-08-16) — Aucun SDK XREAL n'est utilisé.
  Motif : conséquence de P3 (§5 ci-dessous), établie par O2 + la lecture
  NRSDK/XREAL SDK du livrable 1 (voir P3 pour le détail de ce qui l'établit
  et de ce qui la rendrait fausse).

## 2. Décisions candidates — non arrêtées

- Mécanisme de persistance des préférences d'affichage (`SharedPreferences`,
  `DataStore`, autre).
- Comportement du cap à l'arrêt (rien afficher, dernière valeur, ou
  indicateur explicite de non-validité — cf. P7).
- Publication sur le Play Store — subordonnée à la levée de `@VERIF` sur P6.

## 3. Points ouverts

(Un point résolu n'apparaît plus ici — l'historique de sa résolution vit
dans `docs/glass-hud-evidence.md`, pas dans la liste active.)

- Débogage `adb` sans fil pendant que l'USB-C est occupé par les lunettes ;
  piste à explorer : `adb` sur Wi-Fi plutôt que sur USB. **Ordre de livrables
  (livrable 3b)** : cette mesure (M4 de `docs/procedures/03-mesures-
  materiel.md`) est bloquée tant que l'outillage Android n'est pas installé
  par `workstation-config` — l'outillage passe avant M4, pas l'inverse.
- Fournisseur météo et mécanisme de stockage local de la clé (D004 dit
  « hors du dépôt », pas « où »).
- Sous-point `@VERIF` de P6 (déclaration restreinte Play Store, en attente —
  non confirmée), à retraiter si et quand la publication redevient
  d'actualité.
- Sous-point `@VERIF` de P2 (statut réel de Nebula sur la série One/X1).
  Corroboré par une déclaration du pilote (O3, `[PILOTE-DÉCLARÉ]`,
  `docs/glass-hud-evidence.md` livrable 3b) sans que ça referme le
  sous-point : une déclaration n'est pas une source lue.
- `.claude/agent-memory/` est documenté comme destiné à être committé (source
  déjà citée : `docs/glass-hud-evidence.md`, livrable 2b §4). Ce répertoire
  n'existe pas encore. Sur un dépôt public, dans un projet dont l'application
  écoutera toutes les notifications du téléphone, une mémoire d'agent
  committée devient une surface de fuite potentielle — non tranché ici,
  simplement constaté pour quand ce répertoire apparaîtra.
- **(livrable 3b)** DeX affiche déjà les notifications nativement, en bulle
  (O7). Le périmètre MVP (D003) prévoit un affichage des notifications dans
  le HUD lui-même. Deux sous-questions distinctes, non tranchées ici : que
  doit apporter le HUD que la bulle native n'apporte pas ? et la bulle
  native s'affichera-t-elle par-dessus le HUD sans que l'application puisse
  la contrôler ?
- **(livrable 3b)** Lancement de l'application dans la session DeX au
  branchement : manuel ou automatique ? Aucune observation ne le renseigne.
- **(livrable 3b)** Portée de l'indépendance DeX/téléphone (O4 : ce sont deux
  environnements indépendants, pas un miroir) pour un service qui tournerait
  en arrière-plan : non renseignée par les observations disponibles.
- **(livrable 3b)** O9 établit que la session DeX et l'application en cours
  survivent au verrouillage ou à la mise en veille du téléphone. Ce que
  devient un service en arrière-plan sur une longue durée (restrictions de
  batterie, mise en veille du processus par le système) n'est PAS établi par
  O9 et ne doit pas en être déduit.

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

Conséquence : l'agent ne peut jamais valider la troisième catégorie, et ne
peut valider la deuxième qu'à la condition que le pilote recolle des sorties
`[MESURÉ-PILOTE]`. Ne pas prétendre avoir vérifié ce qui exige le port réel.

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

## 6. Spécification de ce qu'il faudra installer dans `workstation-config`

Rien de ce qui suit n'a été installé ici — liste à transmettre à un livrable
ultérieur DANS `workstation-config`.

- Un JDK complet (le poste n'a qu'un JRE headless — cf.
  `docs/glass-hud-evidence.md`, livrable 1 §2). Version exacte à déterminer
  par la documentation Android Gradle Plugin au moment de l'implémentation.
- Android SDK Platform Tools (`adb`, `fastboot`) et SDK Manager
  (`sdkmanager`, `avdmanager`).
- Gradle, ou le wrapper `gradlew` du projet une fois généré — à privilégier,
  motif : indépendant d'une version de Gradle installée globalement.
- Un IDE, ou a minima `kotlinc` si la chaîne choisie se passe d'IDE
  graphique.
- Option ouverte, non tranchée : conteneuriser la chaîne de build via
  `podman` (déjà présent sur ce poste) plutôt que tout installer nativement.

Aucune version chiffrée n'est proposée ici : ce serait poser un chiffre sans
source lue.

## Historique des révisions

Journal complet, un paragraphe par livrable, daté : `docs/glass-hud-
evidence.md` (rapatrié depuis ce fichier au livrable 3c, pour la même
raison que le reste — c'est de l'historique, pas une synthèse à relire
chaque tour). Dernière entrée : livrable 3c, plafond de lignes posé sur ce
fichier et sur `CLAUDE.md` (voir `CLAUDE.md` règle 15), rapatriement de la
preuve et de l'historique détaillés, fermeture du sous-point réglage-bouton
de P1.
