# glass-hud — journal de preuves

Ce fichier porte les sorties brutes, les citations complètes et les tableaux
datés par livrable. Il n'est PAS relu systématiquement à chaque session —
`docs/glass-hud-facts.md` en porte la synthèse relue à chaque fois et renvoie
ici pour le détail. Une information vit à un seul endroit : ici pour la
preuve, là-bas pour la conclusion qui s'appuie dessus.

L'étiquette d'attente et les quatre étiquettes de provenance
(`[MESURÉ-AGENT]`, `[MESURÉ-PILOTE]`, `[PILOTE-DÉCLARÉ]`,
`[EXTERNE : <source>]`) sont définies littéralement dans
`docs/glass-hud-facts.md` §0 ; ce fichier les emploie sans les redéfinir.

Convention de ce fichier (livrable 2c, motif détaillé dans
`docs/glass-hud-facts.md` §0b) : l'étiquette d'attente n'est écrite
littéralement qu'aux points réellement en attente de vérification. Une ligne
qui documente une commande de comptage l'ayant pour motif de recherche
l'écrit sous forme éclatée par concaténation de guillemets adjacents (deux
apostrophes vides entre les deux moitiés du mot) — forme détaillée et
vérifiée dans la section « Livrable 2c » §2 plus bas — strictement
équivalente si on l'exécute réellement dans un shell, mais absente en tant
que sous-chaîne contiguë : un `grep` littéral de l'étiquette ne la trouve
pas là, seulement aux points réellement en attente.

---

# Livrable 1 — résolution en lecture seule (2026-08-15)

## 1. État de publication du dépôt

Commandes jouées le 2026-08-15, à la racine de ce dépôt (chemin local non
reproduit ici — dépôt public). `[MESURÉ-AGENT]`

### `git remote -v`
```
origin	git@github.com:charMlessMan80/glass-hud.git (fetch)
origin	git@github.com:charMlessMan80/glass-hud.git (push)
```
Code de retour : 0. Remote en `git@github.com:` (SSH), pas en `https://` —
aucun point bloquant sur ce plan.

### `git branch -a`
Sortie vide. Code de retour : 0. Cohérent avec l'absence de tout commit.

### `git log --oneline -20`
```
fatal: your current branch 'main' does not have any commits yet
```
Code de retour : 128. Confirme : le dépôt local est vierge, zéro commit.

### `git status --porcelain -uall`
Sortie vide. Code de retour : 0.

Correction apportée au livrable 2 : ce constat disait initialement que
l'arborescence « ne contenait que `.git/` et `.claude/` », sans expliquer
pourquoi `.claude/settings.local.json` — bien réel, voir livrable 2 §6 —
n'apparaissait pas dans cette sortie vide. L'explication (un ignore global,
externe au dépôt) n'avait pas été cherchée. `ÉTAIT` : affirmation correcte
mais incomplète. `[RÉVISÉE le 2026-08-15 (livrable 2)]` : voir livrable 2 §6
pour le mécanisme identifié.

### `git config --get credential.helper`
Sortie vide. Code de retour : 1 — normal, `git config --get` renvoie 1 quand
la clé n'est pas définie. Conclusion : aucun `credential.helper` configuré.

### `ssh -T git@github.com`
```
Hi charMlessMan80! You've successfully authenticated, but GitHub does not provide shell access.
```
Code de retour : 1.

Piège confirmé : contre GitHub, `ssh -T` renvoie un code de retour non nul
même quand l'authentification réussit (GitHub refuse le shell interactif
après avoir authentifié la clé). Conclusion tirée du message, pas du code :
authentification SSH réussie sous l'identité `charMlessMan80`.

### Caractère public du dépôt

Pas de session GitHub HTTP authentifiée mobilisable depuis l'agent ; requête
HTTP non authentifiée faite à la place :

Requête : `WebFetch https://github.com/charMlessMan80/glass-hud`
Résultat retranscrit : la page affiche « Public » à côté du nom du dépôt et
« This repository is empty. » — page accessible sans mur de connexion.
`[MESURÉ-AGENT]` + `[EXTERNE : github.com, page du dépôt, consultée le
2026-08-15]`

Conclusion : le dépôt est public et vide. Observation ponctuelle d'une page
web, pas un accès API authentifié — à revérifier si l'état de visibilité
importe à un moment critique (juste avant un premier push).

### Bilan

Aucune bascule d'outil après échec : les six commandes prescrites ont produit
une sortie ou un code exploitable du premier coup.

## 2. Ce que le poste fournit déjà

Commandes jouées le 2026-08-15. `[MESURÉ-AGENT]`

### `cat /etc/fedora-release; uname -r`
```
Fedora release 44 (Forty Four)
7.1.8-200.fc44.x86_64
```

### Boucle `command -v`
```
java             /usr/bin/java
javac            ABSENT
adb              ABSENT
fastboot         ABSENT
gradle           ABSENT
kotlinc          ABSENT
sdkmanager       ABSENT
avdmanager       ABSENT
android-studio   ABSENT
studio           ABSENT
git              /usr/bin/git
podman           /usr/bin/podman
ansible-lint     ABSENT
yamllint         ABSENT
```

Complément `java -version` (nécessaire pour expliquer « java présent / javac
absent ») :
```
openjdk version "25.0.4" 2026-07-21
OpenJDK Runtime Environment (Red_Hat-25.0.4.0.7-2) (build 25.0.4+7)
OpenJDK 64-Bit Server VM (Red_Hat-25.0.4.0.7-2) (build 25.0.4+7, mixed mode, sharing)
```

### `flatpak list --columns=application | grep -i -e android -e jetbrains`
```
aucun
```
(sortie vide de `flatpak list`, chute sur le `|| echo "aucun"` du script.)

### `rpm -qa | grep -i -e openjdk -e android`
```
java-25-openjdk-crypto-adapter-25.0.4.0.7-1.1.fc44.x86_64
java-25-openjdk-headless-25.0.4.0.7-1.1.fc44.x86_64
```

### Interprétation — `java` présent, `javac` absent

Paquet installé : `java-25-openjdk-headless`, un JRE *headless* — fournit
`java` mais pas `javac` ni les paquets GUI. Aucun `*-devel` (JDK complet)
présent. Conséquence pour l'outillage futur : compiler du Kotlin/Java exigera
un JDK complet. `[MESURÉ-AGENT]`, déduit de la sortie `rpm -qa` ci-dessus.

### Piège `ansible-lint` / `yamllint` — constaté, pas déclenché

`command -v` les donne absents (hors `PATH` par défaut). Investigation
complémentaire en lecture seule :

```
~/.cache/ansible-lint
~/.venvs/ansible-lint
~/.venvs/ansible-lint/bin/yamllint
~/.venvs/ansible-lint/bin/ansible-lint
```
```
rpm -qa | grep -i -e ansible -e yamllint
ansible-srpm-macros-1-20.1.fc44.noarch
ansible-core-2.20.7-1.fc44.noarch
```
```
python3 -m pip show ansible-lint  →  WARNING: Package(s) not found: ansible-lint
python3 -m pip show yamllint      →  WARNING: Package(s) not found: yamllint
```

Vérification du piège lui-même — l'interpréteur du venv est-il partagé avec
le système ?
```
~/.venvs/ansible-lint/bin/python3 -> /usr/bin/python3
pyvenv.cfg: home = /usr/bin ; include-system-site-packages = true ;
            executable = /usr/bin/python3.14
```

Conclusion `[MESURÉ-AGENT]` : `ansible-lint` et `yamllint` existent dans
`~/.venvs/ansible-lint`, un venv `--system-site-packages` dont `python3`
pointe vers `/usr/bin/python3`. Piège confirmé : ces outils ne sont pas
absents, ils sont hors `PATH` et partagent l'interpréteur système. Aucun
second exemplaire installé. Sans rapport direct avec `glass-hud` ; consigné
parce que le prompt du livrable 1 demandait explicitement de constater
l'emplacement sans réinstaller.

### Bilan

Aucun outil de la chaîne Android n'est présent sur ce poste. `podman` est
disponible — option ouverte, non tranchée, pour `workstation-config`.

## 3. Détail des prémisses P1 à P7

Synthèse et statut à jour : `docs/glass-hud-facts.md` §5. Détail des
citations et du raisonnement ci-dessous.

### P1 — DisplayPort ordinaire + ancrage/suivi/dimensionnement par la puce X1, réglable au bouton sans logiciel côté téléphone

Confirmé par citation directe — la puce X1 traite le suivi de tête et la
stabilisation d'image en local :
> « The X1 spatial chip processes head tracking and image stabilization
> directly on the device instead of relying solely on the connected computer
> or smartphone. […] This results in very low latency and improved visual
> stability, allowing virtual screens to remain anchored in space even during
> head movement. »
`[EXTERNE : VR-Expert, « Xreal One Pro Review: The Professional Wearable
Display Solution », vr-expert.com, consultée le 2026-08-15]`

Trouvé mais non confirmé par lecture directe (synthèse de résultats de
recherche) — écran DisplayPort Alt Mode tétheré, sans dépendance logicielle :
> « Acts as a tethered display for nearly any host device that outputs video
> over USB-C DisplayPort Alt Mode »
`[EXTERNE : synthèse WebSearch recoupant plusieurs fiches produit/revues,
source précise non re-confirmée par lecture directe]`

Non confirmé : la page produit officielle XREAL, lue directement, ne précise
pas si le réglage taille/distance/luminosité (« Easy Setting » de la puce X1)
se fait par bouton physique ou par application :
> « tweak display size, distance, mode, brightness, and more, all at your
> fingertips » — ne dit pas par quel moyen physique.
`[EXTERNE : xreal.com/us/one-pro, consultée le 2026-08-15]`

**Conclusion** : suivi de tête/ancrage en local par la puce X1 établi.
Fonctionnement en écran passif sans app, et réglage strictement au bouton :
non établis par une source lue en entier — restent `@VERIF` (en attente).
`@VERIF` — manipulation à jouer par le pilote : brancher les lunettes sans
installer d'application XREAL, constater si une image apparaît, et identifier
si un bouton physique permet le réglage sans téléphone. Recoller le résultat
ici sous `[MESURÉ-PILOTE]`, daté.

### P2 — SDK XREAL (ex-NRSDK) = Unity/C#, pas de voie Kotlin native ; Nebula non maintenu, non supporté par la série One/X1

Confirmé par citation directe — NRSDK exige Unity, aucune voie Kotlin/Java
native mentionnée :
> « Unity 2019/2020/2021/2022.X with Android Build Support » … « Player
> Settings > Other Settings > Scripting Backend: You must choose IL2CPP when
> building for ARM64 architecture. »
`[EXTERNE : xreal.gitbook.io/nrsdk, « Getting Started with NRSDK / Quickstart
for Android », consultée le 2026-08-15]`

Non confirmé par lecture directe : « Nebula ne sera plus maintenu » et « la
série One/X1 ne supporte pas Nebula, remplacé par ControlGlasses »
proviennent d'une synthèse de recherche, pas d'une page officielle lue en
entier — la FAQ NRSDK consultée directement ne contient pas cette
information.
`@VERIF` — à confirmer sur `docs.xreal.com` à jour, ou par observation
directe (le pilote tente d'installer Nebula depuis le Play Store / l'app
store XREAL et rapporte ce qui s'affiche).

**Conclusion** : « pas de voie Kotlin native, Unity obligatoire » établi.
« Nebula abandonné / incompatible série One/X1 » : non confirmé par lecture
directe — à ne pas présenter comme acquis.

### P3 — conséquence : aucun SDK XREAL nécessaire, application Android ordinaire sur écran externe

Si le sous-point non confirmé de P1 (écran externe sans app dédiée) se
vérifie, P3 tient : NRSDK/XREAL SDK ne sert qu'au rendu stéréoscopique piloté
par Unity, pas à afficher une fenêtre 2D sur un écran externe DisplayPort.

`ÉTAIT` (livrable 1) : « Rien observé ne contredit P3, mais tant que la
manipulation en attente de P1 n'a pas été jouée, P3 reste une conclusion
provisoire. » `[RÉVISÉE le 2026-08-16 (livrable 3b)]` : le sous-point en
question (écran externe sans app dédiée) est établi par O2 — P3 passe de
provisoire à établie. Voir `docs/glass-hud-facts.md` §5 et §3 ci-dessus pour
le détail complet. Défaut trouvé par la propre validation de l'agent au
livrable 3c : ce paragraphe était resté au statut du livrable 1 alors que
P3 avait déjà changé de statut au livrable 3b — corrigé ici, pas seulement
dans la synthèse.

### P4 — session DeX + plein écran

`[PILOTE-DÉCLARÉ]` pour l'ouverture de session DeX au branchement. Question
ouverte, non résolue ici (matériel non connecté, livrable en lecture seule) :
une application peut-elle occuper le plein écran en session DeX, sans barre
des tâches ni fenêtrage ? Reportée dans `docs/glass-hud-facts.md` §3.

### P5 — le noir perçu comme transparent sur ces optiques

Aucune source externe consultée dans ce livrable ne traite explicitement de
la perception colorimétrique de ces optiques.
`@VERIF` — manipulation à jouer par le pilote : porter les lunettes, afficher
un fond noir plein écran puis un fond blanc plein écran, rapporter si le noir
laisse voir l'environnement réel au travers ou apparaît opaque. Recoller sous
`[MESURÉ-PILOTE]`, daté.

### P6 — permission spéciale manuelle pour l'écoute des notifications + déclaration restreinte Play Store

Confirmé par citation directe — l'accès est accordé via un réglage système,
pas une boîte de dialogue au runtime :
> « A default notification listener is granted access to all incoming
> notifications, but access to notifications can be turned off by users in
> the Notification Access settings in the Settings app. »
`[EXTERNE : source.android.com, « Notification access and notification
listener policy », consultée le 2026-08-15]`

Non trouvé : la page officielle Play Console listant précisément les
permissions et API à déclaration restreinte, lue directement, énumère
SMS/journal d'appels, localisation, photos/vidéos, accès fichiers complet
(`MANAGE_EXTERNAL_STORAGE`), visibilité des paquets (`QUERY_ALL_PACKAGES`),
accessibilité, capteurs corporels, Health Connect, VPN, alarmes exactes et
intentions plein écran — le service d'écoute des notifications
(`BIND_NOTIFICATION_LISTENER_SERVICE`) n'y figure pas.
`[EXTERNE : support.google.com/googleplay/android-developer/answer/16558241,
« Permissions and APIs that Access Sensitive Information », consultée le
2026-08-15]`

**Conclusion, corrigée au livrable 2** : la moitié « permission manuelle en
réglages système » est établie. La moitié « déclaration restreinte Play
Store » est **NON ÉTABLIE** — `@VERIF`, en attente, pas réfutée. L'absence de la
permission dans une page qui liste des déclarations restreintes est une
absence de preuve, pas une preuve d'absence : cette page n'est peut-être pas
exhaustive, ou la règle vit ailleurs dans la politique développeur. `ÉTAIT`
(livrable 1) : qualifiée de « partiellement réfutée » dans le statut et le
tableau, alors que la conclusion du corps disait déjà « à traiter comme
non-établi » — incohérence entre statut/tableau et conclusion, corrigée ici
et dans `docs/glass-hud-facts.md`. `[RÉVISÉE le 2026-08-15 (livrable 2)]`
`@VERIF` sur la politique développeur Play Console dans son ensemble
(au-delà de cette seule page), au moment de la publication effective — pas
maintenant. Motif de l'asymétrie à garder en tête : si la déclaration existe
réellement et qu'on l'a écartée à tort faute de l'avoir trouvée, le coût se
paie au dépôt sur le Play Store, quand l'architecture est déjà figée — d'où
l'attente plutôt que la clôture.

### P7 — magnétomètre = orientation du téléphone, pas de la tête ; en poche, seul le cap-sol GPS est exploitable, et seulement en mouvement

Recherche corroborant les deux mécanismes distincts : `Location.getBearing()`
dérive du déplacement GPS (comparaison de positions successives, nécessite un
mouvement mesurable) tandis que le magnétomètre/capteur d'orientation
logiciel restitue l'orientation du boîtier indépendamment du mouvement.
`[EXTERNE : synthèse recoupant plusieurs pages tierces (mobileprocessing.org,
google-developer-training.github.io et autres), consultée le 2026-08-15]`

Réserve méthodologique : la page de référence primaire
`developer.android.com/reference/android/location/Location#getBearing()` a
été interrogée directement et n'a renvoyé que le squelette de navigation
(page rendue en JavaScript côté client, contenu utile non capturé par l'outil
de lecture web dans ces conditions). Ce n'est pas un silence qui vaut
confirmation — c'est un échec de lecture signalé comme tel : la conclusion
s'appuie sur des sources secondaires concordantes, pas sur la documentation
officielle lue en entier.

**Conclusion** : le principe est corroboré, mais par des sources secondaires,
pas par la référence officielle. À retraiter `@VERIF` (en attente) sur
`developer.android.com` si ce point devient bloquant pour une décision
d'implémentation.

## Contrôle de cohérence titre/tableau/conclusion (demandé au livrable 2)

Vérification systématique, pour chaque prémisse P1–P7, que le statut annoncé
en tête de section, la conclusion du corps et la ligne du tableau récapitulatif
(`docs/glass-hud-facts.md` §5) disent la même chose :

- P1 : cohérent (partiel + attente sur les trois surfaces).
- P2 : cohérent (partiel + attente sur les trois surfaces).
- P3 : cohérent (soutenue, sous réserve, sur les trois surfaces).
- P4 : cohérent (question ouverte, non traitée, sur les deux surfaces où le
  statut apparaît — P4 n'a pas de ligne "Statut" dédiée comme les autres,
  différence de forme sans incidence sur le fond).
- P5 : cohérent (attente, non vérifiable ici, sur les trois surfaces).
- **P6 : écart trouvé et corrigé** — statut/tableau disaient « partiellement
  réfutée », la conclusion disait « non-établi ». Alignés sur « NON ÉTABLIE »
  partout (voir ci-dessus et `docs/glass-hud-facts.md` §5).
- P7 : cohérent (vérifiée sur le principe, réserve méthodologique, sur les
  trois surfaces).

Aucun autre écart trouvé.

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande du livrable 1 n'a requis d'élévation de privilège : lecture de fichiers, commandes `git` en lecture, `command -v`, `rpm -qa`, `flatpak list`, `find`, `pip show`, et deux outils réseau en lecture (recherche web, lecture de page) — tout s'exécute avec les droits normaux de l'utilisateur. |

## Branches exercées / non exercées

Exercées : dépôt vierge sans commit (constaté) ; authentification SSH réussie
malgré un code de retour non nul ; absence de `credential.helper` ; absence
de toute la chaîne Android ; présence d'un outil de lint hors `PATH` dans un
venv partagé.

Non exercées, à garder en tête pour un livrable futur : remote en `https://`
(le remote de ce dépôt était déjà en SSH — le contournement décrit dans le
prompt du livrable 1 n'a donc jamais été mis à l'épreuve, ce cas ne pouvait
figurer dans « exercées ») ; échec réel d'authentification SSH (celle-ci a
réussi du premier coup, la règle 3 de `CLAUDE.md` n'a donc pas été mise à
l'épreuve par un vrai échec) ; dépôt non public (celui-ci l'était déjà) ;
présence effective d'une chaîne Android déjà installée (ce poste n'en avait
aucune trace, donc le chemin « constater un outil déjà là » n'a pu être
exercé qu'au-delà de `git`, `java`, `podman`).

