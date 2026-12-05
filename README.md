# Akai MIDImix — Bitwig Studio

Extension Java pour le contrôleur Akai MIDImix, développée à partir du mapping MIDImix de [klingtnet/bitwig-extensions](https://github.com/klingtnet/bitwig-extensions).

## Compatibilité et contrat d'exécution

- Hôte visé : Bitwig Studio 4.3.10 sur macOS.
- API de compilation : Bitwig Extension API **11**.
- API minimale déclarée à Bitwig : **10**.
- Bytecode Java : **12** (classe majeure 56), compilation avec Temurin Java 17.
- Entrées/sorties MIDI : un port MIDI In et un port MIDI Out.
- Version de cette révision : **1.0.4**.

L'API 17 n'est pas déclarée comme exigence. Le projet utilise les contrats API 11 et ne doit pas relever son minimum sans preuve de compatibilité avec Bitwig Studio 4.3.10. Le chargement effectif doit être confirmé dans Bitwig 4.3.10.

## Fonctions MIDImix dans Ableton Live 10

Le script de surface de contrôle MIDImix exploite les commandes physiques suivantes :

- 8 faders de pistes et 1 fader Master.
- 24 encodeurs répartis en trois rangées, affectables aux paramètres de mixage (notamment les Sends).
- 8 boutons Mute ; maintenir Solo puis appuyer sur Mute active le Solo de la piste correspondante.
- 8 boutons Rec Arm.
- Bank Left / Bank Right : déplacement du groupe de huit pistes.
- Send All : retransmission par le contrôleur des valeurs MIDI courantes des encodeurs et faders.
- Retour lumineux des boutons Mute et Rec Arm.

## Mapping retenu dans cette extension

| Commande physique | Fonction Bitwig |
| --- | --- |
| Rangée supérieure de 8 encodeurs | 8 Remote Controls du périphérique sélectionné — rangée réservée |
| Rangée centrale de 8 encodeurs | Send 1 des huit pistes |
| Rangée inférieure de 8 encodeurs | Pan des huit pistes |
| 8 faders de canal | Volume des pistes 1–8 de la banque active |
| Fader Master | Volume Master |
| Mute | Bascule Mute |
| Solo + Mute | Bascule Solo |
| Rec Arm | Bascule d'armement |
| Bank Left / Bank Right | Déplacement par pages de huit pistes |
| Send All | Retransmission MIDI gérée par le contrôleur ; aucune commande Bitwig dédiée |

**Comparaison et limite matérielle :** les fonctions Mute, Solo, Rec Arm, volume des pistes, Master et navigation sont conservées. La rangée Remote Controls est prioritaire et reste dédiée. Send 1 et Pan occupent les deux rangées restantes ; Send 2/3 ne disposent donc plus d'encodeur dédié. Il n'existe aucun contrôle physique libre permettant d'ajouter ces fonctions sans supprimer une fonction existante ou créer un conflit. Solo et Send All sont traités directement par le contrôleur et ne génèrent pas de commande hôte distincte.

Les mouvements des potentiomètres et des faders sont des valeurs MIDI absolues. Aucun filtrage temporel, anti-répétition ou temporisation logicielle ne doit bloquer les mouvements rapides légitimes.

## Contrats MIDI et stabilité

Les tests de contrat vérifient les affectations CC et Notes d'usine, leur unicité, leur plage MIDI 7 bits, les dimensions matérielles et la réservation de la rangée supérieure aux Remote Controls. Les boutons Mute/Solo sont deux couches MIDI logicielles de la même position physique ; leurs notes restent distinctes.

## Build et validation

Le workflow GitHub Actions utilise un runner macOS et Temurin Java 17. Il exécute `mvn clean verify`, vérifie l'intégrité ZIP/JAR, le fournisseur de service, les classes attendues, l'absence de classes Bitwig embarquées et la version du bytecode, puis publie l'extension et son SHA-256.

1. Ouvrir l'onglet Actions du dépôt.
2. Télécharger l'artefact `MIDImix-bwextension-macos-build`.
3. Vérifier le fichier avec `shasum -a 256 -c SHA256SUMS.txt` depuis le dossier contenant l'extension.
4. Copier `MIDImix.bwextension` dans `~/Documents/Bitwig Studio/Extensions/`.
5. Redémarrer Bitwig Studio et ajouter Akai MIDImix dans les paramètres contrôleurs si l'auto-détection ne le trouve pas.

## Vérification matérielle encore requise

La CI valide le build et la structure du paquet, pas le matériel physique. Sur le MIDImix réel, vérifier les ports nommés `MIDI Mix`, les 24 potentiomètres (Remote Controls, Send 1 et Pan), les 9 faders, les trois rangées de boutons, le maintien Solo, les deux banques, ainsi que l'allumage/extinction des LEDs. Tester également une reconnexion USB et des pressions rapides répétées. La CI seule ne peut pas certifier ces essais.

## Attribution et licence

Le mapping est dérivé du travail de klinkt.net. Voir [LICENSE](LICENSE) pour les conditions de redistribution.
