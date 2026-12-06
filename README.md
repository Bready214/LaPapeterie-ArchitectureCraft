<div align="center">

# 🏛️ La Papeterie — ArchitectureCraft

**Des formes architecturales détaillées pour construire toits, arches, colonnes, fenêtres et bien plus dans Minecraft.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.x-E04E14)
![Fabric](https://img.shields.io/badge/Fabric-1.20.1-DBD0B4)
![Java](https://img.shields.io/badge/Java-17-007396)
![Version](https://img.shields.io/badge/version-1.1.1-6C5CE7)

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

### 🪚 Fabrication

- **Banc de sciage** : interface à 7 pages de formes; placez un matériau, choisissez une forme et récupérez le bloc architectural.
- **Composants** : lame de scie et grande poulie, utilisées pour fabriquer le banc de sciage.
- **Matériau conservé** : la forme reprend la texture du bloc d’origine et la lumière qu’il émet.

### 🏛️ Catalogue de formes

- **Toiture** : tuiles, coins intérieurs et extérieurs, faîtages et noues (simples ou intelligents), avant-toits, pignons, coins biseautés.
- **Arrondis** : cylindres (entiers, demis, quarts, grands quarts), anticylindres, piliers, poteaux, perches, sphères (entières, demies, quarts, huitièmes).
- **Classique** : bases de pilier, chapiteaux dorique, ionique et corinthien, triglyphes, métopes, architraves, corniches.
- **Fenêtres** : cadres, coins et meneaux.
- **Arches** : 8 arches de 1 à 4 blocs de large.
- **Garde-corps** : balustrades et rampes d’escalier, en modèle simple ou ouvragé, avec poteaux, extrémités et angles.
- **Divers** : dalles, escaliers et leurs coins, feuilles de bardage.

### 🔧 Pose et outils

- **Orientation automatique** : selon la direction du joueur et la face visée.
- **Marteau** : fait pivoter une forme posée; maintenez **Maj** pour changer de côté.
- **Ciseau** : modifie les côtés et connexions, retire le matériau secondaire; interaction dédiée avec le verre, les vitres, la glowstone et la glace.
- **Bardage et matériau secondaire** : certaines formes acceptent un second matériau appliqué par-dessus.

### 🖼️ Textures

- **6 niveaux de qualité** compatibles avec [La Papeterie - Qualité](https://github.com/Yahiito/LaPapeterie-Qualite), de 16x16 à 512x512 (64x64 par défaut).
- **Pack Réaliste** : textures 512 px dessinées à part, avec matières par face des modèles 3D.

Les formes disponibles et leurs interactions dépendent du bloc et de la face visée.

## 📦 Installation

**Forge**
1. Créez une instance **Minecraft 1.20.1 avec Minecraft Forge 47.x**.
2. Téléchargez `lapapeterie_architecturecraft-1.1.1.jar` depuis les [Releases](https://github.com/Bready214/LaPapeterie-ArchitectureCraft/releases).
3. Placez le fichier dans `mods/`. Aucune autre dépendance.

**Fabric**
1. Installez Fabric Loader 1.20.1 (0.14 ou plus) et [Fabric API](https://modrinth.com/mod/fabric-api).
2. Téléchargez `lapapeterie_architecturecraft-fabric-1.1.1.jar` depuis les [Releases](https://github.com/Bready214/LaPapeterie-ArchitectureCraft/releases) et placez-le dans `mods/`.
3. Avec Sodium, ajoutez aussi [Indium](https://modrinth.com/mod/indium) : les formes utilisent l’API de rendu Fabric.

En multijoueur, installez la même version du mod sur le serveur et sur les clients (même chargeur des deux côtés).

## 🎮 Prise en main

1. Placez un **banc de sciage** et interagissez avec lui pour ouvrir son interface.
2. Placez le matériau dans l’emplacement prévu, sélectionnez une page puis une forme, et récupérez le résultat.
3. Placez la forme dans le monde. Son orientation tient compte de votre direction et de la face visée.
4. Utilisez le **marteau** sur une forme pour en ajuster l’orientation; maintenez **Maj** pour changer le côté.
5. Utilisez le **ciseau** sur la face ou le côté visé pour modifier les connexions ou le matériau secondaire, selon la forme.

## 💬 Commandes et configuration

Le mod ne déclare pas de commande dédiée ni de fichier de configuration propre. Les opérations se font au banc de sciage et avec les outils en jeu.

### 🖼️ Qualité des textures

Les textures sont en **64x64 par défaut** (qualité Moyenne). Avec [La Papeterie - Qualité](https://github.com/Yahiito/LaPapeterie-Qualite), chaque joueur choisit la qualité de ce mod : très basse (16x16), basse (32x32), moyenne (64x64), haute (128x128), très haute (256x256) ou ultra (512x512).
Les textures d'origine sont gardées dans `src/main/resources/lapapeterie_quality/very_low/` (16x16) et `low/` (32x32) ; une texture faite à la main pour un niveau se range dans `lapapeterie_quality/<niveau>/assets/...`. Les autres niveaux sont générés par La Papeterie - Qualité.
Pour repasser une texture ajoutée en 64x64 : `java tools/Upscale64.java .` (l'original est sauvegardé automatiquement dans le bon niveau).

## 🛠️ Compiler depuis les sources

Prérequis : **JDK 17**.

```bash
./gradlew build             # Forge  → build/libs/lapapeterie_architecturecraft-1.1.1.jar
./gradlew -p fabric build   # Fabric → fabric/build/libs/lapapeterie_architecturecraft-fabric-1.1.1.jar
```

Sous Windows, utilisez `gradlew.bat`. Le code commun est dans `src/main/java` ; seules les classes propres au chargeur diffèrent (`ArchitectureCraft`, `ClientSetup` et `Forge*` pour Forge, `fabric/` pour Fabric).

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
| [La Papeterie - Temps](https://github.com/Yahiito/LaPapeterie-Temps) | Yahiito | Durée des journées réglable, soleil qui se couche plus tard l'été, calendrier du monde commun aux mods. |
| [La Papeterie - Véhicules](https://github.com/Yahiito/LaPapeterie-Vehicules) | Yahiito | Addon Immersive Vehicles : stations-service, radars, avis de contravention, cartes grises. |
| [La Papeterie - WorldGuard](https://github.com/Yahiito/LaPapeterie-WorldGuard) | Yahiito | Régions protégées avec flags, membres et règles pour chaque mod installé. |

## 📄 Crédits et licence

Portage 1.20.1 par **Bready**, basé sur ArchitectureCraft de **gcewing**. Projet distribué sous licence **MIT**; consultez le fichier de licence fourni dans les sources pour les conditions et avis de copyright.