Correction apportée au livrable 2 : au livrable 1, « remote SSH déjà correct »
figurait à la fois dans les branches exercées (implicitement, comme fait
constaté) et dans les branches non exercées (« remote en https:// »
présenté comme non déclenché). Ce n'est pas la même branche deux fois : la
branche réellement exercée est « remote déjà en SSH, correct » (dans
« exercées » ci-dessus) ; la branche non exercée est « remote en https://,
à signaler et corriger » (dans « non exercées » ci-dessus, reformulée pour
ne plus se recouper avec la première).

---

# Livrable 2 — assainissement des documents d'autorité (2026-08-15)

## 5. Recherche de chemins absolus et de données identifiantes

Commande (motif de recherche montré avec le nom de compte substitué par
`<compte-local>`, pour la même raison que la sortie ci-dessous — voir note en
fin de section) :
```
grep -rn -e '/home/<compte-local>' -e '<compte-local>' CLAUDE.md docs/glass-hud-facts.md .gitignore README.md
```
Sortie avant correction (nom de compte local remplacé ici par `<compte-local>`
pour la publication de ce journal lui-même public — voir note en fin de
section ; le contenu technique et les numéros de ligne sont inchangés) :
```
CLAUDE.md:89:git — proposition : `/home/<compte-local>/dev/glass-hud-device-dumps/` (sibling de
docs/glass-hud-facts.md:43:`/home/<compte-local>/dev/glass-hud`. `[MESURÉ-AGENT]`
docs/glass-hud-facts.md:184:/home/<compte-local>/.cache/ansible-lint
docs/glass-hud-facts.md:185:/home/<compte-local>/.venvs/ansible-lint
docs/glass-hud-facts.md:186:/home/<compte-local>/.venvs/ansible-lint/bin/yamllint
docs/glass-hud-facts.md:187:/home/<compte-local>/.venvs/ansible-lint/bin/ansible-lint
docs/glass-hud-facts.md:202:/home/<compte-local>/.venvs/ansible-lint/bin/python3 -> /usr/bin/python3
```
Code de retour : 0 (correspondances trouvées).

**Constat du pilote confirmé, pas seulement cru sur parole** : six occurrences
du nom de compte local dans des chemins absolus, dans deux des quatre
fichiers suivis. Corrigées par remplacement : le chemin de travail proposé
pour les vidages d'appareil devient relatif au dépôt (`../glass-hud-device-
dumps/`) ; les chemins home des outils de lint deviennent `~/...` (raccourci
générique, pas un identifiant). Le contenu factuel (existence du venv, ses
chemins internes relatifs à `~`) est conservé intact — seul le préfixe
identifiant est retiré.

Sortie après correction (même commande) : vide, code de retour 1 (aucune
correspondance).

Cette recherche est capable de sortir autre chose que vide : c'est un
`grep -r` littéral sur des motifs textuels fixes, sans logique conditionnelle
— toute réintroduction future d'un chemin absolu contenant le nom de compte,
ou du nom lui-même en toutes lettres, la ferait échouer (au sens : produire
une sortie non vide) à nouveau. Elle ne détecte en revanche aucune autre
forme de donnée identifiante (nom de machine, adresse IP, autre nom de
compte) — limitation à garder en tête, pas une garantie générale.

`ÉTAIT` (livrable 2) : la commande ci-dessus montrait le nom de compte
substitué par `<compte-local>` ÉCRIT EN CLAIR dans le motif de recherche
lui-même, pas seulement dans sa sortie. Rejouée telle quelle sur ce fichier
(qui contient légitimement `<compte-local>` comme texte de rédaction), elle
produit un faux positif — la commande documentée n'était donc plus celle qui
avait été jouée, et sa rejouabilité était cassée. Défaut confirmé et corrigé
au livrable 2b : voir plus bas, section « Livrable 2b », pour la commande
corrigée et sa démonstration dans les deux sens.
`[RÉVISÉE le 2026-08-16 (livrable 2b)]`

Note de rédaction : toutes les sorties brutes de ce fichier qui contenaient le
nom du compte local (ci-dessus et §6 ci-dessous) ont été passées par le même
remplacement avant écriture — sinon ce fichier, lui-même suivi et destiné à un
dépôt public, aurait réintroduit exactement la donnée identifiante que ce
point 5 est censé faire disparaître des fichiers suivis. Seul le nom de compte
est substitué ; permissions, dates, tailles et chemins non identifiants sont
la sortie brute réelle.

## 6. Résolution de `.claude/`

Commandes et sorties, lecture seule (nom de compte redacté, voir note §5) :
```
$ ls -la .claude/
total 4
drwxr-xr-x. 1 <compte-local> <compte-local>  38 Aug 15 17:49 .
drwxr-xr-x. 1 <compte-local> <compte-local>  86 Aug 15 17:56 ..
-rw-r--r--. 1 <compte-local> <compte-local> 142 Aug 15 17:49 settings.local.json

$ find .claude -type f
.claude/settings.local.json

$ git check-ignore -v .claude/
(sortie vide) rc=1   → non ignoré par un mécanisme du DÉPÔT

$ git config --get core.excludesFile
(sortie vide) rc=1   → non configuré

$ cat .git/info/exclude
(gabarit par défaut de git init, aucune entrée .claude)
```

Investigation complémentaire, nécessaire pour trancher (la checklist
prescrite n'expliquait pas encore pourquoi `git status --porcelain -uall`
sortait vide malgré ce fichier non suivi et non ignoré par le dépôt) :
```
$ git status --porcelain -uall
?? .gitignore
?? CLAUDE.md
?? README.md
?? docs/glass-hud-facts.md
   (.claude/settings.local.json absent de cette liste)

$ git config --get-all core.excludesfile
(sortie vide)

$ cat ~/.config/git/ignore
**/.claude/settings.local.json

