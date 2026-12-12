# Akai MIDImix — Bitwig Studio

Extension Java pour le contrôleur Akai MIDImix, développée à partir du mapping MIDImix de [klingtnet/bitwig-extensions](https://github.com/klingtnet/bitwig-extensions).

## Compatibilité et contrat d'exécution

- Hôte visé : Bitwig Studio 4.3.10 sur macOS.
- API de compilation : Bitwig Extension API **17**.
- API minimale déclarée à Bitwig : **17**.
- Bytecode Java : **12** (classe majeure 56), compilation avec Temurin Java 17.
- Entrées/sorties MIDI : un port MIDI In et un port MIDI Out.
- Version de cette révision : **1.0.6**.

L'extension est compilée contre l'API 17 et déclare l'API 17 comme minimum requis. La compilation confirme la disponibilité des contrats API utilisés ; le chargement effectif doit néanmoins être confirmé dans Bitwig Studio 4.3.10 sur la machine cible.

## Mapping matériel

- 8 faders : volume des pistes 1–8 de la banque active.
- Fader droit : volume Master.
- Rangée supérieure de potentiomètres : 8 paramètres Remote Controls du périphérique sélectionné (conservée dédiée).
- Rangée centrale : Send 1 des huit pistes.
- Rangée inférieure : panoramique (Pan) des huit pistes.
- Boutons Mute : bascule Mute (notes 1, 4, 7…22).
- Maintenir le bouton physique Solo (note 27, modificateur matériel sans LED) et appuyer sur Mute : bascule Solo via les notes alternatives 2, 5, 8…23. Les deux couches logicielles partagent volontairement la position physique des boutons Mute.
- Boutons Rec Arm : bascule d'armement.
- Bank Left / Bank Right : déplacement par pages de huit pistes.
- LEDs : Mute/Solo jaunes, Rec Arm rouge ; retour Mute inversé (LED allumée lorsque la piste n'est pas muette), Solo et Rec Arm selon leur état ; les LED Bank ne s'allument que pendant l'appui. Retour MIDI allumé = Note On vélocité 127, éteint = vélocité 0. Le preset d'usine utilise le canal MIDI 1 (index 0 dans l'API Bitwig).
- À l'arrêt ou au rechargement de l'extension, un message d'extinction est envoyé à chaque LED Mute, Solo, Rec Arm et Bank pour éviter de conserver un affichage périmé.

**Compromis de mapping :** la rangée supérieure reste exclusivement affectée aux Remote Controls comme demandé. La rangée centrale conserve Send 1 et la rangée inférieure est affectée au Pan ; Send 2 n'a donc plus de commande physique dédiée. Le MIDImix ne fournit que 24 encodeurs et aucun encodeur supplémentaire libre.

Solo reste un modificateur matériel de la couche Mute/Solo. Sur le MIDImix, Send All retransmet l'état courant des 24 encodeurs et des 9 faders sous forme de messages CC. L'extension ne cherche pas à détecter cette rafale, ne la transforme pas en changement de page et ne crée pas de faux bouton logiciel : chaque CC est traité par le matcher absolu déjà associé au contrôle physique correspondant. Le résultat attendu est la resynchronisation des paramètres Bitwig sur les positions physiques, comme dans Ableton Live. Régler le mode de reprise des contrôleurs Bitwig sur **Immediate** pour appliquer immédiatement les valeurs reçues. Les mouvements rapides et répétitifs restent traités normalement ; aucun filtre temporel ou heuristique de rafale ne peut détourner les événements vers Remote Controls.

## Build et validation

Le workflow GitHub Actions utilise un runner macOS et Temurin Java 17. Il exécute `mvn clean verify`, vérifie l'intégrité ZIP/JAR, le fournisseur de service, les classes attendues, l'absence de classes Bitwig embarquées et la version du bytecode, puis publie l'extension et son SHA-256.

1. Ouvrir l'onglet Actions du dépôt.
2. Télécharger l'artefact `MIDImix-bwextension-macos-build`.
3. Vérifier le fichier avec `shasum -a 256 -c SHA256SUMS.txt` depuis le dossier contenant l'extension.
4. Copier `MIDImix.bwextension` dans `~/Documents/Bitwig Studio/Extensions/`.
5. Redémarrer Bitwig Studio et ajouter Akai MIDImix dans les paramètres contrôleurs si l'auto-détection ne le trouve pas.

## Vérification matérielle encore requise

La CI valide le build et la structure du paquet, pas le matériel physique. Sur le MIDImix réel, vérifier les ports nommés `MIDI Mix`, les 24 potentiomètres (Remote Controls, Send 1 et Pan), les 9 faders, les trois rangées de boutons, le maintien Solo, les deux banques, ainsi que l'allumage/extinction des LEDs. Tester également une reconnexion USB, l'arrêt/rechargement de l'extension et des pressions rapides répétées. La CI seule ne peut pas certifier ces essais.

## Attribution et licence

Le mapping est dérivé du travail de klingt.net. Voir [LICENSE](LICENSE) pour les conditions de redistribution.
