# Space Invaders 3D

Ce projet est une réinterprétation en 3D du jeu d'arcade classique "Space Invaders", développé dans le cadre d'un projet universitaire. Il a été entièrement réalisé en Java à l'aide de la bibliothèque JOGL, qui permet d'utiliser l'API graphique OpenGL.

## Fonctionnalités

- **Graphismes 3D** : Toutes les entités du jeu (vaisseau, aliens, bunkers) sont modélisées et rendues en 3D avec un style "voxel art" pour un look rétro modernisé.
- **Mouvement des Aliens** : L'escadron d'aliens se déplace à l'unisson, descend progressivement vers le joueur et accélère à mesure que leurs rangs s'amincissent.
- **Bunkers Destructibles** : Les quatre bunkers de protection peuvent être détruits progressivement par les tirs des aliens et du joueur.
- **Système de Score** : Un score est attribué pour chaque alien détruit, avec des points variables selon le type d'alien.
- **Barre de Vie et Invincibilité** : Le joueur dispose de 3 points de vie. Après avoir été touché, le vaisseau bénéficie d'une courte période d'invincibilité, signalée par un clignotement.
- **Game Over & Redémarrage** : La partie se termine si le joueur perd tous ses points de vie ou si les aliens atteignent le bas de l'écran. Il est possible de relancer une partie.
- **Effets de Particules** : Des explosions de particules sont générées lors de la destruction d'entités.

## Technologies Utilisées

- **Langage** : Java
- **API Graphique** : JOGL (Bindings OpenGL pour Java)
- **Fenêtrage** : Swing (pour la création de la fenêtre de l'application)

## Comment Compiler et Exécuter

Ce projet a été développé et testé sur un environnement Linux.

### Prérequis

- Un kit de développement Java (JDK) doit être installé sur votre système.

### 1. Compilation

Le projet inclut un script shell pour faciliter la compilation.

1. Rendez le script exécutable :

    ```bash
    chmod +x build.sh
    ```

2. Exécutez le script pour compiler les fichiers source :

    ```bash
    ./build.sh
    ```

    Les fichiers `.class` compilés seront placés dans le répertoire `out/`.

### 2. Exécution

Un script est également fourni pour lancer le jeu.

1. Rendez le script exécutable :

    ```bash
    chmod +x run.sh
    ```

2. Lancez le jeu :

    ```bash
    ./run.sh
    ```

## Contrôles du Jeu

- **Flèche Gauche** : Déplacer le vaisseau vers la gauche.
- **Flèche Droite** : Déplacer le vaisseau vers la droite.
- **Barre Espace** : Tirer un projectile.
- **Touche 'R'** : Redémarrer une nouvelle partie depuis l'écran "Game Over".

## Structure du Code

Le code source est organisé en plusieurs fichiers pour une meilleure modularité :

- `src/`
  - `Main.java` : Classe principale qui gère la fenêtre, la boucle de jeu et la logique globale (collisions, états de jeu).
  - `Entity3D.java` : Classe abstraite de base pour toutes les entités du jeu. Contient la logique de collision et les fonctions de dessin.
  - `Player.java` : Gère l'état et le rendu du vaisseau du joueur.
  - `Alien.java` : Contient la logique pour les différents types d'aliens, leur rendu et les points qu'ils rapportent.
  - `Projectile.java` : Gère le déplacement et le rendu des tirs.
  - `Bunker.java` : Gère un ensemble de `CubeBunker`.
  - `CubeBunker.java` : Représente un seul "pixel" destructible d'un bunker.
  - `Particle.java` : Gère la physique et la durée de vie des particules d'explosion.

---
*Projet réalisé par : [Vishnukumar Tharsan]*

