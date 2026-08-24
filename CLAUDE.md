# glass-hud — règles de travail

Projet personnel, premier développement Android. HUD affiché sur des lunettes
XREAL One Pro branchées en USB-C à un téléphone Android. Dépôt public dès le
premier commit.

Les faits et leurs sources vivent dans `docs/glass-hud-facts.md` ; le détail
des preuves dans `docs/glass-hud-evidence.md`. Ce fichier-ci ne contient ni
l'un ni l'autre (règle 11), ni l'étiquette d'attente qu'ils définissent
(règles 12/14) — zéro attendu au `grep` ici.

## 1. Sourcing obligatoire, contradiction attendue

Aucune affirmation technique ne s'écrit sans avoir été lue dans un artefact ;
à défaut, elle porte l'étiquette d'attente (`docs/glass-hud-facts.md`).
Mémoire et plausibilité ne sont pas des sources — y compris contre le
pilote : contredire une prémisse fausse avec la sortie qui l'établit.

**Motif** : le sujet touche des données personnelles et du matériel neuf ;
une hypothèse plausible mais fausse, non marquée, se fige en fait et finit
par guider une décision de confidentialité sur du vent.

## 2. Publication (push)

Jamais de `git push` sans demande explicite dans le tour en cours. Un travail
qui « semble abouti » n'est pas une demande.

**Motif** : dépôt public dès le premier commit ; le push est le seul acte non
trivialement réversible une fois qu'un tiers a pu le voir.

## 3. Échec d'authentification : arrêt et rapport

Arrêt immédiat et rapport, jamais de réparation de sa propre initiative
(jeton, remote, `credential.helper`). Piège connu : contre GitHub, `ssh -T`
peut renvoyer un code non nul même quand l'authentification réussit —
conclure sur le message, jamais le seul code ; rapporter les deux.

**Motif** : la configuration d'accès appartient au pilote seul ; la
contourner masque un problème qu'il doit trancher.

## 4. Contrôle de confidentialité avant tout push — fichiers ET messages

Vérifier le contenu de ce qui part ET le texte des messages de commit.

**Motif** : un `grep` sur l'arborescence ne voit jamais l'historique — un message de commit peut fuiter une donnée sans qu'aucun fichier suivi n'en porte trace.

## 5. Frontière données personnelles — règle stricte, plus dure qu'un `.gitignore`

Le dépôt est public ; l'application écoutera les notifications du téléphone.
Aucune sortie d'inspection d'appareil (trace, capture, vidage) n'est JAMAIS
écrite dans l'arborescence, pas même dans un chemin ignoré — exclusivement
dans un répertoire frère hors de tout dépôt git (proposition :
`../glass-hud-device-dumps/`, à confirmer).

**Motif** : un fichier ignoré reste physiquement sur le disque — `git add
-f` ou un copier-coller le fait entrer dans l'historique public, où il reste
même après suppression. Le `.gitignore` protège de l'inattention, pas du
geste délibéré ; seule l'absence physique est une garantie — ceinture et
bretelles.

## 6. Frontière inter-dépôts

L'outillage du poste (JDK, SDK Android, Gradle…) est spécifié et installé
dans `workstation-config`, jamais dans `glass-hud`.

**Motif** : `workstation-config` porte la redéployabilité du poste ; en
disperser l'outillage romprait le caractère purement applicatif de
`glass-hud`.

## 7. Résolution avant édition

Avant d'écrire quoi que ce soit, constater ce que l'outil, le système ou le
SDK font déjà par défaut plutôt que de le supposer.

**Motif** : dupliquer par-dessus un comportement déjà natif crée deux
exemplaires qui peuvent diverger silencieusement — risque resté théorique à
ce jour (`docs/glass-hud-evidence.md`, livrable 1), à vérifier avant tout
livrable installant effectivement de l'outillage.

## 8. Les gardes se démontrent dans les deux sens

Une garde n'est prouvée que si elle a été vue réussissant sur un cas correct
ET échouant sur un cas construit pour la faire échouer.

