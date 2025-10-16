
----------

# Analyse — SAE S3.02 Labyrinthe

## Équipe et organisation du travail

_Nom de l’équipe : G3_

_**Membres :**_

-   **Aubin Cambier** (Owner)

-   **Ilyes Mobarek**

-   **Dimitri Kaimakliotis** (Maintainer)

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


_**fiches descriptives : **_

-   Ilyes Fiche descriptives Charger profils

Système :  Labyrinthe S3.02
Cas d’utilisation :  Un profil et déjà créé a déjà été lancer
Acteur principal : Utilisateur
Déclencheur :/
Autres acteurs :/
Préconditions :
L’utilisateur a déjà un profil charger.
Garanties en cas de succès :
L’utilisateur peut accéder au monde avec ses mode déjà charger
Garanties minimales :
L’utilisateur reprend sa progression là où il l’avait laissée
Scénario nominal :
1-L’utilisateur choisit le monde ou il veut jouer ( ses ancien monde ou le monde ou il est actuellement)
2-Le système lance le monde choisit
3-L’utilisateur Se déplacer dans le labyrinthe
4-Le système débloque le monde suivant et met à jour la sauvegarde de progression


Scénarios alternatifs :
2a. Si le monde choisi n’est pas débloqué, le système affiche un message d’erreur et propose les mondes disponibles.





Système :  Labyrinthe (Aubin)
Cas d’utilisation :  Afficher progresion
Acteur principal : Joueur
Déclencheur :/
Autres acteurs : /
Préconditions : lancer une partie en mode progression
Garanties en cas de succès :
Le joueur la liste des monde et niveau avec la liste des mondes
Garanties minimales : /
Scénario nominal :
1-Le joueur sélectionné la fonctionnalité “lancer une partie en mode progression “
2-Le système affiche la liste des mondes et niveau pour chaque monde avec pour chaque monde les niveau fais non grisé

3-Le joueur choisit la taille (Largeur, Hauteur) et le pourcentage de murs puis valide

4-Le système vérifie que les informations entrée par le joueur est valide puis affiche le monde avec les caractéristique entrée par l’utilisateur



Scénarios alternatifs :
A :Defaut de saisie incorrecte, l’utilisateur a entrée une donnée invalide dans l’etape 4
4(A). le système affiche une notification saisie incorect puis revient a l’étape 3



Ilyes Fiche descriptives Lancer une partie en mode progression

Système :  Labyrinthe S3.02
Cas d’utilisation :  Lancer une partie en mode progression
Acteur principal : Utilisateur
Déclencheur :/
Autres acteurs :/
Préconditions :
L’utilisateur choisit le monde ou il veut jouer + le défi
Garanties en cas de succès :
Le labyrinthe de la partie choisie s’affiche correctement
Garanties minimales :
Un message d’erreur s’affiche expliquant la cause du non lancement de labyrinthe, l’utilisateur reste dans le choix des mondes.
Scénario nominal :

1-L’utilisateur  choisit de lancer une partie en mode progression
2-Le système affiche labyrinthe


Scénarios alternatifs :
/

Cas d’utilisation : Se déplacer dans le labyrinthe.
Acteur principal : Utilisateur
Acteur(s) secondaire(s) :
• Aucun
Déclencheur : \
Préconditions : Le joueur est déjà dans une partie (libre ou progression)
Garantie de succès :
• Le déplacement est effectué et l’écran est mis a jour avec la nouvelle position du joueur.
Garantie minimale : le mouvement n’est pas possible ou n’a pas eu lieu, dans ce cas le personnage n’est pas sensé bouger ou alors change de couleur pour montrer l’erreur qui s’est passée.
Scénario nominal
L’Utilisateur performe l’action d’un déplacement (flèches, boutons..) dans un labyrinthite. 	
Le Système récupère la position actuelle ainsi que le mouvement que l’utilisateur souhaite réaliser et vérifie si cette nouvelle position est atteignable, si oui, le mouvement est réalisé et la position est affinée et affichée à l’écran.
Scénarios alternatifs : (ceux de la garantie minimale) :
A : Le mouvement n’est pas possible car la nouvelle position serait un mur.
2(A) : Le Système récupère la position actuelle ainsi que le mouvement que l’utilisateur souhaite réaliser et vérifie si cette nouvelle position est atteignable, ici, ce n’est pas possible donc cette vérification échoue, renvoie l’info sur l’écran en ne modifiant pas la position du joueur et possiblement en affichant également cette erreur via une changement de couleur.
B : Le déplacement est le dernier du labyrinthe et marque la fin de la partie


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
