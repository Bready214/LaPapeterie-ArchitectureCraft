<div align="center">

# 🏛️ La Papeterie — ArchitectureCraft

**Des formes architecturales détaillées pour construire toits, arches, colonnes, fenêtres et bien plus dans Minecraft.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.x-E04E14)
![Java](https://img.shields.io/badge/Java-17-007396)
![Version](https://img.shields.io/badge/version-1.0.1-6C5CE7)

Portage pour Minecraft 1.20.1 du mod ArchitectureCraft original de gcewing.

</div>

---

## Sommaire

- [Fonctionnalités](#-fonctionnalités)
- [Installation](#-installation)
- [Prise en main](#-prise-en-main)
- [Commandes et configuration](#-commandes-et-configuration)
- [Compiler depuis les sources](#-compiler-depuis-les-sources)
- [La suite La Papeterie](#-la-suite-la-papeterie)
- [Crédits et licence](#-crédits-et-licence)

## ✨ Fonctionnalités

ArchitectureCraft transforme les blocs de construction en pièces architecturales aux formes variées, tout en conservant l’apparence du matériau choisi.

- **Banc de sciage** : choisissez une forme et transformez un matériau admissible en bloc architectural.
- **Grand catalogue de formes** : toitures et raccords, formes arrondies ou cylindriques, fenêtres, arches, balustrades, escaliers, dalles et éléments décoratifs.
- **Formes orientables** : leur orientation s’adapte au placement et au point visé.
- **Matériau secondaire** : certaines formes acceptent un second matériau pour ajouter des détails.
- **Outils de finition** : le marteau ajuste l’orientation d’une forme; le ciseau modifie les côtés ou retire un matériau secondaire lorsqu’il est présent.
- **Blocs de verre** : le ciseau possède aussi une interaction spécifique avec le verre, les vitres, la glowstone et la glace.

Les formes disponibles et leurs interactions dépendent du bloc et de la face visée.

## 📦 Installation

1. Créez une instance **Minecraft 1.20.1 avec Minecraft Forge 47.x**.
2. Téléchargez [`architecturecraft-1.0.1.jar`](https://github.com/Bready214/LaPapeterie-ArchitectureCraft/releases/latest) depuis les [Releases](https://github.com/Bready214/LaPapeterie-ArchitectureCraft/releases).
3. Placez le fichier dans `mods/`.
4. En multijoueur, installez la même version sur le serveur et sur les clients, et assurez-vous que les versions Minecraft/Forge concordent.

Aucune dépendance à un autre mod n’est déclarée. **Java 17** est nécessaire pour compiler le projet.

## 🎮 Prise en main

1. Placez un **banc de sciage** et interagissez avec lui pour ouvrir son interface.
2. Placez le matériau dans l’emplacement prévu, sélectionnez une page puis une forme, et récupérez le résultat.
3. Placez la forme dans le monde. Son orientation tient compte de votre direction et de la face visée.
4. Utilisez le **marteau** sur une forme pour en ajuster l’orientation; maintenez **Maj** pour changer le côté.
5. Utilisez le **ciseau** sur la face ou le côté visé pour modifier les connexions ou le matériau secondaire, selon la forme.

## 💬 Commandes et configuration

Le mod ne déclare pas de commande dédiée ni de fichier de configuration propre. Les opérations se font au banc de sciage et avec les outils en jeu.

### 🖼️ Qualité des textures

> **Réaliste** : toutes les textures sont redessinées de zéro en 512 px (formes, matières et relief dessinés, rien n'est repris des anciennes textures), dans `lapapeterie_quality/realistic/`.

Les textures sont en **64x64 par défaut** (qualité Moyenne). Avec [La Papeterie - Qualité](https://github.com/Yahiito/LaPapeterie-Qualite), chaque joueur choisit la qualité de ce mod : très basse (16x16), basse (32x32), moyenne (64x64), haute (128x128), très haute (256x256) ou ultra (512x512).
Les textures d'origine sont gardées dans `src/main/resources/lapapeterie_quality/very_low/` (16x16) et `low/` (32x32) ; une texture faite à la main pour un niveau se range dans `lapapeterie_quality/<niveau>/assets/...`. Les autres niveaux sont générés par La Papeterie - Qualité.
Pour repasser une texture ajoutée en 64x64 : `java tools/Upscale64.java .` (l'original est sauvegardé automatiquement dans le bon niveau).

## 🛠️ Compiler depuis les sources

Prérequis : **JDK 17**.

```bash
# Windows
./gradlew.bat build

# Linux / macOS
./gradlew build
```

Le mod compilé est généré dans `build/libs/`.

## 🧩 La suite La Papeterie

La Papeterie est une suite de mods développée par **Bready**, en collaboration avec **Yahiito**. Les projets restent indépendants : leurs dépendances sont indiquées dans chaque dépôt.

| Mod | Auteur | Description |
|---|---|---|
| [La Papeterie - ArchitectureCraft](https://github.com/Bready214/LaPapeterie-ArchitectureCraft) | Bready | Portage 1.20.1 d'ArchitectureCraft : toits, colonnes, arches, fenêtres, escaliers… |
| [La Papeterie - Casino](https://github.com/Bready214/LaPapeterie-Casino) | Bready | Jetons de casino et caisse de change pour MineVegas Casino. |
| [La Papeterie - CinemaTV](https://github.com/Bready214/LaPapeterie-CinemaTV) | Bready | Écrans de cinéma et télévisions avec un OS intégré et un navigateur web. |
| [La Papeterie - ColonyLife](https://github.com/Bready214/LaPapeterie-ColonyLife) | Bready | Citoyens MineColonies vivants : discussions par IA, mémoire, affinité. |
| [La Papeterie - EarthHudFix](https://github.com/Bready214/LaPapeterie-EarthHudFix) | Bready | Masque les lignes de debug d'Earth Platform quand l'écran F3 est fermé. |
| [La Papeterie - Économie](https://github.com/Yahiito/LaPapeterie-Economie) | Yahiito | Euros, comptes bancaires, cartes bancaires avec code, distributeurs. |
| [La Papeterie - Electricity](https://github.com/Bready214/LaPapeterie-Electricity) | Bready | Électricité réaliste : volts, ampères, câbles, générateurs, batteries et machines. |
| [La Papeterie - EssentialsX](https://github.com/Yahiito/LaPapeterie-EssentialsX) | Yahiito | Commandes essentielles (téléportation, admin, chat, modération) avec rôles et permissions. |
| [La Papeterie - FlenixRoads](https://github.com/Bready214/LaPapeterie-FlenixRoads) | Bready | Portage 1.20.1 de FlenixRoads : routes à hauteur variable, peintures au sol, trottoirs. |
| [La Papeterie - MalisisDoors](https://github.com/Bready214/LaPapeterie-MalisisDoors) | Bready | Portage 1.20.1 de MalisisDoors : portes animées et coulissantes, rideaux, digicode… |
| [La Papeterie - MinePhone](https://github.com/Bready214/LaPapeterie-MinePhone) | Bready | Téléphones fonctionnels : carte SIM, appels, messages, photos, store d'applications, MineChats. |
| [La Papeterie - MTR](https://github.com/Yahiito/LaPapeterie-MTR) | Yahiito | Addon Minecraft Transit Railway : rails tout droit et rapides, styles de voie, rames, écrans et annonces de gare. |
| [La Papeterie - NoCraft](https://github.com/Yahiito/LaPapeterie-NoCraft) | Yahiito | Désactivation des recettes de craft en jeu, par recette ou par mod. |
| [La Papeterie - PersoManager](https://github.com/Bready214/LaPapeterie-PersoManager) | Bready | Création et personnalisation du personnage (taille, carrure, tête, couleur, nom RP). |
| [La Papeterie - Qualité](https://github.com/Yahiito/LaPapeterie-Qualite) | Yahiito | Un seul écran pour choisir la qualité des textures de chaque mod, de 16x16 à 512x512. |
| [La Papeterie - Véhicules](https://github.com/Yahiito/LaPapeterie-Vehicules) | Yahiito | Addon Immersive Vehicles : stations-service, radars, avis de contravention, cartes grises. |
| [La Papeterie - WorldGuard](https://github.com/Yahiito/LaPapeterie-WorldGuard) | Yahiito | Régions protégées avec flags, membres et règles pour chaque mod installé. |

## 📄 Crédits et licence

Portage 1.20.1 par **Bready**, basé sur ArchitectureCraft de **gcewing**. Projet distribué sous licence **MIT**; consultez le fichier de licence fourni dans les sources pour les conditions et avis de copyright.
