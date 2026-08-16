# Procédure de mesure matérielle — livrable 3

## Réduction (livrable 3b) — ce qui a été retiré et pourquoi

M1 (moitié « affiche sans application dédiée »), M2 et M3 sont retirées de
ce document : des observations rapportées par le pilote le 2026-08-16, sur
un usage réel antérieur au projet, les règlent. Détail complet, citations et
étiquettes de provenance : `docs/glass-hud-evidence.md`, livrable 3b
(observations O1, O2, O5) ; statut à jour des prémisses correspondantes :
`docs/glass-hud-facts.md` §5.

- **M1 (moitié affichage)** — retirée. P1 (moitié « affiche sans app »)
  établie par O2.
- **M2** — retirée entièrement. P4 établie par O5.
- **M3** — retirée entièrement. P5 établie par O1, avec une réserve sur les
  conditions de mesure (niveau d'assombrissement, luminosité ambiante) non
  consignée par cette observation — réserve documentée dans
  `docs/glass-hud-facts.md` §5, pas rouverte ici comme manipulation : elle
  ne concerne qu'une future conception fine du contraste, pas une prémisse
  en attente de mesure.

## Réduction (livrable 3c) — M1' retirée

**M1'** (le sous-point de P1 sur le réglage par contrôle physique des
lunettes) est retirée à son tour. Motif : ce sous-point n'était intéressant
que comme voie d'accès à la question du SDK XREAL, close par P3/D006 — une
propriété matérielle hors de portée de toute API Android n'informe aucune
décision d'implémentation du périmètre MVP. Fermée dans
`docs/glass-hud-facts.md` §5 comme SANS OBJET POUR L'ARCHITECTURE (ni
vérifiée, ni réfutée), pas mesurée. Détail du raisonnement, y compris un
contre-argument envisagé puis écarté : `docs/glass-hud-evidence.md`,
livrable 3c §8.

Ce document ne conserve donc que **M4**, entièrement inchangée mais
désormais explicitement bloquée en amont par l'absence d'outillage (voir
plus bas).

Ce qui suit de l'introduction d'origine reste valable pour l'unique
manipulation restante.

## Confidentialité — à lire avant de commencer

Le dépôt qui recevra le gabarit rempli est **public**. Le téléphone contient
vos données personnelles. Règle simple, répétée à chaque manipulation :
**ne recopiez jamais un identifiant, une adresse, un nom de réseau ou un
contenu de notification — décrivez le fait, pas la donnée.** Le détail
concret de ce qui doit être tu figure sous chaque manipulation.

## Étiquette de provenance

Tout ce que vous recollez dans le gabarit final porte l'étiquette
`[MESURÉ-PILOTE]` : authentique, mais non rejouable par l'agent (il n'a pas
accès au matériel), et périmable — si vous refaites cette mesure plus tard,
la nouvelle date remplace l'ancienne sans effacer l'historique.

---

## M4 — `adb` sans fil pendant que l'USB-C est occupé

**Ce que ça établit** : si le débogage sans fil reste utilisable une fois le
port USB-C occupé par les lunettes — ce qui conditionne toute la boucle de
test des livrables de code à venir.

**Bloquée en amont (livrable 3b)** : la partie 1 ci-dessous (jouable côté
téléphone seul) n'a pas de dépendance à l'outillage du poste et peut être
jouée dès maintenant. Les parties 2 et 3 exigent `adb` installé sur le
poste, ce qui n'est pas encore fait (constaté au livrable 1, relève de
`workstation-config`). **Ordre des livrables : l'installation de
l'outillage Android par `workstation-config` doit précéder tout livrable
qui prétendrait boucler M4 entièrement — pas l'inverse.**

### Ce qui est jouable aujourd'hui, et ce qui ne l'est pas

1. **Jouable maintenant, côté téléphone seul** : activer les options
   développeur et le débogage sans fil, constater que l'écran d'appairage
   s'affiche normalement, avec et sans les lunettes branchées.
2. **Pas jouable maintenant** : l'appairage réel depuis le poste
   (`adb pair`), la connexion (`adb connect`) et l'exécution d'une commande
   pendant que les lunettes sont branchées — tout ça exige `adb` installé,
   ce que ce livrable ne fait pas et n'a pas le droit de faire.
