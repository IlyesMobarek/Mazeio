# SAE_S3.02

## Description du Projet

Ce dépôt contient mon projet de jeu de labyrinthe développé en **Java** avec **JavaFX**, réalisé dans le cadre de la SAE S3.02. L'application propose une expérience de jeu complète avec deux modes, une génération procédurale des labyrinthes et une interface soignée avec des animations et des sprites personnalisés.



## Getting started

Pour lancer le projet sur votre machine, suivez les étapes ci-dessous.

**Prérequis :**
* Un JDK (Java Development Kit), version 17 ou supérieure.
* Le SDK de JavaFX.
* Un IDE comme IntelliJ IDEA ou Eclipse.

## Lancer l'application

- [ ] **1. Cloner le dépôt**
  Poussez le projet existant depuis votre ligne de commande :

```bash
cd existing_repo
git remote add origin [https://gitlab.univ-lille.fr/aubin.cambier.etu/sae_s3.02.git](https://gitlab.univ-lille.fr/aubin.cambier.etu/sae_s3.02.git)
git branch -M main
git push -uf origin main
```

- [ ] **2. Ouvrir dans votre IDE**
  Ouvrez le projet en tant que projet Maven/Gradle ou projet standard.

- [ ] **3. Configurer JavaFX**
  Assurez-vous que le SDK de JavaFX est bien configuré comme bibliothèque globale ou ajouté aux options de la VM dans votre configuration de lancement.

- [ ] **4. Lancer le jeu**
  Exécutez la méthode `main` de la classe `labyrinthe.App.java`. Le menu principal se lancera en plein écran.

## Fonctionnalités

- [ ] **Mode Libre :** Générez des labyrinthes à la volée en personnalisant la taille et la densité des murs.
- [ ] **Mode Progressif :** Suivez une aventure à travers différents mondes et niveaux de difficulté croissante.
- [ ] **Contrôles intuitifs :** Déplacez-vous avec les **flèches directionnelles** et mettez en pause avec la touche **Échap**.
- [ ] **Interface dynamique :** Profitez d'un menu animé et de sprites personnalisés pour une meilleure immersion.

## Structure du Projet

Le code est organisé en suivant une architecture proche du modèle MVC :

- `labyrinthe.modele` : Contient la logique du jeu (génération, règles, joueur).
- `labyrinthe.vue` : Contient les classes responsables de l'affichage (Menu, vues FXML, jeu).
- `labyrinthe.controlleur` : Fait le lien entre la vue et le modèle (contrôleurs FXML, gestion du Canvas).

***

## Auteur

* **Aubin Cambier** - *Développement du projet*