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

## 🛠️ Compiler depuis les sources

Prérequis : **JDK 17**.

```bash
# Windows
./gradlew.bat build

# Linux / macOS
./gradlew build
```

Le mod compilé est généré dans `build/libs/`.

## 🧩 Mods de la suite « La Papeterie »

La Papeterie est une suite de mods développée par **Bready**, en collaboration avec **Yahiito**. Les projets restent indépendants : leurs dépendances sont indiquées dans chaque dépôt.

| Mod | Auteur | Description |
|---|---|---|
| [Économie](https://github.com/Yahiito/LaPapeterie-Economie) | Yahiito | Euros, comptes bancaires, cartes bancaires et distributeurs. |
| [Véhicules](https://github.com/Yahiito/LaPapeterie-Vehicules) | Yahiito | Addon Immersive Vehicles : stations-service, radars, amendes et cartes grises. |
| [NoCraft](https://github.com/Yahiito/LaPapeterie-NoCraft) | Yahiito | Désactivation des recettes de craft en jeu, par recette ou par mod. |
| [EssentialsX](https://github.com/Yahiito/LaPapeterie-EssentialsX) | Yahiito | Commandes essentielles (téléportation, admin, chat, modération) avec rôles et permissions. |
| [WorldGuard](https://github.com/Yahiito/LaPapeterie-WorldGuard) | Yahiito | Régions protégées avec flags, membres et règles pour chaque mod installé. |
| [ArchitectureCraft](https://github.com/Bready214/LaPapeterie-ArchitectureCraft) | Bready | Formes et éléments de construction architecturale. |
| [Casino](https://github.com/Bready214/LaPapeterie-Casino) | Bready | Jetons de casino et caisse de change pour MineVegas Casino. |
| [CinemaTV](https://github.com/Bready214/LaPapeterie-CinemaTV) | Bready | Écrans, médias et équipements de cinéma. |
| [ColonyLife](https://github.com/Bready214/LaPapeterie-ColonyLife) | Bready | Des citoyens MineColonies avec mémoire et interactions. |
| [Electricity Age](https://github.com/Bready214/LaPapeterie-Electricity) | Bready | Réseaux et machines électriques pour Create. |
| [FlenixRoads](https://github.com/Bready214/LaPapeterie-FlenixRoads) | Bready | Routes et marquages routiers. |
| [Malisis’ Doors](https://github.com/Bready214/LaPapeterie-MalisisDoors) | Bready | Portage 1.20.1 de portes et mécanismes animés. |
| [MinePhone](https://github.com/Bready214/LaPapeterie-MinePhone) | Bready | Téléphone, applications et services en jeu. |
| [PersoManager](https://github.com/Bready214/LaPapeterie-PersoManager) | Bready | Création et personnalisation du personnage. |
| [EarthHudFix](https://github.com/Bready214/LaPapeterie-EarthHudFix) | Bready | Correctif client des lignes de debug d’Earth Platform. |

## 📄 Crédits et licence

Portage 1.20.1 par **Bready**, basé sur ArchitectureCraft de **gcewing**. Projet distribué sous licence **MIT**; consultez le fichier de licence fourni dans les sources pour les conditions et avis de copyright.