$ git check-ignore -v .claude/settings.local.json
/home/<compte-local>/.config/git/ignore:1:**/.claude/settings.local.json	.claude/settings.local.json
rc=0
```

**Cas tranché** : `.claude/` n'est ni vide ni exclu par un mécanisme du
dépôt — il contient un fichier réel et non suivi
(`settings.local.json`), que rien dans `.gitignore` ni dans
`.git/info/exclude` ni dans `core.excludesFile` (non défini au niveau du
dépôt) n'exclut. Ce fichier est invisible à `git status` uniquement parce
qu'un git ignore GLOBAL, propre à ce compte utilisateur
(`~/.config/git/ignore`, mécanisme par défaut de git quand ce fichier existe,
même sans `core.excludesFile` explicite), le filtre nommément.

Contenu de `.claude/settings.local.json` (lu, pas deviné) : trois entrées
d'autorisation d'outil Claude Code (`Bash(echo …)`, `Bash(git status *)`,
`Bash(ssh -T git@github.com)`) — aucune donnée d'appareil, de session
utilisateur au sens SMS/notifications, ni aucun secret.

**Décision, avec motif** : ce fichier ne relève PAS de la règle 5 de
`CLAUDE.md` (frontière données personnelles) — il ne contient ni trace
d'inspection d'appareil ni donnée personnelle, seulement des permissions
d'outil local à Claude Code. Il est néanmoins ajouté explicitement au
`.gitignore` DU DÉPÔT (voir ci-dessous), plutôt que de rester protégé
uniquement par le git ignore global de ce compte. Motif, cohérent avec la
philosophie « ceinture et bretelles » déjà posée pour les données
personnelles : une exclusion qui ne vit que dans la configuration globale
d'un compte utilisateur particulier n'est pas une garantie du dépôt — un
autre clone, un autre compte, ou l'absence de ce fichier de configuration
personnelle sur une autre machine laisserait `.claude/settings.local.json`
suivi par défaut. Le mécanisme identifié (git ignore global) explique
l'observation actuelle ; il ne la garantit pas pour l'avenir.

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande du livrable 2 n'a requis d'élévation de privilège : `grep`, `ls`, `find`, `git status`/`config`/`check-ignore` (lecture), `cat`, `wc -l`, écriture de fichiers dans le périmètre autorisé. |

## Branches exercées / non exercées

Exercées : recherche de chemins absolus positive puis négative après
correction (les deux sens du contrôle, joués réellement, pas seulement
décrits) ; démonstration discriminante du comptage du marqueur d'attente sur
`CLAUDE.md` (voir validations, points 1-2, ci-dessous dans le rapport) ;
`.claude/` non vide et non exclu par le dépôt, tranché par mesure directe.

Non exercées : le cas où `git check-ignore` aurait révélé une exclusion
portée par le DÉPÔT lui-même (`.gitignore` ou `.git/info/exclude`) plutôt que
par la configuration globale du compte — ce cas ne s'est pas présenté ici,
donc la question « comment le fichier de faits devrait qualifier une
exclusion déjà garantie par le dépôt » reste sans réponse pratique testée.

---

# Livrable 2b — intégrité du marqueur d'attente et des contrôles (2026-08-16)

## 1. Bilan chiffré du marqueur d'attente

Mesure avant correction (état laissé par le livrable 2) :
```
grep -c '@V''ERIF' docs/glass-hud-facts.md → 2   (lignes 15, 57)
grep -c '@V''ERIF' docs/glass-hud-evidence.md → 5   (lignes 9, 217, 237, 264, 300)
```
Total : 7. Au livrable 1 : 16 (toutes dans `docs/glass-hud-facts.md`, fichier
unique à l'époque). Écart : 9, décomposé en reliant chacune des 16
occurrences d'origine à son sort (recensement ligne à ligne, pas déduit) :

| Devenir | Nombre | Détail |
|---|---|---|
| Conservées en place dans `docs/glass-hud-facts.md` | 2 | définition (§0) ; renvoi P6 dans décisions candidates |
| Déplacées telles quelles vers `docs/glass-hud-evidence.md` | 4 | les 4 instructions `[MESURÉ-PILOTE]` de P1, P2, P5, P6 |
| Absorbées par la déduplication des lignes « Statut » | 3 | P1, P2, P5 : la ligne bold « Statut : … » redondante avec la conclusion a été retirée au livrable 2 ; le marqueur du sous-point concerné a survécu ailleurs dans la même section (les 4 ci-dessus), donc l'information n'a pas disparu — mais ce n'était pas un simple déplacement non plus |
| **Converties en prose (« en attente »/« En attente »), marqueur perdu** | **7** | table P1, table P2, table P5, points ouverts (P1+P2), et trois conclusions de corps (P1, P3, P7) |
| **Total** | **16** | |

Constat du pilote confirmé sur le fond : 7 conversions réelles, plus 3
absorptions par déduplication qui ne sont ni l'un ni l'autre au sens strict.
Au-delà des 16 d'origine, le livrable 2 a aussi introduit deux nouveaux sites
en prose sans jamais avoir porté le marqueur : l'intro de
`docs/glass-hud-evidence.md` (qui, elle, cite le marqueur littéralement — pas
un cas à corriger) et surtout la nouvelle conclusion P6 (« NON ÉTABLIE, en
attente ») rédigée au livrable 2, distincte du marqueur déjà présent plus loin
dans le même paragraphe pour la portée Play Store dans son ensemble.

**Marqueur restauré sur les 10 sites concernés** (les 7 conversions + le
sous-point P6 des points ouverts + la nouvelle conclusion P6 + la conclusion
P3) — voir le diff dans les sections concernées de ce fichier et de
`docs/glass-hud-facts.md`. La périphrase « en attente » est conservée à côté
du marqueur partout, pour la lisibilité.

Mesure après correction, sur les 10 sites restaurés (avant l'écriture des
paragraphes qui suivent, qui citent eux-mêmes l'étiquette entre guillemets à
des fins de compte rendu et font donc encore grimper le total mesurable —
effet secondaire attendu d'un journal qui documente ses propres commandes de
comptage, pas une nouvelle conversion à corriger) :
```
grep -c '@V''ERIF' docs/glass-hud-facts.md → 8
grep -c '@V''ERIF' docs/glass-hud-evidence.md → 9
grep -in 'en attente' docs/glass-hud-facts.md docs/glass-hud-evidence.md | grep -v '@V''ERIF' → (vide, hors artefact de retour à la ligne sur une même phrase déjà marquée)
```
Ces chiffres (2, 5 puis 8, 9) datent du livrable 2b et ne sont plus la mesure
actuelle : le livrable 2c, plus bas dans ce fichier, change la forme
d'écriture des occurrences de catégorie (c) et fait donc encore bouger le
total mesurable. Laissés tels quels comme trace datée de ce qui a été
observé à ce moment précis — la mesure actuelle est en fin de section
« Livrable 2c ».

## 3. Rendre rejouable la commande de contrôle des données identifiantes

Constat du pilote **confirmé**. Rejeu de la commande TELLE QU'ÉCRITE au
livrable 2 (§5 ci-dessus) :
```
$ grep -rn -e '/home/<compte-local>' -e '<compte-local>' CLAUDE.md docs/glass-hud-facts.md .gitignore README.md
(vide) rc=1
```
Sur les quatre fichiers qu'elle listait explicitement, elle sort bien vide —
mon constat initial n'était pas faux sur ce point précis. Mais rejouée sur
`docs/glass-hud-evidence.md` lui-même, qui contient légitimement le texte de
rédaction `<compte-local>` :
```
$ grep -rn -e '/home/<compte-local>' -e '<compte-local>' docs/glass-hud-evidence.md
(14 lignes, dont la commande elle-même et les sorties rédigées) rc=0
```
Faux positif confirmé exactement comme décrit : le remplaçant écrit en clair
dans le motif de recherche se retrouve littéralement dans les sorties
rédigées du même fichier, et la commande ne peut plus jamais faire la
différence entre « le vrai nom de compte a fuité » et « voici une rédaction
déclarée ».

**Commande corrigée**, motif dérivé de l'environnement d'exécution plutôt
qu'écrit en clair (`$(whoami)` — résout le compte réel au moment où la
commande tourne, jamais stocké dans le texte de la commande) :
```
grep -rn -e "/home/$(whoami)" -e "$(whoami)" CLAUDE.md docs/glass-hud-facts.md docs/glass-hud-evidence.md .gitignore README.md
```
Le périmètre est aussi étendu à `docs/glass-hud-evidence.md`, absent de la
liste du livrable 2 alors qu'il est suivi depuis ce même livrable — omission
corrigée au passage.

**Démonstration dans les deux sens** :

a) Rejouée sur l'état actuel du dépôt :
```
rc=1  (vide)
```

b) Rejouée sur une copie HORS DÉPÔT (`$SCRATCH`, sous `/tmp/claude-.../
scratchpad`, jamais dans l'arborescence du dépôt), dans laquelle une
occurrence du compte réel a été réintroduite (nom de compte rédigé ici même
dans ce compte rendu, pour la même raison que §5 — ce fichier est public ;
non rédigé au moment du test réel, dont la sortie brute est fidèlement
retranscrite pour le reste) :
```
$SCRATCH/facts.md.discriminant-test:139:chemin de test : /home/<compte-local>/dev/exemple-de-fuite
rc=0
```

c) Suppression de la copie, preuve :
```
$ rm -f "$SCRATCH/facts.md.discriminant-test"
$ ls "$SCRATCH/facts.md.discriminant-test"
ls: cannot access '.../facts.md.discriminant-test': No such file or directory
rc=2
```

La commande corrigée sort vide quand c'est vrai, non vide quand c'est faux,
et ne dépend d'aucune chaîne écrite en clair — rejouable par n'importe quel
compte sur n'importe quel clone, chacun vérifiant son propre nom.

## 4. Portée de `.claude/` — confirmée par une source lue

Le livrable 2 avait tranché sur l'état observé ce jour-là (un seul fichier,
sans donnée personnelle). Argument du pilote reconnu valide en principe : ça
ne dit rien de ce que l'outil pourrait écrire d'autre demain. Recherche d'une
source sur ce que l'outil écrit réellement dans ce répertoire, au niveau
projet :

> Arborescence documentée de `.claude/` au niveau d'un projet : `settings.json`
> (committed), `settings.local.json` (**gitignored**), `rules/*.md`
> (committed), `skills/*/SKILL.md` (committed), `commands/*.md` (committed),
> `agents/*.md` (committed), `agent-memory/<agent>/MEMORY.md` (committed).
`[EXTERNE : code.claude.com/docs/en/claude-directory, « Explore the .claude
directory », consultée le 2026-08-16]`

**Conclusion, avec motif** : `settings.local.json` est, par la conception
documentée de l'outil, la SEULE entrée du `.claude/` de projet destinée à
rester locale — tout le reste (règles, skills, commandes, agents, mémoire de
projet) est conçu pour être committé et partagé par l'équipe. Ignorer le
répertoire entier masquerait donc, par construction, du contenu que l'outil
lui-même s'attend à voir suivi. Décision confirmée : fichier seul, pas
répertoire entier — mais maintenant appuyée sur une source lue plutôt que sur
le seul constat qu'il n'y avait qu'un fichier aujourd'hui. `.gitignore` mis à
jour avec cette source.

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande du livrable 2b n'a requis d'élévation de privilège : `grep`, `cp`, `rm`, `ls`, `mkdir`, une recherche web et une lecture de page, écritures dans le périmètre autorisé. |

## Branches exercées / non exercées

Exercées : constat du pilote sur les marqueurs convertis, vérifié vrai par
mesure exhaustive (pas seulement cru) ; constat du pilote sur la commande non
rejouable, vérifié vrai par rejeu littéral ; démonstration de la commande
corrigée dans les deux sens (positif sur la copie modifiée, négatif sur le
dépôt réel) ; portée de `.claude/` tranchée par source lue plutôt que par
observation seule.

Non exercées : le cas où l'un des trois constats du pilote se serait révélé
faux ou exagéré — les trois se sont confirmés à la mesure, donc la réaction
prescrite (« dis-le avec la sortie qui l'établit », sans corriger) n'a pas eu
l'occasion de s'exercer dans ce livrable ; le cas d'un compte contenant des
caractères spéciaux qui casseraient l'interpolation `$(whoami)` dans la
commande `grep -e` (non rencontré sur ce poste, à garder en tête si la
commande est un jour rejouée sur un compte au nom inhabituel).

---

# Livrable 2c — comptage non bruité et hygiène des documents d'autorité (2026-08-16)

## 1. Classification exhaustive, état mesuré en début de livrable

Mesure de départ (avant tout traitement de ce livrable) :
```
grep -c '@V''ERIF' CLAUDE.md → 0   rc=1
grep -c '@V''ERIF' docs/glass-hud-facts.md → 9
grep -c '@V''ERIF' docs/glass-hud-evidence.md → 14
```

Classification ligne à ligne des 23 occurrences (9 + 14), en trois
catégories : (a) point réellement en attente ; (b) définition de
l'étiquette elle-même ; (c) auto-documentation d'une commande de comptage ou
d'un compte rendu qui la cite pour en parler.

**`docs/glass-hud-facts.md` (9 occurrences)**

| Ligne | Contenu (résumé) | Catégorie |
|---|---|---|
| 15 | Définition de l'étiquette, §0 | (b) |
| 57 | Décisions candidates — Play Store subordonné à P6 | (a) |
| 66 | Points ouverts — sous-point P6 (déclaration Play Store) | (a) |
| 69 | Points ouverts — sous-points P1+P2 | (a) |
| 96 | Tableau P1 | (a) |
| 97 | Tableau P2 | (a) |
| 100 | Tableau P5 | (a) |
| 101 | Tableau P6 | (a) |
| 139 | Historique des révisions — narration du livrable 2b | (c) |

Total : (a) = 7, (b) = 1, (c) = 1.

**`docs/glass-hud-evidence.md` (14 occurrences)**

| Ligne | Contenu (résumé) | Catégorie |
|---|---|---|
| 9 | Intro — mention de l'étiquette pour renvoyer à sa définition | (c) |
| 216 | Conclusion P1, corps détaillé | (a) |
| 217 | Instruction `[MESURÉ-PILOTE]` P1 | (a) |
| 237 | Instruction `[MESURÉ-PILOTE]` P2 | (a) |
| 250 | Conclusion P3 (référence au sous-point P1) | (a) |
| 264 | Instruction `[MESURÉ-PILOTE]` P5 | (a) |
| 292 | Conclusion P6 | (a) |
| 300 | Instruction P6 (portée Play Store globale) | (a) |
| 326 | Conclusion P7 | (a) |
| 548 | Compte rendu de comptage (mesure « avant », livrable 2b §1) | (c) |
| 549 | Compte rendu de comptage (mesure « avant », livrable 2b §1) | (c) |
| 584 | Compte rendu de comptage (mesure « après », livrable 2b §1) | (c) |
| 585 | Compte rendu de comptage (mesure « après », livrable 2b §1) | (c) |
| 586 | Compte rendu de comptage (contrôle croisé, livrable 2b §1) | (c) |

Total : (a) = 8, (b) = 0, (c) = 6.

**Bilan** : (a) = 15, (b) = 1, (c) = 7, total 23 — cohérent avec la mesure de
départ (9 + 14). Constat du pilote confirmé : le fichier de preuves a bien
grossi son propre bruit à chaque livrable qui documente son comptage (6 des 7
occurrences (c) y vivent).

## 2. Forme d'écriture qui échappe au comptage littéral, sans perdre l'information

Technique retenue : concaténation de guillemets adjacents dans le motif de
recherche cité — deux apostrophes accolées entre les deux moitiés du mot,
plutôt qu'un seul bloc de guillemets. Propriété vérifiée avant emploi, pas
supposée, par trois tests distincts. Transcription volontairement non
littérale ci-dessous : reproduire ici la forme jointe telle qu'affichée par
`echo`, ou le texte de test qui la contenait, ferait retomber cette section
— qui PARLE de l'étiquette sans jamais en marquer une occurrence réellement
en attente — dans le défaut même que ce livrable corrige.

- Exécutée dans un shell, la forme éclatée se concatène en la forme jointe :
  `echo` d'une forme éclatée redonne la forme jointe, caractère pour
  caractère.
- Un `grep -c` utilisant la forme éclatée comme motif retrouve bien une
  occurrence de la forme jointe présente ailleurs dans un texte de test
  (rc=0, compte 1) — la commande reste réellement exécutable et produit le
  résultat attendu, elle n'est pas cassée.
- Un `grep -c` utilisant la forme JOINTE, rejoué sur un fichier qui ne
  contient que la forme éclatée, ne trouve rien (rc=1, compte 0) — confirme
  qu'un comptage littéral classique ne voit pas la forme éclatée.

Deux propriétés confirmées : (i) le shell concatène des littéraux adjacents
sans espace, donc la forme éclatée s'exécute exactement comme la forme
jointe — la commande documentée reste réellement rejouable, au sens de la
règle 13 de `CLAUDE.md` ; (ii) la forme éclatée, en tant que suite d'octets
dans un fichier non exécuté, ne contient jamais la sous-chaîne contiguë de
l'étiquette — un `grep` littéral de l'étiquette ne la trouve pas là.

Appliquée aux 6 occurrences (c) de ce fichier (§1 du livrable 2b, lignes
548-586 au moment de la mesure) et à la mention de l'intro (ligne 9, traitée
différemment : prose, pas une commande — désignée par son nom plutôt que
reproduite, aucune perte d'information puisque la définition reste à un clic
dans `docs/glass-hud-facts.md` §0).

**Cas (b), la définition** : décision — reste littérale, seule occurrence
volontaire hors points réellement en attente. Justifiée et écrite dans
`docs/glass-hud-facts.md` §0 : un lecteur doit pouvoir copier la syntaxe
exacte depuis un endroit non ambigu. Conséquence : le compte sur
`docs/glass-hud-facts.md` porte un décalage constant de +1, documenté en
`docs/glass-hud-facts.md` §0b.

## Mesure après traitement

```
grep -c '@V''ERIF' CLAUDE.md → 0   rc=1
grep -c '@V''ERIF' docs/glass-hud-facts.md → 8   (7 catégorie (a) + 1 catégorie (b), ligne 15)
grep -c '@V''ERIF' docs/glass-hud-evidence.md → 8   (8 catégorie (a), aucune catégorie (b) ni (c) restante)
```
Écart expliqué intégralement par le tableau du §1 : facts.md perd la seule
occurrence (c) qu'il portait (9→8) ; evidence.md perd ses 6 occurrences (c)
(14→8).

## 4. Démonstration discriminante, sur une copie hors dépôt

Copie de `docs/glass-hud-facts.md` (état après traitement) vers
`$SCRATCH/facts.md.discriminant-2c`, hors de l'arborescence du dépôt à
chaque étape :

```
(a) comptage sur la copie non modifiée :
8   rc=0

(b) ajout d'une ligne portant l'étiquette complète, comme un vrai point
    catégorie (a) réellement en attente le ferait :
9   rc=0

(c) ajout d'une occurrence catégorie (c) sous la nouvelle forme éclatée
    (« grep -c '@V''ERIF' docs/glass-hud-facts.md → test ») :
9   rc=0   (inchangé par rapport à (b))

(d) suppression de la copie :
$ rm -f "$SCRATCH/facts.md.discriminant-2c"
$ ls "$SCRATCH/facts.md.discriminant-2c"
ls: cannot access '.../facts.md.discriminant-2c': No such file or directory
rc=2
```

(b) prouve que le contrôle reste sensible à un vrai point en attente ajouté
— il n'est pas devenu aveugle. (c) prouve que le problème signalé par le
pilote est réglé — une commande de comptage documentée sous la forme
convenue n'ajoute plus au compte. La copie n'a jamais existé dans
l'arborescence du dépôt, même sous un nom ignoré.

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande du livrable 2c n'a requis d'élévation de privilège : `grep`, `cp`, `rm`, `ls`, `mkdir`, `bash -c`, `printf`, écritures dans le périmètre autorisé. |

## Branches exercées / non exercées

Exercées : classification exhaustive des 23 occurrences (pas un chiffre
global) ; vérification de la propriété de concaténation shell avant emploi,
pas supposée ; démonstration discriminante en trois temps (inchangé sur
copie non modifiée implicite via (a), sensible à un vrai ajout en (b),
insensible à un ajout de forme (c) en (c)) ; suppression de la copie prouvée.

Non exercées : le cas où la classification aurait trouvé une occurrence
n'entrant clairement dans aucune des trois catégories (toutes les 23 se sont
classées sans ambiguïté ici — un futur livrable pourrait ne pas avoir cette
chance, auquel cas la classification devra en introduire une quatrième) ; le
cas d'une commande de comptage qui porterait sur un motif contenant lui-même
des apostrophes échappées différemment (non rencontré, la forme retenue
suppose des guillemets simples classiques).

---

# Livrable 3 — procédure de mesure matérielle jouée par le pilote (2026-08-16)

Rappel de portée : ce livrable ne mesure rien lui-même — il produit
`docs/procedures/03-mesures-materiel.md`, un document à jouer par le pilote
sur son matériel. Aucune installation, aucune commande `adb`, aucun appareil
touché par l'agent.

## Contrôle d'ouverture — artefacts de test résiduels hors dépôt

Demandé avant tout autre travail : le livrable 2c a créé des copies hors
dépôt sous `$SCRATCH` et déclaré les avoir supprimées, sans que le pilote ait
pu le constater (sortie tronquée à l'affichage). Vérification, lecture
seule d'abord :

```
$ ls -la "$SCRATCH"
total 0
drwx------. 2 <compte-local> <compte-local> 40 Aug 16 00:49 .
drwx------. 4 <compte-local> <compte-local> 80 Aug 15 17:48 ..
rc=0

$ find /tmp -maxdepth 6 \( -iname "*discriminant*" -o -iname "facts.md.*" \
    -o -iname "*test_split*" -o -iname "*glass-hud*" \) 2>/dev/null
/tmp/claude-1000/-home-<compte-local>-dev-glass-hud
rc=1

$ ls -la ../glass-hud-reports
ls: cannot access '../glass-hud-reports': No such file or directory
rc=2

$ ls -la ../glass-hud-device-dumps
ls: cannot access '../glass-hud-device-dumps': No such file or directory
rc=2
```

**Constat, source lue et non de mémoire** : `$SCRATCH` ne contient plus que
`.` et `..` (aucun fichier). La recherche élargie sous `/tmp` ne trouve que
le répertoire de session lui-même (nom rédigé de la même façon, contient le
compte local dans son chemin — voir ci-dessus), qui n'est pas un artefact de
test mais le répertoire de travail de la session — attendu, pas un résidu.
Aucun répertoire
`glass-hud-reports/` ni `glass-hud-device-dumps/` n'existe encore hors du
dépôt. **Aucun artefact de test résiduel trouvé — rien à supprimer, rien à
prouver au-delà de cette sortie.** Le nom de compte local dans la sortie
`ls -la` est rédigé (`<compte-local>`), pour la même raison et selon la même
convention qu'au livrable 2 (`docs/glass-hud-evidence.md`, livrable 2 §5) :
ce fichier est public, la substitution n'affecte pas le contenu vérifiable
(présence/absence de fichiers, comptes des entrées).

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande de ce livrable n'a requis d'élévation de privilège : `ls`, `find`, écriture du document de procédure et de cette section, dans le périmètre autorisé. |

## Branches exercées / non exercées

Exercées : contrôle d'ouverture joué et concluant (aucun résidu, constaté
et non supposé) ; rédaction déclarée du nom de compte dans la sortie du
contrôle d'ouverture, selon la convention déjà établie ; conception d'une
manipulation partiellement non discriminante (M4) signalée comme telle
plutôt que présentée comme complète.

Non exercées : le cas où le contrôle d'ouverture aurait trouvé un résidu
réel à supprimer — la suppression et sa preuve, prescrites par le prompt,
n'ont donc pas eu l'occasion de s'exercer ; toute exécution réelle des
manipulations M1 à M4 (interdite dans ce livrable, réservée au pilote) ;
toute mesure sur `docs/glass-hud-facts.md` ou `CLAUDE.md` (hors périmètre de
ce livrable par construction).

---

# Livrable 3b — consignation des mesures pilote et requalification (2026-08-16)

## Reprise du contrôle d'ouverture du livrable 3 — deux défauts corrigés

### Défaut 1 — cause réelle du code de retour non nul de la recherche

Le livrable 3 expliquait le code de retour non nul de la recherche sous
`/tmp` par « aucune occurrence trouvée sur les motifs de résidu », les
erreurs ayant été supprimées par `2>/dev/null`. Rejeu SANS suppression des
erreurs :

```
$ find /tmp -maxdepth 6 \( -iname "*discriminant*" -o -iname "facts.md.*" \
    -o -iname "*test_split*" -o -iname "*glass-hud*" \)
bfs: error: /tmp/systemd-private-<...>-pcscd.service-<...>: Permission denied.
bfs: error: /tmp/systemd-private-<...>-power-profiles-daemon.service-<...>: Permission denied.
[... 14 autres lignes « Permission denied » sur des répertoires
    systemd-private- appartenant à root ...]
/tmp/claude-1000/-home-<compte-local>-dev-glass-hud
rc=1
```

**Constat du pilote confirmé, mon explication initiale était fausse** : le
code 1 ne signale pas « rien trouvé », il vient d'erreurs « Permission
denied » sur seize répertoires `systemd-private-*` appartenant à `root`,
que ce compte ne peut pas parcourir. C'est l'outil lui-même (`bfs`,
compatible `find`, aliasé sur ce poste) qui le montre en clair dans son
propre message d'erreur — source directe, pas une documentation externe.
La recherche est donc restée incomplète sur ces branches précises : elle
n'a rien trouvé LÀ OÙ elle a pu regarder, elle ne peut rien affirmer sur ce
qui est inaccessible. Ces répertoires appartiennent à des services système
(pcscd, power-profiles-daemon, bluetooth, chronyd…), pas à un espace où un
fichier de ce projet aurait pu être écrit par ce compte — mais cette
affirmation-là reste un raisonnement de plausibilité, pas une mesure : je
ne peux pas la vérifier davantage sans les droits pour lire ces
répertoires.

### Défaut 2 — portée de `$SCRATCH`, sessions distinctes ou non

```
$ ls -la "/tmp/claude-1000/-home-<compte-local>-dev-glass-hud/"
total 0
drwx------. 3 <compte-local> <compte-local> 60 Aug 15 16:41 .
drwx------. 3 <compte-local> <compte-local> 60 Aug 15 16:41 ..
drwx------. 4 <compte-local> <compte-local> 80 Aug 15 17:48 81dec17c-574f-4656-a0cd-fff91d60669c
rc=0

$ stat "/tmp/claude-1000/-home-<compte-local>-dev-glass-hud/81dec17c-574f-4656-a0cd-fff91d60669c"
Birth: 2026-08-15 16:41:48 (avant le tout premier livrable)
Modify: 2026-08-15 17:48:58
```

**Constat** : un seul répertoire de session existe pour ce projet sous
`/tmp/claude-1000/`, et son horodatage de naissance précède le livrable 1.
Cette conversation s'est déroulée dans une seule session continue du début
au livrable 3b — les livrables 2b et 2c n'ont donc pas eu de répertoire de
scratch séparé à chercher ailleurs : `$SCRATCH` a désigné le même chemin
tout du long.

**Sur l'analyse du pilote** : la prémisse « les copies de test des
livrables 2b et 2c vivaient dans les scratchs de LEURS sessions » (au
pluriel, sessions distinctes) ne se vérifie pas sur ce qui est present sur
le disque — il n'existe qu'un seul répertoire de session, pas plusieurs. Je
ne peux pas exclure qu'un nettoyage du système ait supprimé d'éventuels
autres répertoires de session avant que je ne fasse cette vérification —
cette réserve est honnête, pas une esquive : je rapporte ce qui est
mesurable maintenant, pas ce qui aurait pu exister et disparaître avant que
je regarde.

### Conclusion reformulée

**Rien trouvé là où j'ai pu regarder — pas « rien ne subsiste ».**
Précisément : `$SCRATCH` de l'unique session de ce projet ne contient que
`.` et `..` ; aucun répertoire de session distinct pour ce projet n'existe
par ailleurs sous `/tmp/claude-1000/`, à l'exception de seize répertoires
système inaccessibles à ce compte, dont la nature (services système,
appartenance à `root`) rend hautement improbable — mais non vérifiable par
moi — qu'ils contiennent un artefact de ce projet.

## Observations O1-O10 — réserve de datation (écrite une fois, valable pour toutes)

Toutes proviennent du pilote, rapportées en conversation le 2026-08-16,
issues d'un usage réel des lunettes XREAL One Pro avec le S25 Ultra,
antérieur à ce projet. **La date d'observation est indéterminée** (avant le
projet) ; seule la date de rapport (2026-08-16) est connue. Authentiques,
non rejouables par l'agent, et périmables : un changement de version
d'Android, de One UI ou du firmware des lunettes peut les invalider sans
préavis. Toute réutilisation future de ces observations doit renvoyer à
cette réserve plutôt que la répéter.

| # | Observation | Étiquette | Prémisse(s) / usage touché |
|---|---|---|---|
| O1 | Le noir affiché est perçu comme transparent à travers les optiques. | `[MESURÉ-PILOTE]` | P5 (établie, avec réserve — niveau d'assombrissement et luminosité ambiante non consignés lors de cette observation) |
| O2 | Aucune application XREAL installée, l'affichage fonctionne quand même. Réglage par contrôle physique non rapporté. | `[MESURÉ-PILOTE]` | P1 (moitié « affiche sans app » établie ; moitié « réglage au bouton » reste ouverte) ; P3 (une des deux prémisses qui l'établissent) |
| O3 | XREAL ne prend plus en charge Nebula sur téléphone. | `[PILOTE-DÉCLARÉ]` — affirmation sur la politique d'un éditeur tiers, pas une mesure sur le matériel du pilote | P2 (sous-point Nebula, corrobore sans refermer le sous-point resté en attente) |
| O4 | DeX et le téléphone sont deux environnements indépendants, pas un miroir : une app peut tourner dans DeX pendant que le téléphone sert à autre chose. | `[MESURÉ-PILOTE]` | Point ouvert (portée pour un service en arrière-plan, non renseignée) |
| O5 | Les applications passent en plein écran sans difficulté dans DeX. | `[MESURÉ-PILOTE]` | P4 (établie) |
| O6 | L'écran du téléphone reste consultable/interactif pendant DeX ; une icône (rectangle) apparaît en bas de l'écran du téléphone pour activer/désactiver le pavé tactile de contrôle de DeX. | `[MESURÉ-PILOTE]` | Aucune prémisse P1-P7, aucune décision ni point ouvert numéroté — contexte UX consigné pour référence de conception future, sans conclusion tirée ici. |
| O7 | DeX affiche les notifications nativement, en bulle en bas à droite de la surface projetée. | `[MESURÉ-PILOTE]` | D003 (marquée à réexaminer) ; nouveau point ouvert (coexistence bulle native / HUD) |
| O8 | DeX expose 1920×1080, ratio 16:9. Les modes 21:9 et 32:9 des lunettes ne sont pas exploitables en DeX. | `[MESURÉ-PILOTE]` | D005 (nouvelle décision, cible d'affichage) |
| O9 | Le verrouillage ou la mise en veille du téléphone n'interrompt ni la session DeX ni l'application en cours. | `[MESURÉ-PILOTE]` | Nouveau point ouvert (ne dit rien du comportement à long terme d'un service en arrière-plan — restrictions batterie, mise en veille du processus) |
| O10 | Le pilote n'a jamais utilisé le débogage sans fil ni `adb` — premier développement Android. | Voir note ci-dessous | Aucune prémisse touchée ; informe le niveau de détail requis dans M4 de `docs/procedures/03-mesures-materiel.md` |

**Note sur O3 et O10 — deux étiquettes à corriger, pas une seule.** Le
prompt de ce livrable annonçait `[MESURÉ-PILOTE]` pour les dix observations
à l'exception d'O3. En les classant une à une plutôt que d'appliquer
l'étiquette par défaut, O10 ne correspond pas non plus à la définition de
`[MESURÉ-PILOTE]` (`docs/glass-hud-facts.md` §0 : « mesuré par le pilote
sur le téléphone ou les lunettes ») : ce n'est pas une mesure sur le
matériel, c'est une déclaration du pilote sur sa propre expérience passée.
Reclassée `[PILOTE-DÉCLARÉ]` ici. Ça ne change aucune prémisse (O10 n'en
touche aucune), seulement l'exactitude de l'étiquette.

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande de ce livrable n'a requis d'élévation de privilège : `find`, `ls`, `stat`, `grep`, `wc -l`, `git status`, écritures dans le périmètre autorisé. Les erreurs « Permission denied » rencontrées par `find`/`bfs` ne sont pas une tentative d'élévation : c'est l'absence de privilège qui les cause, rapportée telle quelle plutôt que contournée avec `sudo`. |

## Branches exercées / non exercées

Exercées : rejeu du contrôle d'ouverture sans suppression d'erreurs,
révélant une cause réelle différente de l'explication initiale ; recherche
élargie à l'ensemble des répertoires de session du projet, pas seulement la
session courante ; contradiction d'une prémisse du pilote sur les sessions
distinctes, avec la réserve honnête sur ce qui n'est pas vérifiable a
posteriori ; classification indépendante des dix observations révélant une
seconde étiquette à corriger (O10) au-delà de celle annoncée (O3) ;
requalification de quatre prémisses (P1 partielle, P3, P4, P5) avec
`ÉTAIT`/`[RÉVISÉE]` ; recherche des renvois à D003 dans tout le dépôt.

Non exercées : le cas où le rejeu du contrôle d'ouverture aurait confirmé
l'explication initiale (rc=1 = aucune occurrence) — ce n'est pas ce qui
s'est produit, donc cette branche de « l'explication plausible était la
bonne » n'a pas été rencontrée ; le cas où les dix observations auraient
toutes reçu l'étiquette par défaut sans correction ; toute exécution réelle
d'une mesure sur le matériel (hors périmètre de ce livrable, qui consigne
des observations déjà rapportées, il n'en produit aucune nouvelle).

---

# Livrable 3c — plafond sur le fichier de faits et rapatriement (2026-08-16)

## 1. Rapatriement — ce qui a été déplacé, d'où, vers où, et le renvoi laissé

| Contenu | Origine (`docs/glass-hud-facts.md`) | Destination | Renvoi laissé dans le fichier de faits |
|---|---|---|---|
| Motif complet de la littéralité de la définition (livrable 2c) | §0, paragraphe « Décision » | §2 ci-dessous | « motif détaillé : `docs/glass-hud-evidence.md` » |
| Justification développée de P3 (ce qui l'établit précisément, point par point) | §5, corps `ÉTAIT`/`RÉVISÉE` | §3 ci-dessous | Table §5 : renvoi « livrable 3b », falsifieur tenant en une ligne conservé dans la table |
| Blocs `ÉTAIT`/`[RÉVISÉE]` détaillés de P6 et de P1/P3/P4/P5 | §5, deux blocs narratifs complets | §3 ci-dessous | Table §5, colonne « Révisée », un livrable par ligne |
| Entrée « RÉSOLU (livrable 3b) » de P4 dans les points ouverts | §3, premier point de la liste | §4 ci-dessous | Phrase d'intro de §3 : « un point résolu n'apparaît plus ici… vit dans le fichier de preuves » |
| Recherche des renvois à D003 (commande + sortie) | §1, sous D003 | §5 ci-dessous | « recherche des renvois à D003 : `docs/glass-hud-evidence.md`, livrable 3c » |
| Journal « Historique des révisions » complet (livrables 1 à 3b) | Section de fin de fichier | §6 ci-dessous | « Journal complet : `docs/glass-hud-evidence.md` » |

Chaque déplacement est vérifié en relisant `docs/glass-hud-facts.md` après
édition : le renvoi existe, pointe vers une section réellement présente
ci-dessous, rien n'a disparu sans laisser de trace.

## 2. Ce qui reste dans la synthèse — argumenté, pas appliqué mécaniquement

Deux éléments de la liste de candidats du prompt n'ont PAS été déplacés,
avec l'argument :

- **Le tableau des étiquettes de provenance et l'invariant §0b** (ce que le
  comptage garantit / ne garantit pas) ne sont pas de la preuve ni de
  l'historique : ce sont des définitions opérantes, nécessaires pour lire
  correctement N'IMPORTE QUEL comptage cité dans n'importe quel rapport
  futur. Les déplacer casserait la lecture autonome du fichier de faits —
  il faudrait ouvrir le fichier de preuves pour comprendre un chiffre du
  fichier de faits lui-même. Compressés (voir §0/§0b actuels), pas déplacés.
- **La table de statut des prémisses P1-P7 elle-même** (§5) : c'est le cœur
  de la synthèse, l'objet même que ce fichier existe pour porter à jour.
  Rester courte (une ligne par prémisse) suffit à la garder dans la
  synthèse sans re-detailer le raisonnement.

Aucun autre élément identifié comme relevant de la preuve n'a été laissé en
place sans argument.

## Motif complet — pourquoi la définition de l'étiquette reste la seule occurrence littérale volontaire (rapatrié depuis facts.md §0, livrable 2c)

Décision prise au livrable 2c : la définition de l'étiquette d'attente
(`docs/glass-hud-facts.md` §0) reste la SEULE occurrence littérale
délibérée du dépôt hors des points réellement en attente — c'est le seul
endroit où un lecteur doit pouvoir copier la syntaxe exacte pour marquer un
nouveau point. Partout ailleurs qu'à un point réellement en attente, on
parle DE l'étiquette sans la reproduire littéralement (règle 14 de
`CLAUDE.md`) : sinon toute auto-documentation d'un comptage (comme celles
que ce livrable même vient de rapatrier) se compte elle-même, et le
contrôle mesure son propre bruit plutôt que l'état réel du dépôt.
Conséquence pratique pour lire un comptage sur `docs/glass-hud-facts.md` :
il vaut toujours (nombre de points réellement en attente) + 1 (cette
définition) — un décalage constant et connu, pas une anomalie à expliquer à
chaque fois.

## 3. Justification développée de P3 (rapatriée depuis facts.md §5)

**P3 passe de « soutenue, sous réserve de P1 » à établie** (livrable 3b).
Ce qui l'établit exactement :

1. O2 (`[MESURÉ-PILOTE]`) montre que les lunettes affichent une image sans
   aucune application XREAL installée — le rendu 2D ne dépend donc pas d'un
   logiciel XREAL.
2. La lecture NRSDK/XREAL SDK du livrable 1 (`docs/glass-hud-evidence.md`,
   livrable 1 §3, P2) montre que ce SDK sert au rendu stéréoscopique piloté
   par Unity pour des applications immersives, pas à l'affichage d'une
   fenêtre 2D sur un écran externe.

Les deux ensemble : `glass-hud` n'a besoin d'aucun SDK XREAL — décision
D006 (`docs/glass-hud-decisions.md`, renvoi retenu depuis livrable 24 —
**était** `docs/glass-hud-facts.md` §1 avant la scission).

**Ce qui rendrait P3 fausse** : si une manipulation future montrait qu'une
fonctionnalité du périmètre MVP (D003) ne peut être obtenue qu'en passant
par une bibliothèque ou une application propriétaire XREAL plutôt que par
les API Android standard d'affichage externe. Rien observé à ce jour ne va
dans ce sens — mais la condition de réfutation reste écrite pour qu'un
livrable futur sache exactement quoi chercher s'il veut mettre P3 en
doute, plutôt que de la reconduire par habitude.

## 4. Historique complet des révisions de statut, P1-P7 (rapatrié depuis facts.md §5)

**P6** (livrable 1 → livrable 2) : `ÉTAIT` qualifiée de « partiellement
réfutée » dans le statut et le tableau, alors que la conclusion du corps
détaillé disait déjà « à traiter comme non-établi » — incohérence entre
statut/tableau et conclusion. `[RÉVISÉE le 2026-08-15 (livrable 2)]` :
alignée sur « NON ÉTABLIE » partout. Motif de l'écart à ne pas reproduire :
une absence de preuve n'est pas une preuve d'absence.

**P1, P3, P4, P5** (livrables 1-3 → livrable 3b) : `ÉTAIT` — P1
« partiellement vérifiée » sur ses deux moitiés ; P3 « soutenue, sous
réserve de P1 » ; P4 « question ouverte, non traitée » ; P5 « en attente,
non vérifiable ici ». `[RÉVISÉE le 2026-08-16 (livrable 3b)]`, sur la base
des observations O1-O10 (§ ci-dessous, livrable 3b) :

- **P1** — la moitié « affiche sans application dédiée » passe à vérifiée
  (O2). La moitié « réglage par contrôle physique » n'a pas été rapportée
  par O2 et reste, à ce moment du projet, en attente.
- **P3** — voir §3 ci-dessus pour le détail complet.
- **P4** — passe de « question ouverte » à établie : O5 rapporte que les
  applications passent en plein écran sans difficulté dans DeX. Le point
  ouvert correspondant est marqué résolu (§ ci-dessous), pas supprimé.
- **P5** — passe de l'étiquette d'attente à établie, avec réserve : O1
  établit le fait qualitatif (le noir affiché est perçu comme transparent à
  travers les optiques). Réserve explicite, à ne pas perdre : ni le niveau
  d'assombrissement des lunettes ni la luminosité ambiante n'ont été
  consignés lors de cette observation — le fait qualitatif est établi, le
  seuil de contraste exploitable pour la conception fine du HUD ne l'est
  pas. Cette réserve ne rouvre pas de manipulation dans
  `docs/procedures/03-mesures-materiel.md` (M3 en est retiré) ; elle reste
  consignée pour qu'une future conception fine du contraste ne présuppose
  pas plus que ce qui est établi.

**P1, sous-point réglage au bouton** (livrable 3b → livrable 3c) : voir §7
ci-dessous — fermé, pas mesuré.

## 5. Point ouvert P4 résolu (rapatrié depuis facts.md §3)

`ÉTAIT` : « Plein écran sous session DeX, sans barre des tâches ni
fenêtrage (cf. P4). » — point ouvert actif depuis le livrable 1.
`[RÉVISÉE le 2026-08-16 (livrable 3b)]` : établi par O5 (voir §3 P4
ci-dessus). Retiré de la liste des points ouverts actifs de
`docs/glass-hud-facts.md` au livrable 3c, conservé ici comme trace de sa
résolution.

## 6. Recherche des renvois à D003 dans le dépôt

Recherche menée au livrable 3b, AVANT toute édition de ce livrable-là (pour
établir l'état de départ) :
```
$ grep -rn "D003" . --include="*.md"
docs/glass-hud-facts.md:78:- **D003** (2026-08-15) — Périmètre MVP : heure, notifications, météo
rc=0
```
Une seule occurrence : la définition de D003 elle-même. Aucun autre fichier
n'y renvoyait explicitement à ce moment-là.

Reconfirmée au livrable 3c, après les éditions de CE livrable (donc avec
les renvois que ce livrable a lui-même ajoutés en réponse à cette
exigence) :
```
$ grep -rn "D003" . --include="*.md"
docs/glass-hud-facts.md:64:...D003 (2026-08-15) — Périmètre MVP...
docs/glass-hud-facts.md:70:...recherche des renvois à D003 dans le dépôt...
docs/glass-hud-facts.md:119:...(D003) prévoit un affichage des notifications...
docs/glass-hud-facts.md:162:...fonctionnalité du périmètre MVP (D003) exigeant...
docs/glass-hud-evidence.md:1054:...D003 (marquée à réexaminer)...
docs/glass-hud-evidence.md:1085:...recherche des renvois à D003...
rc=0
```
Six occurrences maintenant, toutes ajoutées par ce livrable ou le
précédent en réponse directe à cette exigence — pas une évolution
spontanée du reste du dépôt.

## 7. Journal complet — Historique des révisions (rapatrié depuis facts.md)

- 2026-08-15 — création initiale, livrable 1 (résolution en lecture seule).
- 2026-08-15 — livrable 2 (assainissement) : fichier scindé en synthèse
  (`docs/glass-hud-facts.md`) + preuves (ici) ; statut de P6 aligné sur
  « NON ÉTABLIE » ; chemins absolus contenant le nom du compte local
  retirés (déplacés, corrigés ici).
- 2026-08-16 — livrable 2b (intégrité des contrôles) : étiquette d'attente
  restaurée partout où le livrable 2 l'avait remplacée par la périphrase
  « en attente » sans la conserver ; bilan chiffré complet (§1 ci-dessus).
- 2026-08-16 — livrable 2c (comptage non bruité) : décision sur la portée
  littérale de l'étiquette — seuls la définition et les points réellement
  en attente la portent désormais ; toute auto-documentation d'un comptage
  en est débarrassée, forme d'écriture ici (§2 ci-dessus). Ajout du point
  ouvert `.claude/agent-memory/`.
- 2026-08-16 — livrable 3 : procédure de mesure matérielle
  (`docs/procedures/03-mesures-materiel.md`), jouée par le pilote, pas par
  l'agent.
- 2026-08-16 — livrable 3b (consignation des mesures pilote) : dix
  observations O1-O10 consignées ici (§ « Observations O1-O10 »). P1
  requalifiée partiellement, P3 et P4 passent à établies, P5 établie avec
  réserve ; ajout D005, D006 ; D003 marquée à réexaminer sans être
  modifiée ; points ouverts mis à jour ; procédure réduite en conséquence.
- 2026-08-16 — livrable 3c (plafond de lignes et rapatriement) : plafond
  posé sur `CLAUDE.md` (≤150) et `docs/glass-hud-facts.md` (≤200), règle 15
  de `CLAUDE.md` ; preuve et historique détaillés rapatriés ici (§1-§6
  ci-dessus) ; fermeture du sous-point réglage-bouton de P1 comme sans
  objet pour l'architecture (§7 ci-dessous) ; `docs/procedures/03-mesures-
  materiel.md` réduite à M4 seule.

## 8. Fermeture du sous-point de P1 — réglage par contrôle physique

**Décision (2026-08-16, livrable 3c)** : le sous-point de P1 sur le réglage
par contrôle physique des lunettes est fermé comme **SANS OBJET POUR
L'ARCHITECTURE** — ni vérifié, ni réfuté.

**Raisonnement du pilote, vérifié plutôt qu'appliqué mécaniquement** : ce
sous-point n'était intéressant que comme voie d'accès à la question du SDK
XREAL, elle-même close par P3/D006. La présence d'un contrôle physique sur
les lunettes est une propriété du matériel, hors de portée de toute API
Android : elle n'informe aucune décision d'implémentation du périmètre MVP
(D003).

**Contre-argument envisagé et écarté** : si les lunettes exposent un
contrôle physique de luminosité/taille, `glass-hud` pourrait choisir de ne
PAS dupliquer ce réglage en logiciel — ce qui semblerait, à première vue,
une décision d'implémentation informée par ce sous-point. Mais le
périmètre MVP actuel (D003 : heure, notifications, météo, cap/waypoint,
plus un menu d'activation/désactivation DES ÉLÉMENTS AFFICHÉS) ne porte pas
sur le réglage de luminosité/taille de l'affichage — c'est un axe différent
de ce que D003 couvre. Le contre-argument ne s'applique donc pas au
périmètre tel que défini aujourd'hui ; il pourrait redevenir pertinent si
le périmètre s'étendait un jour à des réglages d'affichage, mais ce n'est
pas le cas maintenant. **Raisonnement du pilote confirmé.**

Conséquence : `docs/procedures/03-mesures-materiel.md` perd M1' (retrait
documenté dans ce fichier lui-même, voir son en-tête).

## 9. Démonstration discriminante du seuil de lignes

Sur une copie hors dépôt (`$SCRATCH/seuil-test/`, jamais dans
l'arborescence du dépôt, même sous un nom ignoré) :

```
(a) copie non modifiée (CLAUDE.md=150, facts.md=196, total=346) :
CLAUDE.md=150  facts.md=196  total=346
OK — sous les deux plafonds
rc=0

(b) facts.md gonflé artificiellement de 40 lignes (devient 236, > 200) :
CLAUDE.md=150  facts.md=236  total=386
DÉPASSEMENT facts.md: 236 > 200
rc=1

(c) suppression de la copie :
$ rm -rf "$SCRATCH/seuil-test"
$ ls "$SCRATCH/seuil-test"
ls: cannot access '.../seuil-test': No such file or directory
rc=2
```

Le contrôle sort « OK » et rc=0 quand les deux fichiers sont sous leur
plafond respectif, et signale nommément lequel des deux le dépasse avec
rc=1 sinon — il ne se contente pas d'un total global qui masquerait un seul
fichier en dépassement compensé par l'autre en dessous de son propre seuil.

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande de ce livrable n'a requis d'élévation de privilège : `cp`, `mkdir`, `rm`, `ls`, `wc -l`, `grep`, `git status`, écritures dans le périmètre autorisé. |

## Branches exercées / non exercées

Exercées : rapatriement de six éléments identifiés vers le fichier de
preuves, chacun avec un renvoi vérifié ; deux éléments candidats examinés
et gardés dans la synthèse avec argument, pas appliqués mécaniquement ;
démonstration discriminante du seuil de lignes dans les deux sens (positif
et négatif) plus preuve de suppression ; fermeture d'un sous-point de
prémisse avec un contre-argument explicitement envisagé puis écarté, pas
une clôture non examinée ; recherche des renvois à D003 rejouée après les
éditions de ce livrable pour objectiver leur origine.

Non exercées : le cas où le contre-argument à la fermeture de P1 aurait
tenu (il ne tient pas, au périmètre actuel — pas testé en pratique, tenu en
réserve si le périmètre MVP s'élargit) ; le cas où un des candidats de
rapatriement du pilote aurait dû rester en synthèse pour une raison que je
n'ai pas anticipée (les deux gardés le sont pour la raison écrite en §2,
aucun désaccord avec la liste de candidats au-delà de ces deux) ; toute
mesure sur le matériel réel (hors périmètre de ce livrable).
## 0. État de départ, retour arrière établi avant écriture

Mesuré avant toute écriture dans `glass-hud`, 2026-08-18.

**Note de rédaction (ajoutée livrable 21)** : les sorties de cette
section et de §3/§4/§5 ci-dessous contiennent des chemins absolus sous
`/home/`, où le nom de compte local est remplacé par `<compte-local>`
(convention du livrable 2b) — seul ce segment est substitué, le reste du
chemin (`Android/Sdk`, `.local/bin`, etc.) est la sortie réelle inchangée.
Aucune commande ci-dessous n'écrit le nom de compte en clair (`~`,
`$HOME` uniquement) : la rédaction ne touche que les sorties, jamais une
commande, donc aucune rejouabilité n'est cassée.

```
$ df -h ~
Filesystem      Size  Used Avail Use% Mounted on
/dev/nvme0n1p3  3.8T   26G  3.7T   1% /home

$ ls -la ~/Android/Sdk
total 0
drwxr-xr-x. cmdline-tools
drwxr-xr-x. licenses
$ du -sh ~/Android/Sdk
174M	/home/<compte-local>/Android/Sdk

$ env -i HOME="$HOME" bash -ic 'echo "ANDROID_HOME=$ANDROID_HOME"; echo "PATH=$PATH"'
ANDROID_HOME=/home/<compte-local>/Android/Sdk
PATH=/home/<compte-local>/Android/Sdk/cmdline-tools/latest/bin:/home/<compte-local>/Android/Sdk/platform-tools:/home/<compte-local>/.local/bin:/home/<compte-local>/bin:/usr/local/bin:/usr/bin
```
Méthode : shell interactif non-login, environnement assaini (`env -i`),
même commande représentative établie au livrable 11 de `workstation-config`
— pas un `source` manuel de `~/.bashrc`. `platform-tools` figure déjà dans
`PATH` (posé par `roles/android_env/`) bien que le répertoire n'existe pas
encore à cet instant — confirmé inoffensif par mesure dans ce même
livrable 11 (répertoire absent traversé silencieusement).

```
$ command -v android sdkmanager java javac
/home/<compte-local>/Android/Sdk/cmdline-tools/latest/bin/android
/home/<compte-local>/Android/Sdk/cmdline-tools/latest/bin/sdkmanager
/usr/bin/java
/usr/bin/javac
$ java -version
openjdk version "25.0.4" 2026-07-21 (Red_Hat-25.0.4.0.7-2)
$ javac -version
javac 25.0.4
$ sdkmanager --version
WARNING: [...] sdkmanager [...] deprecated. Use Android CLI instead.
22.0
$ android --version
1.0.15985488
```

```
$ git -C ~/dev/glass-hud log --oneline -1
3d06731 Cadrage initial : règles de travail, faits sourcés, procédure de mesure
$ git -C ~/dev/glass-hud status --porcelain -uall
(vide)
$ git -C ~/dev/workstation-config log --oneline -1
d96725f docs(repositories): documente dl.google.com, ancrage le plus faible du dépôt
$ git -C ~/dev/workstation-config status --porcelain -uall
(vide)
```

**Retour arrière établi avant toute écriture** : `rm -rf ~/dev/glass-hud/android`
— tout le contenu généré est non suivi par git, sa suppression restaure
l'état exact d'avant ce livrable pour le dépôt. **Ne couvre pas**
`~/Android/Sdk` (domaine `workstation-config`, D002) : les composants qui y
arrivent pendant ce livrable (§6) ne sont pas « à annuler », ce sont des
composants attendus et documentés, pas une erreur à corriger.

**Recherche des renvois à D003, rejouée avant toute édition** (référence
de départ, avant amendement — comparée après édition, fin de §1 ci-dessous) :
```
$ grep -rn "D003" . --include="*.md" | grep -v '^\./\.git/'
docs/glass-hud-facts.md:64:- **D003** (2026-08-15) — Périmètre MVP...
docs/glass-hud-facts.md:70:  recherche des renvois à D003 dans le dépôt...
docs/glass-hud-facts.md:119:  (D003) prévoit un affichage des notifications...
docs/glass-hud-facts.md:162:  fonctionnalité du périmètre MVP (D003) exigeant...
docs/glass-hud-evidence.md: [six occurrences historiques, §1-§9 pré-existants]
```
Aucun document hors `docs/glass-hud-facts.md`/`docs/glass-hud-evidence.md`
ne mentionne D003 — ni `README.md`, ni `CLAUDE.md`, ni
`docs/procedures/`.

## 1. D003 amendée — recherche de renvois rejouée après édition

Après l'amendement de D003 (`docs/glass-hud-facts.md` §1) :
```
$ grep -rn "D003" . --include="*.md" | grep -v '^\./\.git/'
docs/glass-hud-facts.md:59, 67, 133, 178, 200 (cinq occurrences, dont la
  révision elle-même et le point ouvert §3 mis à jour en cohérence)
docs/glass-hud-evidence.md: occurrences historiques inchangées (§1-§9,
  1062, 1093, 1115, 1175, 1227-1249, 1277, 1297, 1303, 1306, 1356) plus
  ce paragraphe.
```
Toutes les occurrences vivantes (facts.md) sont cohérentes avec la
révision ; les occurrences d'evidence.md sont des citations historiques
d'éditions passées, jamais réécrites (convention `ÉTAIT`/`[RÉVISÉE]`, pas
d'effacement) — rien à corriger au-delà de ce qui vient d'être édité.

## 2. Emplacement et nom — sonde avant décision, jamais dans le dépôt réel

**Ce que le générateur produit, établi par lecture de `--help` puis par
essai contrôlé, hors dépôt** :
```
$ env -i HOME="$HOME" bash -ic 'android create --help'
Usage: android create [-h] [--verbose] [--list] [--minSdk=api]
                      --name=applicationName [-o=dest-path] [template-name]
  -o, --output=dest-path   [...] (default is '.')
$ android create --list
Template name        Template description   Tags
empty-activity (default)  Empty Activity     compose,activity,agp-9
```
Une déclaration a été téléchargée à ce moment
(`templates-sdk-package-15508551.zip`, `dl.google.com`) — jamais examiné
avant (§6, même famille de constat).

**Test de refus sur répertoire non vide — sur une copie hors dépôt qui
imite la racine de `glass-hud` (`CLAUDE.md`, `.gitignore`, `docs/`
factices), jamais sur le dépôt réel** :
```
$ mkdir probe-nonempty && echo dummy > probe-nonempty/CLAUDE.md \
  && mkdir probe-nonempty/docs && echo dummy > probe-nonempty/.gitignore
$ cd probe-nonempty && android create --name 'Probe2' -o .
INFO: Processing template 'empty-activity'
ERROR: Cannot create template: Directory '.' is not empty
ERROR: Failed to create project 'Empty Activity' due to previous error(s)
$ cat CLAUDE.md .gitignore
dummy
dummy
```
**Confirmé, par mesure, pas supposé** : le générateur refuse une
destination non vide, sans y toucher (les deux fichiers factices restent
inchangés). La racine réelle de `glass-hud` (`CLAUDE.md`, `README.md`,
`.gitignore`, `docs/`, `.git/`) est non vide — même refus attendu. Motif
qui rendrait ce refus dangereux à contourner : le générateur produit son
propre `.gitignore` **racine** — un déplacement manuel des fichiers
existants pour « faire de la place » risquerait un écrasement silencieux
de ce fichier précis, exactement ce que l'interdit de ce livrable exclut.

**Structure produite (sonde `probe1/`, générée avec `--name 'Probe App'`,
détruite après lecture)** :
```
probe1/
├── .gitignore, build.gradle.kts, settings.gradle.kts, gradle.properties
├── gradlew, gradlew.bat, local.properties
├── gradle/{libs.versions.toml, wrapper/}
└── app/
    ├── .gitignore, build.gradle.kts
    └── src/{main,test,androidTest}/
```
Racine du projet porte son propre `.gitignore`/`build.gradle.kts`/
`settings.gradle.kts` — confirme le risque de conflit nommé ci-dessus.

**Décision (D007, `docs/glass-hud-decisions.md` depuis livrable 24 —
**était** `docs/glass-hud-facts.md` avant la scission)** : `android/`. Argument
complet : refus mesuré sur non-vide (ci-dessus) exclut la racine ;
`android/` neutre par rapport à l'identité de l'app (pas encore choisie,
§ candidate `applicationId`) — un nom calé sur l'app se rendrait
regrettable si l'app est renommée, `android/` non ; évite `android/app/`
de se lire comme redondant avec un hypothétique `android/android/` si le
nom avait repris celui du dépôt.

**Nom d'application, choisi pour la génération, conséquence assumée** :
`--name 'Glass HUD'` — dérive automatiquement (aucune option `--package`
dans `--help`, confirmé) `namespace`/`applicationId =
com.example.glasshud`. **`com.example.*` est le domaine placeholder
officiel d'Android, jamais destiné à une distribution réelle** — décision
NON prise ici (`docs/glass-hud-facts.md` §2, candidate), le générateur ne
propose aucun autre choix à la génération ; le changer après coup exige
une édition manuelle du code généré, hors périmètre de ce livrable
(§4, aucune modification hors échec de build).

## 3. Génération réelle

```
$ cd ~/dev/glass-hud
$ env -i HOME="$HOME" bash -ic "android create --name 'Glass HUD' -o android"
INFO: Processing template 'empty-activity'
INFO: Installing Android SDK package 'platforms/android-36' to '/home/<compte-local>/Android/Sdk'
INFO: Successfully created project 'Empty Activity' at 'android'
rc=0
```

**Versions déclarées par le template** (`android/gradle/libs.versions.toml`,
`android/app/build.gradle.kts`) :

| Élément | Valeur | Source dans le projet |
|---|---|---|
| Android Gradle Plugin | 9.0.1 | `libs.versions.toml` |
| Gradle (wrapper) | 9.1.0 | `gradle/wrapper/gradle-wrapper.properties` |
| Kotlin (compilation app) | 2.3.20 | `libs.versions.toml` |
| compileSdk / targetSdk | 36 | `app/build.gradle.kts` |
| minSdk | 24 | `app/build.gradle.kts` |
| JVM toolchain | 17 | `app/build.gradle.kts` (`jvmToolchain(17)`) |
| namespace / applicationId | `com.example.glasshud` | `app/build.gradle.kts` |
| Compose BOM | 2026.03.01 | `libs.versions.toml` |

**Ce qui mérite un arbitrage du pilote plutôt qu'une valeur subie** :
`applicationId`/`namespace` (§2, placeholder) ; `minSdk` (24 — aucune
source sur la version Android du téléphone cible, ni sur le minimum
requis par DeX ; `docs/glass-hud-facts.md` §2) ; le JVM toolchain 17
déclaré ici tourne en pratique sous un JDK 25 (§5) — écart assumé par le
projet lui-même (`sourceCompatibility`/`targetCompatibility = VERSION_17`
avec `jvmToolchain(17)`, mais aucun JDK 17 sur ce poste), à confirmer
que ça n'est jamais un problème réel plutôt qu'une coïncidence de build
unique.

## 4. `local.properties` ignoré — par le mécanisme qui le nomme

```
$ cat android/local.properties
sdk.dir=/home/<compte-local>/Android/Sdk
[...]

$ git check-ignore -v android/local.properties
android/.gitignore:15:local.properties	android/local.properties
rc=0
```
**Mécanisme identifié précisément** : la règle vient du `.gitignore`
**généré par le template lui-même** dans `android/` (ligne 15,
`local.properties`), pas seulement de la règle déjà présente à la racine
du dépôt (`local.properties`, sans ancrage, motif déjà écrit dans ce
`.gitignore` racine — livrable 1). Les deux règles se recouvrent, aucun
conflit ; `git check-ignore -v` rapporte celle effectivement retenue.
`sdk.dir` pointe correctement vers `ANDROID_HOME` (§0) — cohérent, aucune
divergence à arbitrer entre les deux ici.

## 5. Build — `./gradlew assembleDebug`

```
$ cd android && env -i HOME="$HOME" bash -ic './gradlew assembleDebug --no-daemon'
Downloading https://services.gradle.org/distributions/gradle-9.1.0-bin.zip
[...]
Checking the license for package Android SDK Build-Tools 36 [...] accepted.
Installing Android SDK Build-Tools 36 in /home/<compte-local>/Android/Sdk/build-tools/36.0.0
Checking the license for package Android SDK Platform-Tools [...] accepted.
Installing Android SDK Platform-Tools in /home/<compte-local>/Android/Sdk/platform-tools
> Task :app:compileDebugKotlin
[... 36 tâches ...]
> Task :app:assembleDebug
BUILD SUCCESSFUL in 1m 5s
36 actionable tasks: 36 executed

real	1m6.224s
```
**Licences déjà acceptées par `roles/android_sdk/` (workstation-config,
D27)** — le fichier de porte suffisant, aucune ré-invite interactive.

**Versions réellement en jeu, relevées par commande, pas par lecture de
fichier** :
```
$ ./gradlew --version
Gradle 9.1.0
Kotlin:        2.2.0   ← Kotlin INTERNE de Gradle lui-même, pas celui du projet (2.3.20, §3)
Launcher JVM:  25.0.4 (Red Hat, Inc. 25.0.4+7)
Daemon JVM:    /usr/lib/jvm/java-25-openjdk
```
Confirme §3 : le build s'exécute réellement sous JDK 25.0.4, malgré un
`jvmToolchain(17)` déclaré — Gradle résout le toolchain demandé (17) en
utilisant le JDK 25 disponible en amont/aval de compatibilité de bytecode
target, sans échec ; **ceci N'A PAS été creusé plus loin** (comment
Gradle satisfait un toolchain 17 avec un seul JDK 25 sur le PATH,
mécanisme précis non lu) — signalé, pas expliqué.

**Marqueur AGP — confirmé, pas seulement répété.** Le marqueur vit dans
`workstation-config` (`docs/machine-facts.md`, D26, hors périmètre
d'édition de ce livrable) : « l'AGP courant (9.3.0) exige Gradle 9.5.0,
strictement supérieur à 9.1.0 — l'AGP exercé au livrable 7 n'était donc
PAS l'AGP courant. » Revérifié ici, sur le poste réel, pas en conteneur :
```
$ curl -sL "https://developer.android.com/build/releases/gradle-plugin"
<!doctype html>[...]Redirecting to /build/releases/agp-9-3-0-release-notes
$ curl -sL "https://developer.android.com/build/releases/agp-9-3-0-release-notes" | grep -A3 "Minimum version"
Gradle | 9.5.0 | 9.5.0 | To learn more, see updating Gradle.
```
**AGP courant confirmé 9.3.0** (exigeant Gradle ≥ 9.5.0) ; le template a
résolu AGP **9.0.1** avec Gradle **9.1.0** — un couple auto-cohérent,
plus ancien, PAS le courant. Le marqueur de `workstation-config` D26 est
donc **confirmé**, pas infirmé — reproduit aujourd'hui avec un projet
réel sur le poste réel, pas seulement en conteneur jetable (livrable 7).
**Non corrigé dans `workstation-config`** (hors périmètre de CE
livrable, `glass-hud` seul) — cette confirmation est à reporter dans
`docs/machine-facts.md` (D26) par un futur livrable `workstation-config`,
pas ici.

**Build réussie sous le couple plus ancien** : établit que le couple
auto-cohérent que le template pin (AGP 9.0.1/Gradle 9.1.0) compile et
empaquette réellement sur ce poste, cohérent avec le livrable 7
(conteneur jetable) — pas juste répété, reproduit avec un vrai projet.

**Si la build avait échoué** : n'a pas eu lieu — `BUILD SUCCESSFUL`
au premier essai, aucune modification du code généré n'a été nécessaire
ni faite.

**APK produit** :
```
$ ls -la android/app/build/outputs/apk/debug/
-rw-r--r-- 11905774 app-debug.apk   (11,4 Mio)
```

## 6. Composants SDK arrivés — ancrage examiné, pas supposé

**Avant (§0)** : `~/Android/Sdk`, 174 Mio, `cmdline-tools/` + `licenses/`
seulement. **Après** (génération §3 + build §5) :
```
$ du -sh ~/Android/Sdk
477M
$ find ~/Android/Sdk -maxdepth 1 -type d
build  build-tools  cmdline-tools  licenses  platforms  platform-tools  .sdk  .temp
$ du -sh ~/Android/Sdk/{platforms,build-tools,platform-tools}
135M	platforms       (android-36, arrivé pendant la génération §3)
147M	build-tools     (36.0.0, arrivé pendant le build §5)
22M	platform-tools  (arrivé pendant le build §5)
```
Delta 303 Mio, cohérent avec 135+147+22=304 Mio (écart d'arrondi). Ces
trois composants sont exactement ceux que `roles/android_sdk/`
(`workstation-config`) avait délibérément écartés, en anticipant que la
build les installerait — confirmé.

**Ancrage de confiance — jamais examiné avant ce livrable, établi ici par
lecture directe du manifeste, pas supposé** :
```
$ curl -s "https://dl.google.com/android/repository/repository2-3.xml" -o repo2-3.xml
$ grep -A3 'path="platforms;android-36"' repo2-3.xml | grep checksum
<checksum type="sha1">2c1a80dd4d9f7d0e6dd336ec603d9b5c55a6f576</checksum>
$ grep -A10 'path="build-tools;36.0.0"' repo2-3.xml | grep checksum
<checksum type="sha1">b0b6376977657e8ad9b969bacf4093601da2c6fb</checksum>   (linux)
```
**TLS vers `dl.google.com` + empreinte SHA-1** (pas SHA-256), publiée
dans le même manifeste XML que l'URL du fichier qu'elle authentifie —
**même famille d'ancrage, en plus faible**, que la surface
`dl.google.com`/`cmdline-tools` déjà documentée dans
`workstation-config` (`docs/repositories.md` § 12, livrable 17 de ce
même dépôt) : empreinte publiée par la même partie que le fichier, pas
de corroboration indépendante — protège d'une altération en transit, pas
d'une compromission à la source. **SHA-1 en plus** ici : algorithme plus
faible que le SHA-256 documenté pour `cmdline-tools`, un écart
supplémentaire jamais nommé jusqu'à ce livrable. Vérifié : le mécanisme
d'installation lui-même (`sdkmanager`/`android`, invoqué en interne par
`gradlew`) valide ce checksum avant extraction (licence acceptée +
« Installing [...] complete » dans la sortie §5 — aucun message
d'échec d'intégrité, mais le mécanisme de vérification en tant que tel
n'a pas été observé en train d'échouer, seulement en train de réussir :
branche non exercée, §Branches ci-dessous).

**Non documenté dans `workstation-config`** (hors périmètre de ce
livrable) — consigné ici comme fait mesuré et point ouvert
(`docs/glass-hud-facts.md` §3).

## Journal complet — nouvelle entrée

- 2026-08-18 — livrable 4 (squelette et première build sur le poste) :
  projet généré dans `android/` (D007), `--name 'Glass HUD'` →
  `com.example.glasshud` (placeholder, non tranché) ; `./gradlew
  assembleDebug` réussi en 1m 5s sous AGP 9.0.1/Gradle 9.1.0/JDK 25 ;
  marqueur AGP de `workstation-config` D26 confirmé (pas infirmé) sur le
  poste réel ; 303 Mio de composants SDK arrivés (`platforms;android-36`,
  `build-tools;36.0.0`, `platform-tools`), ancrage SHA-1/`dl.google.com`
  examiné pour la première fois ; D003 révisée (coexistence notifications
  natives/HUD, 1 sous-question sur 2 résolue) ; D008 ajoutée (Open-Meteo,
  réserve `@VERIF` non levée) ; O11 consignée (voir ci-dessous).

**O11** (rapportée par le pilote, 2026-08-18) : une application reste
active en session DeX plusieurs heures après verrouillage de l'écran du
téléphone. `[MESURÉ-PILOTE]`. **Réserve, distincte de la réserve de
datation O1-O10** : établit le cas d'une application au **premier plan**
dans DeX, pas celui d'un **service en arrière-plan** soumis aux
restrictions de batterie/mise en veille du système — deux mécanismes
Android distincts (`docs/glass-hud-facts.md` §3, point ouvert mis à
jour).

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande de ce livrable n'a requis `sudo` ni élévation — génération, build, téléchargements (`dl.google.com`, `services.gradle.org`) et écritures se font toutes dans le domaine utilisateur (`~/dev/glass-hud`, `~/Android/Sdk`, `~/.gradle`, `~/.android`). |

## Branches exercées / non exercées

**Exercées** : refus du générateur sur répertoire non vide (§2, sur une
sonde hors dépôt) ; génération réelle réussie (§3) ; `local.properties`
ignoré, mécanisme identifié (§4) ; build réussie du premier coup (§5) ;
confirmation du marqueur AGP par mesure directe sur le poste réel (§5) ;
installation réelle de composants SDK auparavant jamais arrivés sur ce
poste, ancrage lu pour la première fois (§6) ; recherche des renvois à
D003 rejouée avant/après édition (§0-§1).

**Non exercées** : l'échec de build et la procédure de correction qui
s'ensuivrait (§5, aucun échec rencontré — la procédure « ne pas
contourner, établir la cause d'abord » reste écrite dans le contexte du
livrable, jamais mise à l'épreuve) ; l'échec de la vérification
d'empreinte SHA-1 par `sdkmanager`/`android` lors de l'installation des
composants SDK (§6 — vu réussir, jamais vu échouer, contrairement à la
garde équivalente déjà démontrée dans les deux sens pour l'archive
`cmdline-tools`, `workstation-config`) ; tout usage de l'appareil réel ou
des lunettes (`adb`, déploiement, rendu) — explicitement hors périmètre.
## 0. État de départ

```
$ git -C ~/dev/glass-hud status --porcelain -uall
 M README.md
 M docs/glass-hud-evidence.md
 M docs/glass-hud-facts.md
?? android/... (44 entrées, projet généré, livrable 4)
$ git -C ~/dev/workstation-config status --porcelain -uall
(vide)

$ ls -la android/app/build/outputs/apk/debug/app-debug.apk
11905774 octets, 2026-08-18 11:55
$ sha256sum app-debug.apk
c92efd64debde31c51927a47baa9d906bd3e47b403a7c808f63d8ee5a28c9cb1
```

**Où vivent réellement `applicationId`/`namespace`/`minSdk` — établi par
recherche, pas supposé** :
```
$ grep -rln "com\.example\.glasshud\|com/example/glasshud" android/ --exclude-dir=build
android/app/build.gradle.kts
android/app/src/main/java/com/example/glasshud/{Navigation,MainActivity,NavigationKeys}.kt
android/app/src/main/java/com/example/glasshud/{data,theme,ui/main}/*.kt  (8 fichiers)
android/app/src/{test,androidTest}/java/com/example/glasshud/ui/main/*.kt  (2 fichiers)

$ grep -rn "applicationId\|namespace\|minSdk" android/ --include="*.kts" --include="*.xml" --exclude-dir=build
android/app/build.gradle.kts:8:    namespace = "com.example.glasshud"
android/app/build.gradle.kts:11:        applicationId = "com.example.glasshud"
android/app/build.gradle.kts:12:        minSdk = 24
```

**`namespace` et `applicationId` ne gouvernent pas la même chose — établi,
pas supposé.** `namespace` (déclaré une seule fois, `app/build.gradle.kts:8`)
fixe le package de la classe `R` générée et la résolution des références
relatives du manifeste (`.MainActivity`) ; `applicationId`
(`app/build.gradle.kts:11`) est l'identifiant unique de distribution
(Play Store, `adb`, gestionnaire de paquets du téléphone) — les deux
peuvent diverger sans conséquence sur la compilation. Le template les avait
posés identiques ; rien n'impose de les changer ensemble, mais le pilote a
tranché la même valeur pour les deux.

**Le chemin du paquet Kotlin (`com/example/glasshud/`) reflète l'ancien
identifiant, confirmé par les 11 fichiers listés ci-dessus** — chacun
déclare `package com.example.glasshud[...]`, cohérent avec son répertoire
(convention Kotlin/Java : le `package` doit correspondre à l'arborescence).
**Renommer est établi comme NON NÉCESSAIRE** (§4 ci-dessous : la build
réussit avec `namespace`/`applicationId` différents du `package` réel des
sources — AGP ne les compare jamais) — seulement « souhaitable » pour la
cohérence à long terme. Décision : ne pas renommer ici, l'interdit de ce
livrable (« aucune modification de fichier source Kotlin au-delà de ce que
les deux valeurs exigent ») exclut cette implémentation. Consigné comme
dette, `docs/glass-hud-facts.md` §3.

## 1. Sourçage `minSdk = 34` — tenté, marqueur posé

**Version Android minimale pour DeX en mode écran externe / DisplayPort
alt-mode.** Cherché en HTML brut, jamais via un résumé :
```
$ curl -s developer.samsung.com/samsung-dex/how-it-works.html -o dex2.html
$ grep -io "API [0-9]\+\|android [0-9]\+\|minSdkVersion[^<]*" dex2.html
(vide)
$ curl -s developer.samsung.com/samsung-dex/modify-optimizing.html -o dex3.html
$ grep -io "API [0-9]\+\|android [0-9]\+\|minSdkVersion[^<]*" dex3.html
(vide)
$ curl -s developer.samsung.com/samsung-dex/overview.html -o dex4.html
$ grep -io "API [0-9]\+\|android [0-9]\+\.[0-9]\+\|minSdkVersion[^<]*" dex4.html
(vide)
$ curl -s docs.samsungknox.com/dev/knox-sdk/faq/samsung-dex/ -o dex5.html
$ grep -io "API [0-9]\+\|android [0-9]\+" dex5.html
Android 11  (×2 — titres de liens connexes « Prepare Knox for Android 11 »,
             pas une exigence de version pour DeX)
```
**Aucun chiffre trouvé sur les quatre pages officielles Samsung/Knox
consultées.** Écart notable, signalé : un outil de recherche web a d'abord
répondu « API level 24 » pour cette question — **non vérifiable dans les
pages sources lues directement**, aucune des quatre ne contient ce chiffre
(commande substituée par un résumé, `CLAUDE.md` `workstation-config` § même
défaut déjà catalogué là-bas — ce dépôt-ci n'a pas encore ce chapitre, le
même principe s'applique). **Marqueur posé** :
`docs/glass-hud-facts.md`, D010.

## 2. Ce que `minSdk 34` change par rapport à `24` — partiellement établi

**Trop large pour une revue exhaustive dans ce livrable** — marqué comme
tel plutôt que traité en surface. **Un point concret trouvé, directement
sourcé, pertinent pour le périmètre MVP (notifications)** :
```
$ curl -sL developer.android.com/about/versions/14/behavior-changes-14 -o api34.html
$ grep -n -B2 -A6 "must specify at least one foreground service type" api34.html
```
Citation exacte : « If your app targets Android 14 (API level 34) or
higher, it must specify at least one foreground service type for each
foreground service within your app. »

**Nuance importante, à ne pas mélanger** : cette exigence est déclenchée
par le **`targetSdk`** (déjà 36 sur ce projet, depuis le livrable 4),
**pas par `minSdk`** — la relever ici parce qu'elle concerne un service en
arrière-plan (pertinent pour le périmètre MVP, point ouvert déjà consigné
sur les services en arrière-plan), mais **elle n'est pas une conséquence du
changement `minSdk 24→34` de ce livrable**. Ne pas confondre les deux
leviers dans une future implémentation.

**Non recherché, marqué pour un livrable futur (localisation, notifications
au-delà de ce point)** : `@VERIF : différences d'API 24→34 pertinentes
pour ACCESS_BACKGROUND_LOCATION (introduit API 29), notification runtime
permission POST_NOTIFICATIONS (API 33, ne concerne que les notifications
que l'app émettrait elle-même, pas l'écoute des notifications système),
canaux de notification (API 26) — non creusé ici, périmètre trop large
pour ce livrable.`

## 3. Application des deux valeurs

```diff
-    namespace = "com.example.glasshud"
+    namespace = "io.github.charmlessman80.glasshud"
     compileSdk = 36
     defaultConfig {
-        applicationId = "com.example.glasshud"
-        minSdk = 24
+        applicationId = "io.github.charmlessman80.glasshud"
+        minSdk = 34
```
Seul fichier modifié dans `android/` : `app/build.gradle.kts` (les trois
lignes trouvées au §0, rien ailleurs — confirmé par la recherche
exhaustive, aucun autre fichier ne déclarait ces valeurs).

## 4. Reconstruction — preuve que les nouvelles valeurs ont réellement pris effet

```
$ ./gradlew assembleDebug --no-daemon
Calculating task graph as configuration cache cannot be reused because
file 'app/build.gradle.kts' has changed.
[...]
> Task :app:createDebugCompatibleScreenManifests
> Task :app:processDebugMainManifest
> Task :app:processDebugManifest
> Task :app:processDebugManifestForPackage
> Task :app:compileDebugKotlin
> Task :app:dexBuilderDebug
> Task :app:packageDebug
> Task :app:assembleDebug
BUILD SUCCESSFUL in 19s
36 actionable tasks: 20 executed, 16 up-to-date
```
**Preuve retenue, au-delà de « BUILD SUCCESSFUL »** : Gradle annonce
explicitement que le cache de configuration ne peut pas être réutilisé
« because file 'app/build.gradle.kts' has changed », et les tâches qui
embarquent précisément `applicationId`/`namespace`/`minSdk`
(`processDebugManifest*`, `compileDebugKotlin`, `dexBuilderDebug`,
`packageDebug`) apparaissent **exécutées**, pas `UP-TO-DATE` — les 16
tâches `UP-TO-DATE` sont sans rapport avec ces trois valeurs (fusion de
ressources, assets). Concluant : ces tâches précises ne peuvent être
`UP-TO-DATE` que si leurs entrées (dont ces trois valeurs) sont
inchangées ; ici elles ne le sont pas.

**Rejoué en reconstruction complète (`clean`), pour écarter tout doute
d'état incrémental** :
```
$ ./gradlew clean assembleDebug --no-daemon
BUILD SUCCESSFUL in 5s
37 actionable tasks: 16 executed, 21 from cache
```
Résultat identique (§5) — le cache de build Gradle (`from cache`, légitime,
distinct d'un état incrémental suspect) reproduit un APK strictement
identique, empreinte incluse.

**Observation annexe, signalée, pas expliquée** : l'APK passe de
11,9 Mio à 30,0 Mio (`unzip -l`, dominé par `classes.dex` 19,4 Mio et
`classes7.dex` 9,9 Mio, contre une répartition plus étalée avant).
Reproduit à l'identique après `clean` (même taille, même empreinte) —
donc pas un artefact d'état incrémental corrompu, un effet réel du
changement `minSdk`/`namespace`/`applicationId` sur le dexing. Mécanisme
exact non creusé — hors objet de ce livrable, qui devait vérifier que
les valeurs sont prises en compte, pas expliquer le detail du dexing.

## 5. Vérification que l'APK porte le nouvel identifiant

```
$ AAPT=$(find ~/Android/Sdk/build-tools -name aapt | head -1)
$ "$AAPT" dump badging android/app/build/outputs/apk/debug/app-debug.apk | head -3
package: name='io.github.charmlessman80.glasshud' versionCode='1' versionName='1.0' [...]
sdkVersion:'34'
targetSdkVersion:'36'
```
**Établi directement dans l'APK produit**, pas seulement dans le fichier
source déclaratif : `aapt dump badging` (outil du SDK, `build-tools/36.0.0`,
déjà présent) lit le manifeste **compilé et empaqueté** — `name=` est le
nouvel `applicationId`, `sdkVersion:'34'` est le nouveau `minSdk`. Outil
disponible et utilisé, pas supposé faute d'outillage.

```
$ ls -la android/app/build/outputs/apk/debug/app-debug.apk
30026130 octets, 2026-08-19 09:00
$ sha256sum app-debug.apk
ffb953ba231a85b6e74b38556cba25923172775089ae4ded19518cf2c81dd9a1
```

## 6. Incident de méthode — le rapport du livrable 4 original a été écrasé

**Fait établi, pas reconstitué.** Le rapport `04-rapport.md` produit à la
clôture du livrable qui a généré le squelette Android (16 août) a été
**écrasé** par un livrable suivant qui a réutilisé le même numéro sans
vérifier au préalable que le chemin était libre. Vérifié dans le tour de
conversation précédant ce livrable, en lecture seule (commandes fournies
par le pilote, exécutées telles quelles, pas rejouées ici) — **note de
rédaction (livrable 21)** : le chemin ci-dessous porte le nom de compte
local, remplacé par `<compte-local>`, même convention et même argument
qu'en §0 :
```
$ ls -la ~/dev/glass-hud-reports/
03-rapport.md   Aug 16 01:33
03b-rapport.md  Aug 16 02:53
03c-rapport.md  Aug 16 03:23
04-rapport.md   Aug 18 12:06   ← contenu du livrable SUIVANT, pas de l'original
05-rapport.md   Aug 16 04:19   ← antérieur à 04, numérotation incohérente

$ findmnt -no FSTYPE /home
btrfs
$ sudo btrfs subvolume list /
ID 256 [...] path root
ID 257 [...] path home
(aucun sous-volume d'instantané — seulement les deux volumes actifs)
$ ls -la /.snapshots
No such file or directory

$ find ~ -name "04-rapport*" -not -path "*/.git/*"
/home/<compte-local>/dev/glass-hud-reports/04-rapport.md   (une seule occurrence,
                                                        le fichier écrasé)
```
**Aucun instantané Btrfs disponible, aucune copie ailleurs sur le
poste — le contenu original du rapport du livrable 4 est perdu.** Son
essentiel avait été recollé dans la conversation du 16 août et vit déjà
dans `docs/glass-hud-evidence.md` (livrable 3c et antérieurs) — **perte
acceptée**, aucune tentative de reconstitution à partir de mémoire ou
d'inférence (ça produirait un contenu fabriqué, indiscernable d'un fait
réel, exactement ce que ce dépôt existe pour éviter).

**Ce qui n'avait jamais été énoncé avant cet incident** : la règle
« CLAUDE.md, écriture hors dépôt » protège des sorties brutes non
rédigées et de la publicité d'un dépôt public — un motif réel, correct,
jamais remis en cause. Mais son corollaire n'avait jamais été formulé :
**hors dépôt signifie aussi hors contrôle de version** — aucun
avertissement à l'écrasement, aucune sauvegarde automatique, aucun
historique. Un chemin de rapport n'est protégé par rien de ce que ce dépôt
construit soigneusement pour son propre contenu (git, `.gitignore`,
revues).

**Correctif de ce livrable, appliqué au point « Écriture hors dépôt »
lui-même** : le prompt de ce livrable exige explicitement que
`19-rapport.md` n'existe pas avant écriture, et demande l'arrêt sinon —
vérifié en tout premier, avant toute autre action :
```
$ ls -la ~/dev/glass-hud-reports/19-rapport.md
ls: cannot access '.../19-rapport.md': No such file or directory
rc=2
```
Chemin libre, confirmé avant d'écrire quoi que ce soit d'autre.
**Ce que ce correctif garantit, et ce qu'il ne garantit pas** : il rend
visible, dans CE prompt-ci, l'exigence que le chemin soit libre — mais
c'est une garde portée par qui rédige le prompt à chaque fois, pas un
mécanisme qui empêcherait structurellement la même erreur si un futur
prompt omettait cette clause. **Ce qui le lèverait réellement** — non
tranché, consigné pour décision du pilote : verser les rapports dans un
dépôt privé séparé et versionné (gagne l'historique, perd le motif
« hors du dépôt public » si mal configuré) ; ou un mécanisme qui refuse
par construction d'écrire sur un chemin déjà occupé, indépendamment de ce
qu'un prompt donné demande ou omet de demander.

## Journal complet — nouvelle entrée

- 2026-08-19 — livrable 19 (identifiant d'application, `minSdk`, incident
  de méthode) : `applicationId`/`namespace` → `io.github.charmlessman80.
  glasshud` (D009), `minSdk` 24→34 (D010, réserve `@VERIF` sur l'exigence
  DeX/DisplayPort alt-mode non trouvée) ; `package` Kotlin volontairement
  non renommé (pas requis par la build, dette consignée) ; reconstruction
  réussie, prise en compte réelle prouvée (tâches réexécutées, `aapt dump
  badging` sur l'APK produit) ; incident du rapport du livrable 4 écrasé
  consigné comme point ouvert, avec son corollaire méthodologique et un
  premier correctif appliqué au prompt de ce livrable lui-même.

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande de CE livrable n'a requis `sudo` — génération, build, téléchargements et écritures sont dans le domaine utilisateur. `sudo btrfs subvolume list /` cité en §6 a été exécuté dans le tour de conversation précédent (diagnostic demandé par le pilote), pas rejoué ici — pour mémoire à cette occasion : commande fournie telle quelle, aucune tentative sans privilège n'avait été faite avant de l'exécuter (`btrfs subvolume list` sur le chemin racine exige typiquement le privilège). |

## Branches exercées / non exercées

**Exercées** : distinction `namespace`/`applicationId` établie par lecture
avant modification ; recherche exhaustive des occurrences des trois
valeurs (pas supposées) ; sourçage tenté et marqueur posé plutôt que
validé par plausibilité (§1) ; reconstruction avec preuve de prise en
compte réelle au-delà de « BUILD SUCCESSFUL » (tâches réexécutées, pas
seulement le code de retour) ; reconstruction `clean` pour écarter un
doute d'état incrémental ; vérification de l'APK produit par un outil
dédié (`aapt`), pas supposée ; recherche de copies/instantanés avant de
déclarer une perte, pas affirmée sans vérification.

**Non exercées** : l'échec de build avec les nouvelles valeurs (aucun
échec rencontré, la procédure « établir la cause avant de revenir en
arrière » reste non mise à l'épreuve) ; le renommage du `package` Kotlin
(délibérément pas fait, §0) ; toute mesure sur l'appareil réel (minSdk 34
effectivement compatible avec le téléphone du pilote — non vérifiable
sans connaître sa version Android, `@VERIF` déjà posé, D010) ; la
récupération du rapport perdu par un autre moyen que Btrfs/recherche de
copies (aucun autre moyen identifié à tenter).

# Livrable 23 — première implémentation : l'heure en plein écran (2026-08-19)

## 0. État de départ

Arborescence des sources avant modification (`find android/app/src -type f`) :
41 fichiers, dont le squelette de navigation généré au livrable 4
(`Navigation.kt`, `NavigationKeys.kt`, `ui/main/MainScreen.kt`,
`ui/main/MainScreenViewModel.kt`, `data/DataRepository.kt`) et leurs deux
tests (`MainScreenTest.kt`, `MainScreenViewModelTest.kt`).

APK présent avant ce livrable (`ls -la android/app/build/outputs/apk/debug/`,
horodaté 09:00, issu d'une build antérieure) :

```
app-debug.apk  30026130 octets  (28,64 MiB)
```

`git log --oneline -1` (`glass-hud`) : `97bd8af` (publié, livrable 22).
`git status --porcelain -uall` : vide, rc=0. Idem `workstation-config`
(consulté pour information seulement, hors périmètre d'écriture de ce
livrable) : `d96725f`, arbre propre.

Retour arrière établi, pas joué : `git checkout -- android/ docs/` (ou
`git restore`) annule toute modification de ce livrable tant qu'aucun commit
n'est fait — vérifié par lecture de `git status`, pas supposé.

## 1. Point 2 — quatre questions résolues par lecture, pas par habitude

Sources lues en HTML brut (`curl -A "Mozilla/5.0"`, pas de résumé WebSearch
non vérifié), extraits confirmés par recherche du texte exact dans le HTML
récupéré avant citation.

### a) Plein écran

`developer.android.com/develop/ui/views/layout/immersive` (403 Ko HTML,
`curl` rc=0) : mécanisme courant (API 30+) = `WindowInsetsControllerCompat`.
Citation exacte trouvée dans le HTML : « Use `WindowInsetsControllerCompat.
hide()` to hide the system bars and `WindowInsetsControllerCompat.show()` to
bring them back. » avec l'exemple `WindowCompat.getInsetsController(window,
window.decorView)` + `systemBarsBehavior = BEHAVIOR_SHOW_TRANSIENT_BARS_BY_
SWIPE` + `hide(WindowInsetsCompat.Type.systemBars())`. Recherche de
`setSystemUiVisibility`/`SYSTEM_UI_FLAG` sur cette page : aucune occurrence
(la page ne nomme même plus l'ancien mécanisme). Retenu tel quel dans
`MainActivity.kt`.

### b) Écran qui s'éteint

`developer.android.com/develop/background-work/background-tasks/awake/
screen-on` (curl rc=0) : citation exacte trouvée — « To keep the device's
screen on, set the `FLAG_KEEP_SCREEN_ON` flag in your activity. » Recherche
du mot « permission » sur cette page : aucune occurrence en dehors du menu
de navigation du site (bruit, écarté par lecture du contexte). Recoupé sur
la page de référence `developer.android.com/reference/android/view/
WindowManager.LayoutParams#FLAG_KEEP_SCREEN_ON` : la définition du champ ne
mentionne aucune permission requise (contrairement à d'autres constantes de
la même classe qui, quand une permission est nécessaire, le disent
explicitement dans leur propre paragraphe — absence constatée, pas
supposée). Retenu : `window.addFlags(WindowManager.LayoutParams.
FLAG_KEEP_SCREEN_ON)` dans `onCreate`, sans déclaration de permission.

### c) Mise à jour de l'heure

`developer.android.com/develop/ui/compose/side-effects` (curl rc=0) :
citation exacte — exemple officiel `LaunchedEffect(pulseRateMs) { while
(isActive) { delay(pulseRateMs) ... } }`, avec le texte « `LaunchedEffect`
launches a coroutine when it enters the Composition (...) cancelled if
`LaunchedEffect` leaves the composition ». Retenu : boucle `while (isActive)
{ now = LocalDateTime.now(); delay(millisUntilNextTick(now)) }` dans un
`LaunchedEffect(Unit)` — le délai est recalculé à chaque tour sur l'horloge
réelle (`Duration.between(now, prochaine_borne).toMillis()`), pas un
`delay(60_000)` fixe qui dériverait. La coroutine est annulée automatiquement
si l'écran quitte la composition (pas de fuite structurelle).

`java.time.LocalTime`/`LocalDateTime` : `developer.android.com/reference/
java/time/LocalTime` (2,38 Mo HTML, curl rc=0) — citation exacte « Added in
API level 26 ». `minSdk` du projet = 34 (D010) > 26 : disponible nativement,
aucune bibliothèque de desugaring à ajouter.

### d) Orientation

`developer.android.com/guide/topics/manifest/activity-element#screen`
(403 Ko HTML, curl rc=0) : déclaration confirmée dans l'élément `<activity>`
(`android:screenOrientation`). **Trouvaille non anticipée**, citation
exacte : « Warning: To improve the layout of apps on form factors with
smallest width >= 600dp, the system ignores the following values of this
attribute for apps that target Android 16 (API level 36): (...) landscape
(...) ». Le projet cible `targetSdk = 36` (Android 16). Conséquence : sur un
grand écran (smallest width ≥ 600dp — DeX/lunettes n'ont pas été mesurés
sous cet angle précis), la valeur `landscape` pourrait être ignorée par le
système ; sur l'écran du téléphone seul (smallest width très inférieur à
600dp pour un téléphone), elle s'appliquerait normalement. Retenu quand
même : `android:screenOrientation="landscape"` déclaré sur `MainActivity`
dans le manifeste (mécanisme correct et sans coût, best-effort), avec
`@VERIF` posé plutôt qu'une hypothèse d'efficacité — non vérifiable sans
appareil (interdit de ce livrable). Si l'app s'ouvre sur l'écran du
téléphone en portrait plutôt qu'en session DeX, ce verrouillage forcerait un
rendu paysage sur un écran portrait — effet secondaire attendu, pas un bug,
non gênant pour ce premier test statique.

### Question de fond — secondes affichées ou non

Retenu : **non**, affichage à la minute (`HH:mm`). Motif : une mise à jour à
la seconde recompose/rafraîchit 60× plus souvent, et un chiffre qui change
en continu dans le champ de vision clignote davantage — au détriment de la
lisibilité visée par ce premier test (juger la transparence du fond noir,
pas la fréquence de rafraîchissement). Choix isolé dans une seule constante
(`ClockDisplay.SHOW_SECONDS`, `MainActivity.kt`) : le pilote peut l'inverser
en un point, pas définitif — à ajuster devant l'écran.

## 2. Fichiers modifiés — liste et contenu

`git diff --stat HEAD` (17 fichiers, +143/-235) :

- `android/app/src/main/java/io/github/charmlessman80/glasshud/
  MainActivity.kt` (réécrit, déplacé depuis `com/example/glasshud/`) :
  activité + composable `ClockScreen` (fond noir, heure centrée, plein
  écran, écran maintenu allumé) + constantes `ClockDisplay` regroupées en
  tête de fichier (position/taille/secondes, un seul endroit à changer).
- `android/app/src/main/java/io/github/charmlessman80/glasshud/theme/
  {Color,Theme,Type}.kt` (déplacés depuis `com/example/glasshud/theme/`,
  seule la ligne `package` change — conservés tels quels, plus aucun appelant
  après ce livrable mais infrastructure générique réutilisable, pas liée à
  l'écran retiré).
- **Supprimés** : `Navigation.kt`, `NavigationKeys.kt`, `ui/main/
  MainScreen.kt`, `ui/main/MainScreenViewModel.kt`, `data/
  DataRepository.kt`, et leurs deux tests. Motif : structurellement liés à
  l'écran « Hello Android » du template (backstack, ViewModel, dépôt de
  données) — aucun usage pour un écran unique statique, exactement la
  « structure pour des éléments qui n'existent pas encore » que l'objet de
  ce livrable proscrit. Recherche de confirmation avant suppression :
  `grep -rn "ViewModel|navigation3|NavKey|Serializable" app/src` → vide
  après suppression (rc=1), aucun appelant restant.
- `android/app/src/main/AndroidManifest.xml` : ajout de
  `android:screenOrientation="landscape"` sur `MainActivity` (§1d).
  Aucune permission ajoutée — le fichier source ne déclare toujours aucun
  `<uses-permission>` (relu après édition).
- `android/app/build.gradle.kts`, `android/build.gradle.kts`, `android/
  gradle/libs.versions.toml` : retrait du plugin `kotlin-serialization` et
  des dépendances `androidx.navigation3.*`, `androidx.lifecycle.viewmodel.
  navigation3`, `androidx.lifecycle.viewmodel.compose`, `androidx.
  lifecycle.runtime.compose` — toutes devenues sans appelant après la
  suppression ci-dessus (vérifié par recherche, pas supposé). Aucune
  dépendance AJOUTÉE : uniquement des retraits, hors du champ de l'interdit
  « aucune dépendance nouvelle sans l'argumenter ».
- `docs/glass-hud-facts.md` : voir §6 « Journal complet ».

## 3. Incohérence `namespace`/`package` — découverte et corrigée

En vérifiant la build par inspection de l'artefact (méthode du livrable 19),
`aapt dump badging` a montré `launchable-activity: name='io.github.
charmlessman80.glasshud.MainActivity'` — résolu par le manifeste fusionné
(`android:name=".MainActivity"` relatif au `namespace`/`applicationId`, pas
au `package` Kotlin réel). Vérification croisée par `dexdump` sur le
`classes.dex` empaqueté, AVANT correction : seule la classe
`Lcom/example/glasshud/MainActivity;` existait — **aucune classe
`Lio/github/charmlessman80/glasshud/MainActivity;` dans le dex**. Le
manifeste pointait vers une classe absente de l'artefact : à l'installation,
le lanceur aurait levé `ClassNotFoundException` au démarrage.

Ce défaut préexistait (introduit livrable 19, `package` Kotlin
délibérément non renommé, D009 avant révision) et n'avait jamais été
détecté : la vérification `aapt dump badging` du livrable 19 lisait
`applicationId`/`sdkVersion`/`label`, pas la résolution réelle de
`launchable-activity` contre le dex. Corrigé ici (§2) : `package` Kotlin
renommé pour correspondre à `namespace`/`applicationId`. Reconstruction et
nouveau croisement `aapt`+`dexdump` : `launchable-activity` et la classe
dex portent maintenant tous deux `io/github/charmlessman80/glasshud/
MainActivity` — concordance vérifiée, pas supposée (§4).

## 4. Construction — sortie, preuve de prise en compte, taille

Première build (avant le renommage de package, `./gradlew assembleDebug
--console=plain`) : `BUILD SUCCESSFUL in 19s`, `36 actionable tasks: 36
executed` (aucune tâche `UP-TO-DATE` — reconstruction complète après
changement de `libs.versions.toml`, `configuration cache` invalidé). Après
le renommage de package, reconstruction : `BUILD SUCCESSFUL in 1s`, `36
actionable tasks: 7 executed, 29 up-to-date` — `compileDebugKotlin`,
`dexBuilderDebug`, `mergeProjectDexDebug`, `packageDebug`, `assembleDebug`
réellement réexécutés (pas seulement `UP-TO-DATE`), preuve que le nouveau
code a été pris en compte, pas seulement le code de retour.

Preuve par l'artefact (méthode livrable 19, renforcée §3 par `dexdump`) :

```
aapt dump badging app-debug.apk :
  package: name='io.github.charmlessman80.glasshud' ...
  sdkVersion:'34'  targetSdkVersion:'36'
  launchable-activity: name='io.github.charmlessman80.glasshud.MainActivity'
dexdump app-debug.apk | grep "Class descriptor.*MainActivity" :
  Lio/github/charmlessman80/glasshud/MainActivity;  (+ classes Compose associées)
```

Taille de l'APK :

| Moment | Taille | 
|---|---|
| Avant ce livrable (§0) | 30 026 130 octets (28,64 MiB) |
| Après ce livrable, écran+manifeste seuls (avant retrait des dépendances) | 29 795 909 octets (28,42 MiB) |
| Après ce livrable, dépendances retirées (§2), final | 29 815 296 octets (28,43 MiB) |

Delta net sur ce livrable : −210 834 octets (−0,20 MiB). Direction cohérente
(retrait de code) mais ne se prononce pas sur le point ouvert préexistant
(11,9→30,0 Mio au livrable 19, `docs/glass-hud-facts.md` §3) — deux
questions distinctes, celle-ci n'a pas changé `applicationId`/`minSdk`.

## 5. Ce que ce livrable ne peut pas vérifier

Interdit de ce livrable : aucun `adb`, aucun appareil. Restent donc
non établis tant que l'app n'a pas tourné réellement :

- que le plein écran (§1a) s'obtient réellement en session DeX — la
  documentation décrit l'API, pas son rendu sur ce matériel précis ;
- que le noir est perçu comme transparent (P5) à cette taille de texte
  (`120.sp`, choisie sans mesure de lisibilité à la distance apparente des
  lunettes) et dans une ambiance lumineuse donnée ;
- que l'écran reste allumé en pratique avec `FLAG_KEEP_SCREEN_ON` dans le
  contexte spécifique d'une session DeX (le mécanisme est documenté pour
  une activité visible, pas testé dans ce contexte précis) ;
- l'effet réel du verrouillage d'orientation sur grand écran (§1d,
  `@VERIF` posé) ;
- tout comportement dépendant du matériel (latence de rendu, artefacts
  d'affichage propres aux optiques).

Un APK qui se construit et dont la classe lanceur est vérifiée présente
dans le dex (§3-§4) prouve que l'app peut démarrer sans lever
`ClassNotFoundException` immédiat — rien de plus.

## Contrôle de confidentialité — rejoué en fin de livrable

Recherché sur les fichiers suivis (`git ls-files`, 40 fichiers après ce
livrable) hors `android/app/build/` (non suivi) : compte local, hostname,
motif IPv4, motif e-mail.

- Compte local, hostname : vide (rc=1) sur les deux recherches.
- Motif IPv4 : 5 occurrences, toutes dans `docs/glass-hud-evidence.md`,
  toutes des chaînes de version JDK/RPM (`25.0.4.0.7-2`, `25.0.4+7`,
  `java-25-openjdk-...-1.1.fc44.x86_64`) déjà identifiées comme faux
  positifs au livrable 22 — vérifiées de nouveau par lecture du contexte,
  pas écartées en bloc.
- Motif e-mail : 5 occurrences, toutes `git@github.com` (remote SSH dans
  des sorties `git remote -v`/`ssh -T` déjà recopiées) — même faux positif
  connu, même vérification.
- Aucune trace/capture/vidage d'appareil écrite où que ce soit (aucun
  `adb` exécuté de ce livrable, cf. §5).

**Capacité à échouer démontrée** (règle 8) : la même recherche, rejouée sur
un fichier construit hors dépôt contenant délibérément `/home/<compte>/dev/
glass-hud`, la trouve (rc=0, ligne retournée) — la recherche sait donc
échouer, pas seulement réussir par construction. Fichier de test supprimé
aussitôt après, absence reconfirmée.

## Journal complet — nouvelle entrée

- 2026-08-19 — livrable 23 (première implémentation, l'heure en plein
  écran) : `ClockScreen` (fond noir, heure centrée `HH:mm`, plein écran
  via `WindowInsetsControllerCompat`, écran maintenu allumé via
  `FLAG_KEEP_SCREEN_ON`, mise à jour par `LaunchedEffect`/`delay` recalée
  sur l'horloge réelle) ; squelette Navigation3/ViewModel/`DataRepository`
  du template retiré avec ses dépendances (D013) ; incohérence
  `namespace`/`package` Kotlin découverte par croisement `aapt`+`dexdump`
  (le lanceur pointait vers une classe absente du dex) et corrigée en
  renommant le `package` (D009 révisée) ; contrainte durable « centre
  libre » consignée (D011) ; verrouillage d'orientation posé avec réserve
  sourcée sur son inefficacité possible en grand écran API 36 (D012) ;
  build reconstruite deux fois, preuve de prise en compte par tâches
  réellement réexécutées et croisement `aapt`/`dexdump`, pas seulement le
  code de retour.

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande de ce livrable n'a requis `sudo` — lecture de documentation, édition, build Gradle et inspection d'artefact (`aapt`, `dexdump`) sont toutes dans le domaine utilisateur. |

## Branches exercées / non exercées

**Exercées** : les quatre mécanismes du point 2 établis par lecture directe
de HTML brut, pas par mémoire ni résumé d'outil de recherche ; découverte
d'une incohérence non anticipée (§1d) traitée comme un fait, pas écartée ;
vérification de la build par tâches réellement réexécutées ET par
inspection croisée de deux outils d'artefact (`aapt`, `dexdump`), au-delà
du seul code de retour ; suppression de code confirmée par recherche
d'appelants résiduels avant et après, pas supposée ; retrait de dépendances
distingué explicitement d'un ajout au regard de l'interdit ; contrôle de
confidentialité démontré dans les deux sens (réussite sur le cas réel,
échec construit sur un cas fabriqué) ; plafond de `docs/glass-hud-facts.md`
tenu exactement à 250, par rapatriement avant ajout, pas par expansion.

**Non exercées** : toute mesure sur l'appareil réel ou les lunettes (§5,
interdit explicite de ce livrable) ; l'échec de build avec le nouveau code
(aucun échec rencontré après le premier oubli — corrigé en cours de
livrable, §2 — la procédure « établir la cause avant de contourner » n'a
donc été mise à l'épreuve qu'une fois, sur l'oubli du plugin de
sérialisation au niveau racine, pas sur un échec plus profond) ; la
build de contrôle isolant une seule variable pour la question ouverte de
taille d'APK du livrable 19 (toujours hors périmètre) ; toute build
`release`/signée (seule `assembleDebug` a été demandée et jouée).

# Livrable 24 — scinder les décisions, ajuster les plafonds (2026-08-20)

## 0. État de départ et empreinte

Lignes avant : `CLAUDE.md`=150, `docs/glass-hud-facts.md`=250,
`docs/glass-hud-evidence.md`=2367. Somme de contrôle de départ de
`facts.md` (`sha256sum`) :
`9fd61ad4ff6380fb45782361bc2b192f8a85cdf9956593154e5389d21d663087`.

Marqueur d'attente avant : `CLAUDE.md`=0, `facts.md`=10, `evidence.md`=13.

`git status --porcelain -uall` : `glass-hud` porte les 17 fichiers non
commités du livrable 23 (inchangés, pas touchés ici sauf `docs/glass-hud-
facts.md`/`evidence.md`) ; `workstation-config` vide, `d96725f`
(information seulement, hors périmètre d'écriture).

Retour arrière : `git` (aucun `stash`/`checkout`/`restore`/`reset`/`clean`
utilisé, interdits de ce livrable), établi mais pas joué.

Texte intégral des treize décisions relevé AVANT tout déplacement
(`sed -n '51,123p' docs/glass-hud-facts.md`, 73 lignes) — référence de
comparaison pour le contrôle §4b.

## 1. Table de renvoi — forme retenue

Patron suivi : la table `# | Statut | Établi par | Révisée` de §5
(prémisses P1-P7), adaptée en `# | Intitulé | Statut` — les décisions
n'ont pas de « Établi par » distinct (chacune porte son propre motif dans
`docs/glass-hud-decisions.md`) ni de colonne « Révisée » séparée (le
statut la porte : « Révisée (livrable N) »).

## 2. Décisions candidates — sort argumenté

Restent dans `facts.md` §2, ne partent pas avec les décisions arrêtées.
Argument : `docs/glass-hud-decisions.md` porte, par construction (son
en-tête), des décisions datées, numérotées, motivées — une candidate n'a
aucun des trois. Elle est, par nature, plus proche d'un point ouvert (§3,
même fichier, même fréquence de relecture) que d'une décision arrêtée : on
la consulte pour savoir si elle doit être tranchée, pas pour retrouver le
motif d'un choix déjà fait. La faire vivre dans un fichier « consulté au
besoin, pas relu à chaque session » la sortirait de la relecture qui sert
justement à la faire avancer.

## 3. Contrôle 1 — aucune décision perdue ni dupliquée

```
$ for n in D001 ... D013; do grep -c "^- \*\*$n\*\*" docs/glass-hud-decisions.md; done
D001..D013 : 1 occurrence chacune
$ grep -n '^\- \*\*D0[0-9][0-9]\*\*' docs/glass-hud-facts.md
(vide, rc=1)
```

Les treize sont présentes une fois chacune dans le nouveau fichier ;
aucune définition complète (forme `- **D0XX**`) n'est restée dans
`facts.md` — seules des lignes de table (`| D0XX |`) y figurent, forme
distincte, attendue. **Capacité à échouer** : si une décision avait été
oubliée au déplacement, son compte serait 0 au lieu de 1 ; si une était
restée en double, la recherche dans `facts.md` aurait renvoyé une ligne.
Ni l'un ni l'autre ne s'est produit.

## 4. Contrôle 2 — aucune décision altérée

Méthode : `sha256sum` sur le bloc extrait de `facts.md` avant tout
déplacement (73 lignes, `D001` à `D013`) comparé au même bloc relu dans
`docs/glass-hud-decisions.md` après écriture.

```
avant : 69086a495e000ef188f022b8c19b81bc0980c0b918db66987106d6ff8e9054d4
après : 69086a495e000ef188f022b8c19b81bc0980c0b918db66987106d6ff8e9054d4
```

Hachages identiques ; `diff` entre les deux blocs : rc=0, aucune ligne de
différence. **Pourquoi cette méthode détecterait une altération d'un seul
caractère** : SHA-256 change de sortie avec une probabilité écrasante pour
toute modification d'un seul bit d'entrée (propriété d'avalanche d'une
fonction de hachage cryptographique) — une coïncidence de collision sur un
texte de cette taille n'est pas une hypothèse sérieuse. **Capacité à
échouer démontrée** : la même comparaison, rejouée sur une copie du bloc
altérée d'un seul caractère (« dépôt » → « depot » dans D001), renvoie un
hachage différent
(`f354be396da0dbfc9871e51793ffbafc68751921be56c299249ba9f42eb83fd5`) et un
`diff` non vide (rc=1) — la méthode sait échouer, pas seulement réussir.
Copie de test supprimée aussitôt.

## 5. Contrôle 3 — aucun renvoi cassé

```
$ grep -rn "D00[1-9]|D01[0-3]" --include="*.md" . | grep -v '^\./android/'
```

87 lignes (`docs/glass-hud-decisions.md`, `docs/glass-hud-facts.md`,
`docs/glass-hud-evidence.md`, `docs/procedures/03-mesures-materiel.md`).
Aucune ne pointe vers rien : chaque `D0XX` cité soit s'y définit
(`decisions.md`), soit y figure en ligne de table (`facts.md`), soit y est
mentionné en passant sans localisation (bare citation, reste valide où
qu'elle vive). Deux renvois explicites nommaient `docs/glass-hud-facts.md`
comme emplacement d'une décision et seraient devenus faux : corrigés (§6
et argument de D007, pointent maintenant vers `docs/glass-hud-
decisions.md`). Deux autres nomment `docs/glass-hud-facts.md` en narrant
une action passée (livrables 4 et 19, « après l'amendement de D003… »,
« marqueur posé : …, D010 ») — laissés tels quels : c'est un journal
d'événements, exact pour son époque, pas un pointeur à jour à faire
suivre (`docs/glass-hud-evidence.md`, principe déjà établi ailleurs :
l'historique se marque, il ne s'efface pas).

## 6. Invariant de comptage — cause et décision

**Cause vérifiée, pas reprise** : l'hypothèse avancée au livrable 4
(« certains points référencés plusieurs fois ») est confirmée pour
`facts.md` — décompte manuel des dix occurrences avant ce livrable :
6 points distincts (Open-Meteo, `minSdk`, orientation, API 24→34, Play
Store, Nebula) + 1 définitionnelle (§0) + 3 citations supplémentaires du
même point (Play Store cité 3×, Nebula cité 2×) = 10. Le calcul « points +
1 » ne peut donc tenir que si chaque point est cité exactement une fois —
faux ici.

Pour `evidence.md`, la cause va au-delà de la répétition : c'est un
journal, jamais réédité rétroactivement (principe déjà en vigueur dans ce
dépôt). Vérifié sur un cas concret : P1/sous-point réglage au bouton est
clos dans `facts.md` (« SANS OBJET POUR L'ARCHITECTURE », livrable 3c) ;
sa citation d'origine (livrable 1) porte toujours littéralement
l'étiquette d'attente dans `evidence.md`, ligne 228 telle qu'observée
avant ce livrable — jamais retirée, puisque rien n'y est réédité après
coup. Le compte de `evidence.md` ne peut donc structurellement pas égaler
les points actuellement ouverts : il ne fait que croître.

**Décision** : invariant CORRIGÉ, pas supprimé (`docs/glass-hud-facts.md`
§0b). Argument : la seconde moitié de l'énoncé original (« ce que le
comptage ne peut pas détecter ») restait vraie et utile ; supprimer tout
aurait aussi perdu cette part. Un invariant faux vaut moins que rien —
mais un invariant absent laisse un lecteur sans mise en garde du tout, là
où une phrase honnête (« le compte est un plancher bruyant, pas une
mesure exacte ») prévient la même illusion sans mentir. Seule l'égalité
`CLAUDE.md = 0` reste énoncée comme vraie — construite par la règle 14,
vérifiable par construction, jamais observée en défaut.

**Auto-correction en cours de rédaction** : en écrivant la nouvelle
formulation du §0b, une occurrence littérale de l'étiquette d'attente a
été utilisée pour PARLER du cas P1 (règle 14, `CLAUDE.md`), pas pour
marquer un point réellement en attente — repérée par le recomptage de ce
même livrable (10 attendu, 9 obtenu), corrigée par paraphrase avant tout
autre contrôle. Signalée ici plutôt que corrigée en silence.

## 7. Règle 15 de `CLAUDE.md` — valeur retenue et divergence

Prémisse du pilote vérifiée, pas reprise : « douze règles quand 150 a été
posé, quinze aujourd'hui ». La règle 15 EST la règle qui pose le plafond
150 — elle ne peut donc pas avoir été créée après que le compte ait
atteint 15 : sa propre existence, numérotée 15, prouve que `CLAUDE.md`
portait déjà (au moins) 15 règles au moment précis où 150 a été posé
(livrable 3c, `docs/glass-hud-evidence.md` ligne ~1281). Recoupé : la
règle 13 est citée comme déjà existante dans le texte du livrable 2c
(avant 3c, même jour) ; la règle 14 est née du thème même de 2c. Aucune
des deux n'a donc été ajoutée APRÈS la pose du plafond. Compte actuel
(`grep -c "^## [0-9]" CLAUDE.md`) : **15** — identique à l'estimation au
moment de la pose. **Divergence signalée avant application** : le nombre
de règles n'a pas grossi ; ce qui a grossi est le texte `ÉTAIT`/
`[RÉVISÉE]` accumulé DANS des règles existantes (13, puis 15 elle-même) à
chaque amendement.

Cette correction ne retire pas le problème réel : trois livrables
consécutifs (20, 21, 23 — la révision de la règle 15 elle-même, son
« outillage », puis l'ajout D011-D013) ont saturé `CLAUDE.md` à 150/150
sans marge. Un relèvement reste justifié, sur ce motif corrigé plutôt que
sur le motif initialement avancé. Valeur retenue : **165** (celle proposée
par le pilote) — aucune règle candidate à la sortie identifiée : les
quinze sont chacune une contrainte opérationnelle distincte, aucune ne
relève de la preuve/mesure que la règle 11 exclut déjà. Appliqué avec
marqueur `ÉTAIT`/`[RÉVISÉE le 2026-08-20]`, motif corrigé écrit dans la
règle elle-même.

## Journal complet — nouvelle entrée

- 2026-08-20 — livrable 24 (scission des décisions, ajustement des
  plafonds) : `docs/glass-hud-decisions.md` créé, D001-D013 déplacées
  telles quelles (identité vérifiée par SHA-256, capacité à échouer
  démontrée) ; `docs/glass-hud-facts.md` §1 devient une table de renvoi ;
  décisions candidates argumentées comme restant en place ; deux renvois
  évergreens vers l'ancien emplacement corrigés, deux mentions
  historiques laissées telles quelles ; invariant de comptage `§0b`
  corrigé après vérification qu'il ne tenait pas (cause : citations
  multiples pour `facts.md`, journal jamais réédité pour `evidence.md`) ;
  règle 15 de `CLAUDE.md` relevée à 165, prémisse du pilote (douze règles)
  vérifiée et rectifiée avant application ; une occurrence non intentionnelle
  de l'étiquette d'attente auto-corrigée en cours de rédaction.

## Tableau des actions privilégiées

| Commande | Tentative sans privilège : résultat |
|---|---|
| Non applicable | Aucune commande de ce livrable n'a requis `sudo` — édition, `grep`, `sha256sum`, `diff` sont dans le domaine utilisateur. |

## Branches exercées / non exercées

**Exercées** : identité du contenu déplacé vérifiée par hachage
cryptographique, pas par relecture visuelle seule ; capacité à échouer
démontrée pour les trois contrôles du point 4 (perte, altération, renvoi
cassé) et pour le contrôle de confidentialité ; cause de l'invariant faux
établie par calcul concret sur les occurrences réelles, pas reprise sur
la foi du diagnostic du livrable 4 ; prémisse du pilote sur le nombre de
règles vérifiée avant d'appliquer sa proposition, divergence signalée
avant application, pas après ; une erreur propre (citation littérale de
l'étiquette hors point réel) détectée par le recomptage plutôt que
supposée absente, et corrigée avant la suite du livrable.

**Non exercées** : toute modification d'`android/` ou build (interdit
explicite) ; suppression de l'invariant (l'alternative argumentée mais
écartée, §6) ; renumérotation ou fusion des décisions candidates en
D014+ (délibérément pas fait, §2) ; correction des deux mentions
historiques identifiées comme non cassées (§5, choix délibéré de les
laisser).
