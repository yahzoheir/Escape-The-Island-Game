# L'Île Interdite

## Téléchargement de l'application

Vous pouvez télécharger la dernière version de l'application en cliquant sur le lien ci-dessous :

[Télécharger l'application](https://gitlab.dsi.universite-paris-saclay.fr/-/project/45857/uploads/212c3d7c7e17bf6121eaca5aa48f81ab/ForbiddenIsland.jar)

## Description
L'Île Interdite est une adaptation numérique du jeu de plateau coopératif du même nom. Dans cette version, les joueurs doivent collaborer pour récupérer quatre artefacts avant que l'île ne soit complètement submergée. Le jeu combine stratégie, coopération et gestion des ressources dans un environnement dynamique où chaque décision compte.

<div style="display: flex; flex-wrap: wrap; gap: 1px; width: 100%;">
  <img src="affichage_1.png" alt="Interface du jeu 1" style="width: 45%; height: auto;"/>
  <img src="affichage_2.png" alt="Interface du jeu 2" style="width: 45%; height: auto;"/>
  <img src="affichage_3.png" alt="Interface du jeu 3" style="width: 45%; height: auto;"/>
  <img src="affichage_4.png" alt="Interface du jeu 4" style="width: 45%; height: auto;"/>
</div>

## Fonctionnalités Principales
- **Mouvement des joueurs** : Déplacement sur l'île avec des capacités spéciales selon le type de joueur
- **Actions Spéciales** : Chaque joueur dispose d'actions spéciales passives ou actives qu'il peut déclencher à chaque tour
- **Gestion de l'eau** : Assèchement des zones inondées pour maintenir l'île accessible
- **Collecte d'artefacts** : Récupération des artefacts nécessitant 4 clés du même élément
- **Échange de clés** : Transfert de clés entre joueurs présents sur la même case
- **Gestion du niveau d'eau** : Augmentation progressive du niveau d'eau menaçant l'île

## Prérequis
- Java 17 ou supérieur
- Un IDE Java (recommandé : IntelliJ IDEA)

## Installation et Lancement
1. Clonez le dépôt :
```bash
git clone [https://gitlab.dsi.universite-paris-saclay.fr/louis.villieres/forbidden-island]
```

2. Ouvrez le projet dans votre IDE Java

3. Compilez et exécutez le fichier `Main.java` situé dans le dossier `src`

## Architecture du Projet
Le projet suit une architecture MVC (Modèle-Vue-Contrôleur) :

- **Modèle** (`src/model/`) :
  - `Joueur.java` : Gestion des joueurs et de leurs attributs
  - `Explorateur.java`, `Ingenieur.java`, `Pilote.java`, `Plongeur.java` :  Gestion des types de joueur
  - `Tuile.java` : Représentation des cases de l'île
  - `TypeCle.java` et `TypeArtefact.java` : Énumérations des types de clés et d'artefacts

- **Vue** (`src/view/`) :
  - Interface graphique avec Swing
  - Affichage de la grille de jeu
  - Panneaux d'information des joueurs
  - Menus et dialogues

- **Contrôleur** (`src/controller/`) :
  - `GameController.java` : Gestion du déroulement du jeu
  - `GameStateController.java` : Vérification des conditions de victoire/défaite
  - `UIController.java` : Liaison entre l'interface et la logique

## Diagramme de classes
![Diagramme de classes](./diagramme_classes.jpg)


## Règles du Jeu
1. **Tour d'un joueur** :
   - 3 actions disponibles
   - Actions possibles : se déplacer, assécher, donner une clé
   - Capacités spéciales selon le type de joueur

2. **Collecte d'artefacts** :
   - Nécessite 4 clés du même élément
   - Les clés sont consommées lors de la collecte
   - Les artefacts peuvent être échangés entre joueurs

3. **Gestion de l'eau** :
   - Les cases peuvent être normales, inondées ou submergées
   - Les cases submergées sont inaccessibles
   - Le niveau d'eau augmente progressivement

4. **Victoire** :
   - Tous les joueurs doivent atteindre la case hélicoptère
   - Les 4 artefacts doivent être collectés
   - L'île ne doit pas être complètement submergée

## Crédits
- Développé par Yahia Zoheir et Louis Villieres
- Basé sur le jeu de plateau "L'Île Interdite" de Matt Leacock


