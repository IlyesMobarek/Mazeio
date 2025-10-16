
----------

# Analyse — SAE S3.02 Labyrinthe

## Équipe et organisation du travail

_Nom de l’équipe : G3_

_**Membres :**_

-   **Aubin Cambier** 

-   **Ilyes Mobarek**

-   **Dimitri Kaimakliotis** 

-   **Tristan Roman–Gouin**


## Contributions (analyse et conception)


-   **Rôle d’Ilyes Mobarek dans la conception (analyse) :**

    - J'ai conçu des **cas d’utilisation relatifs à l’expérience joueur** :

        -   _Lancer une partie en mode progression_

        -   _Charger un profil_
    - J'ai conçu les **prototypes d’interface** associés aux principales fonctionnalités du projet.

-   **Rôle de Dimitri Kaimakliotis dans la conception (analyse) :**
    - J'ai modelisé le diagramme de classe et réalisé plusieurs versions:

        -   une première version, montrée à notre enseignant de TD
        -   ainsi qu'une version revisée et corrigée suite aux differents retours de notre enseignant.

-   **Rôle de Aubin Cambier dans la conception (analyse) :**
    - J'ai réalisé le cas d'utilisation du mode libre tel que :

        -   le cas lancer une partie (mode libre) 
        -   ainsi que le cas d'utilisation 'afficher progression' pour le mode progressif.

-   **Rôle de Tristan Roman-Gouin dans la conception (analyse) :**
    - J'ai réalisé les cas d'utilisation et fiches descriptives suivantes :

        -   commencer (creation partie) le mode progression (gestion profils etc)
        -   ainsi que les cas liées a la sauvegarde des progressions des differents profils.


## Cas d’utilisation

**diagramme de cas d’utilisation :**

![Diagramme de cas d'utilisation](diagramme%20UseCase.png)


**Fiches descriptives :**



Système : Labyrinthe S3.02

Cas d’utilisation : Un profil déjà créé a déjà été lancé

Acteur principal : Utilisateur

Déclencheur : /

Autres acteurs : /

Préconditions :

L’utilisateur a déjà un profil chargé.

Garanties en cas de succès :

L’utilisateur peut accéder au monde avec ses modes déjà chargés.

Garanties minimales :

L’utilisateur reprend sa progression là où il l’avait laissée.

Scénario nominal :

L’utilisateur choisit le monde où il veut jouer (ses anciens mondes ou le monde actuel).

Le système lance le monde choisi.

L’utilisateur se déplace dans le labyrinthe.

Le système débloque le monde suivant et met à jour la sauvegarde de progression.

Scénarios alternatifs :

2a. Si le monde choisi n’est pas débloqué, le système affiche un message d’erreur et propose les mondes disponibles.

----

Système : Labyrinthe

Cas d’utilisation : Afficher progression

Acteur principal : Joueur

Déclencheur : /

Autres acteurs : /

Préconditions :

Lancer une partie en mode progression.

Garanties en cas de succès :

Le joueur voit la liste des mondes et niveaux disponibles.

Garanties minimales :

/

Scénario nominal :

Le joueur sélectionne la fonctionnalité “Lancer une partie en mode progression”.

Le système affiche la liste des mondes et niveaux (les niveaux déjà faits sont non grisés).

Le joueur choisit la taille (largeur, hauteur) et le pourcentage de murs, puis valide.

Le système vérifie que les informations entrées sont valides, puis affiche le monde avec les caractéristiques saisies.

Scénarios alternatifs :

A. Défaut de saisie incorrecte :

4(A). Le système affiche une notification d’erreur et revient à l’étape 3.


----

Système : Labyrinthe S3.02

Cas d’utilisation : Lancer une partie en mode progression

Acteur principal : Utilisateur

Déclencheur : /

Autres acteurs : /

Préconditions :

L’utilisateur choisit le monde où il veut jouer + le défi.

Garanties en cas de succès :

Le labyrinthe de la partie choisie s’affiche correctement.

Garanties minimales :

Un message d’erreur s’affiche si le lancement échoue, l’utilisateur reste dans le menu de choix des mondes.

Scénario nominal :

L’utilisateur choisit de lancer une partie en mode progression.

Le système affiche le labyrinthe.

Scénarios alternatifs : /



----


Système : Labyrinthe S3.02

Cas d’utilisation : Se déplacer dans le labyrinthe

Acteur principal : Utilisateur

Acteur(s) secondaire(s) : Aucun

Déclencheur : /

Préconditions :

Le joueur est déjà dans une partie (libre ou progression).

Garantie de succès :

Le déplacement est effectué et l’écran est mis à jour avec la nouvelle position du joueur.

Garantie minimale :

Si le mouvement est impossible, le personnage ne bouge pas ou change de couleur pour indiquer l’erreur.

Scénario nominal :

L’utilisateur effectue une action de déplacement (flèches, boutons...).

Le système récupère la position actuelle et vérifie si la nouvelle position est atteignable.

Si oui, le mouvement est réalisé et la position affichée à l’écran.

Scénarios alternatifs :

A. Le mouvement n’est pas possible (mur) :

Le système ne déplace pas le joueur et affiche une indication d’erreur (changement de couleur, etc.).

B. Le déplacement marque la fin du labyrinthe et termine la partie.

----

_Chaque prototype d’interface est constitué d’une suite d’écrans qui correspondent aux différentes étapes de l’interaction dans le cadre du cas d’utilisation. (Si plusieurs chemins d’interactions sont possibles, on aurait une arborescence d’écrans et non une suite.) Les prototypes peuvent être en faible fidélité. Ils peuvent être dessinés à la main ou générés en utilisant un logiciel._

_Des images des prototypes seront **inclus dans le rapport** (pas de lien externe). Les images doivent être lisibles et avec une résolution suffisante pour qu’on puisse zoomer et lire le texte qui s’y trouve._

_**prototypes d’interface** pour ces fonctionnalités_
![Prototypes Charger Profile](Prototypes%20Charger%20Profil.png)
![Diagramme de cas d'utilisation](afficher%20progression%20et%20lancer%20mode%20progression.png)
![Diagramme de cas d'utilisation](Déplacer%20joueur.png)




## Diagramme de classes

Le diagramme ci-dessous présente la structure principale du projet Labyrinthe, telle qu’elle a été conçue pour le Jalon 1.
Il illustre les liens entre les classes principales du système ainsi que leurs responsabilités respectives.
Ce modèle a été volontairement simplifié afin de ne conserver que les éléments essentiels à la compréhension du fonctionnement global du jeu.

On y retrouve notamment :

la classe Main, point d’entrée de l’application, qui coordonne les actions principales (lancement, déplacement, sauvegarde) ;

la classe Jeu, cœur de la logique du programme, reliant le labyrinthe, le profil du joueur et les opérations de progression ;

la classe Labyrinthe, qui gère la structure du terrain et les déplacements possibles ;

les classes Position et ConfigLabyrinthe, servant respectivement à la gestion des coordonnées et des paramètres de génération ;

la classe GenerateurLabyrinthe, responsable de la création et validation du labyrinthe ;

et enfin la classe Profil, qui conserve la progression du joueur et débloque les niveaux suivants.

Le diagramme suivant synthétise ces relations et permet d’avoir une vision claire de l’architecture logicielle :
![Diagramme de cas d'utilisation](Diagramme%20de%20classes.png)