**Motif** : une garde jamais vue en échec peut ne rien tester ; seul un échec forcé le prouve.

## 9. Rapport de toute action privilégiée

Toute commande exécutée avec élévation de privilège s'inscrit dans un tableau dédié (`docs/glass-hud-evidence.md`), avec le résultat d'une tentative équivalente sans privilège en regard.

**Motif** : `sudo` est sans mot de passe ici ; rien n'avertit qu'une commande
s'élève, et sans rapport systématique l'élévation passe inaperçue.

## 10. Couverture rapportée honnêtement

Chaque livrable énumère les branches/scénarios exercés ET ceux qui ne l'ont
pas été.

**Motif** : une couverture qui ne s'énonce que par ses succès se lit comme
totale ; taire ce qui n'a pas été testé affirme, parfois faussement, que
tout l'a été.

## 11. Ce qui a le droit de vivre dans ce fichier

Uniquement des règles applicables à tout livrable futur, chacune avec son
motif. Aucune preuve, mesure, trace datée, tableau de livrable ou exemple
illustratif long — ça va dans `docs/glass-hud-evidence.md`.

**Motif** : ce fichier est relu à chaque prompt, sur toute la durée du
projet ; son coût se paie à chaque tour, alors qu'un fichier de preuves
n'est consulté qu'au besoin.

## 12. L'étiquette d'attente ne se paraphrase jamais

Là où une affirmation est marquée comme non encore confirmée, l'étiquette
définie dans `docs/glass-hud-facts.md` apparaît telle quelle ; une périphrase
peut l'accompagner, jamais la remplacer.

**Motif** : c'est le seul contrôle automatisable sur les affirmations non
sourcées ; sa valeur tient à sa littéralité — une reformulation, même
fidèle, sort silencieusement de la recherche, sans jamais échouer.

## 13. Sortie brute rédigée = rédaction rejouable

Une sortie recopiée dans un fichier suivi et identifiante est rédigée
avant écriture, remplaçant dérivé de l'environnement, jamais en clair.
**Outillée (livrable 21)** : le grep de contrôle se rejoue en fin de tout
livrable écrivant une sortie brute, pas seulement avant un commit.

**Motif** : un remplaçant en clair casse la commande rejouée — sans
outillage, cette règle a laissé passer dix occurrences (livrables 4, 19)
jusqu'au pré-commit suivant.

## 14. Parler de l'étiquette n'est pas la marquer

Un document qui cite l'étiquette d'attente pour en parler — pas pour marquer
un point réellement en attente — ne l'écrit jamais littéralement.

**Motif** : sinon le bruit croît à chaque livrable qui documente son propre
comptage, et ce comptage cesse de mesurer ce qu'il prétend mesurer.

## 15. Plafond de lignes sur les documents relus à chaque tour

`CLAUDE.md` ≤ 165 (**ÉTAIT** 150, **[RÉVISÉE le 2026-08-20]**),
`docs/glass-hud-facts.md` ≤ 250 (**ÉTAIT** 200, **[RÉVISÉE le
2026-08-19]**) : au-delà, rapatrier AVANT d'ajouter — vers `docs/glass-
hud-evidence.md` (preuves) ou `docs/glass-hud-decisions.md` (une décision
arrêtée). Ni l'un ni l'autre n'est plafonné : consultés au besoin, pas
relus à chaque tour. Chaque livrable rapporte le total des documents
plafonnés.

**Motif** : coût invisible ajout par ajout (trois dérives rattrapées après
coup). **Révision facts.md** : 200 datait de trois décisions, dix
aujourd'hui. **Révision CLAUDE.md** : le nombre de règles n'a PAS grossi
depuis la pose du plafond (15 alors, 15 aujourd'hui, vérifié — pas douze
comme d'abord avancé, `docs/glass-hud-evidence.md` livrable 24) ; ce qui
grossit est le texte `ÉTAIT`/`[RÉVISÉE]` accumulé dans des règles
existantes — trois livrables consécutifs saturés sans marge, pas une
hypothèse.
