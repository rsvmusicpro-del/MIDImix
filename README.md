# Akai MIDImix — Bitwig Studio

Extension Java pour le contrôleur Akai MIDImix, développée à partir du mapping MIDImix de [klingtnet/bitwig-extensions](https://github.com/klingtnet/bitwig-extensions).

## État de compatibilité

- Cible de compilation : bytecode Java 12 (build exécutée avec Temurin 17).
- Bibliothèque de compilation : Bitwig Extension API **11**.
- API minimale déclarée à l'hôte : **10** (conservée volontairement pour la compatibilité ascendante).
- Hôte visé : Bitwig Studio 4.3.10 sur macOS.

**API 17 n'est pas déclarée comme exigence de chargement.** Le code source d'origine compile contre l'API 11 et demande à l'hôte une API minimale 10. Il n'y a pas de raison technique démontrée d'élever ce minimum à 17 ; cela risquerait de rendre l'extension inutilisable sur un hôte plus ancien. La compatibilité réelle doit être confirmée par le chargement dans Bitwig 4.3.10.

## Mapping

- 8 faders : volume des pistes 1–8 de la banque active.
- Fader droit : volume Master.
- Boutons Mute, Solo et Rec Arm : bascule de l'état de la piste.
- Rangée supérieure de potentiomètres : 8 paramètres Remote Controls du périphérique sélectionné.
- Deux rangées inférieures : Sends 1 et 2 de chaque piste.
- Bank Left / Bank Right : déplacement par pages de 8 pistes.
- LEDs Mute / Solo / Rec Arm et navigation : reflètent les états suivis par Bitwig.

### Améliorations LED

Les callbacks de retour matériel émettent une vélocité MIDI 127 pour l'état allumé et 0 pour l'état éteint (au lieu de 1/0), afin d'assurer une commande LED plus franche sur les contrôleurs qui interprètent la vélocité comme luminosité. Mute/Solo restent jaunes, Rec Arm rouge, et les témoins de banque suivent la disponibilité du défilement.

## Build macOS via GitHub Actions

Chaque push sur main ou work/**, chaque pull request et chaque lancement manuel déclenche une compilation sur un runner macOS 14 avec Java 17.

1. Ouvrir l'onglet Actions du dépôt.
2. Ouvrir le dernier workflow « Build MIDImix extension ».
3. Télécharger l'artefact « MIDImix-bwextension-macos-build ».
4. Copier MIDImix.bwextension dans ~/Documents/Bitwig Studio/Extensions/ (créer le dossier si nécessaire), puis redémarrer Bitwig.

La compilation seule ne valide pas le fonctionnement physique : tester l'entrée/sortie MIDI, les LED et les contrôles sur le MIDImix réel est nécessaire.

## Attribution et licence

Le mapping est dérivé du travail de klingt.net. Voir LICENSE pour les conditions de redistribution.


Build status : le workflow GitHub Actions publie le fichier .bwextension sous forme d'artefact à chaque exécution réussie.