3. **Conséquence** : ce que vous pouvez établir aujourd'hui, c'est si le
   téléphone LAISSE la fonctionnalité disponible et stable pendant que les
   lunettes sont connectées. La preuve complète (une commande `adb` qui
   fonctionne réellement, lunettes branchées) attend un livrable ultérieur,
   une fois `workstation-config` en place — à rejouer à ce moment-là, pas à
   forcer maintenant.

### Ordre : appairage avant ou après le branchement des lunettes ?

Je n'ai trouvé aucune source lue sur ce point précis — ce choix est un
raisonnement, pas une mesure, à confirmer ou infirmer par vous. Ordre
retenu, plus sûr à isoler : **établir le débogage sans fil D'ABORD, lunettes
débranchées**, pour confirmer qu'il fonctionne dans un état de référence
connu et simple. Ensuite seulement, brancher les lunettes et observer si
l'état change. Motif : si vous branchiez les lunettes en premier et que
l'écran d'appairage ne s'affichait pas, vous ne sauriez pas si c'est parce
que les lunettes bloquent quelque chose ou parce que le débogage sans fil ne
fonctionne pas du tout sur ce téléphone — l'ordre choisi sépare les deux
causes possibles.

### Manipulation

1. Lunettes débranchées. Paramètres → À propos du téléphone → appuyez 7 fois
   sur le numéro de build (active les options développeur si pas déjà fait).
2. Paramètres → Options pour les développeurs → Débogage sans fil → activez.
3. Observez : un écran d'appairage s'affiche-t-il (avec une adresse IP, un
   port, ou un code d'appairage) ? Notez seulement **oui/non** — voir
   confidentialité ci-dessous, ne recopiez aucune des valeurs affichées.
4. Sans rien désactiver, branchez les lunettes en USB-C.
5. Retournez sur l'écran Débogage sans fil. Observez : est-il toujours
   actif ? L'écran d'appairage est-il toujours accessible et affiche-t-il
   toujours des informations (sans les recopier) ? Le Wi-Fi du téléphone
   reste-t-il connecté (icône Wi-Fi visible, pas de bascule vers données
   mobiles) ?

### Ce qui confirme / ce qui réfute (pour la partie jouable aujourd'hui)

- **Confirme** (partie testable aujourd'hui) : le débogage sans fil reste
  actif et son écran d'appairage reste accessible et fonctionnel, avant et
  après le branchement des lunettes, sans changement observable.
- **Réfute / point d'alerte** : le débogage sans fil se désactive, l'écran
  d'appairage devient inaccessible ou vide, ou le Wi-Fi se coupe au moment
  du branchement des lunettes.
- **Ce que cette manipulation ne peut PAS trancher aujourd'hui** : que la
  commande `adb` fonctionne réellement de bout en bout depuis le poste. Un
  résultat « confirmé » ici est encourageant mais pas une preuve complète —
  dites-le tel quel dans le gabarit plutôt que de le présenter comme réglé.

### Confidentialité de cette manipulation — la plus sensible de ce document

L'écran de débogage sans fil affiche une adresse IP locale, un numéro de
port, et un code d'appairage à 6 chiffres. Les Options pour les
développeurs peuvent aussi afficher un numéro de série ou un IMEI ailleurs
dans le menu. **Ne recopiez jamais l'adresse IP, le port, le code
d'appairage, le nom du réseau Wi-Fi, le numéro de série ou l'IMEI dans le
gabarit.** Si vous en avez besoin pour appairer plus tard depuis le poste,
notez-les ailleurs, sur un support qui n'entrera pas dans ce dépôt — jamais
ici.

---

## Gabarit de restitution — à remplir et recoller

Chaque entrée porte l'étiquette `[MESURÉ-PILOTE]` une fois remplie :
authentique, non rejouable par l'agent, périmable — redatez si vous rejouez
la mesure plus tard.

### M4 — `adb` sans fil pendant que l'USB-C est occupé

- Date :
- Débogage sans fil activable normalement, lunettes débranchées (oui/non) :
- Écran d'appairage affiché avant branchement (oui/non — ne pas recopier les
  valeurs) :
- État après branchement des lunettes : toujours actif / désactivé /
  inaccessible :
- Wi-Fi resté connecté après branchement (oui/non) :
- Observation brute (description libre, sans IP, port, code d'appairage,
  nom de réseau, numéro de série ni IMEI) :
- Imprévu rencontré :
