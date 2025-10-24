package labyrinthe.modele;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Représente le profil d'un joueur.
 * On y garde son nom, où il en est dans les mondes et niveaux,
 * et on lit des fichiers pour savoir la taille du labyrinthe et le pourcentage de murs.
 * La vue s'en sert pour afficher la progression et préparer la partie.
 */
public class Profil {
    /** nom du joueur */
    private String nom;
    /** index du monde actuel (0, 1, 2, ...) */
    private int mondeIndex;
    /** index du niveau actuel dans le monde (0, 1, 2) */
    private int niveauIndex;
    /** nom du fichier monde à lire (ex: facile.csv) */
    private String monde;
    /** hauteur du labyrinthe lue depuis le fichier */
    private int hauteur;
    /** pourcentage de murs lu depuis le fichier */
    private int pct;

    /**
     * Crée un profil en commençant au monde 0, niveau 0,
     * et charge les valeurs du labyrinthe depuis le fichier du monde.
     *
     * @param nom nom du joueur
     */
    public Profil(String nom) {
        this.nom = nom;
        this.mondeIndex = 0;
        this.niveauIndex = 0;
        this.monde = "facile.csv";
        miseAJourValeurLabirinthe();
    }

    /**
     * Crée un profil à un monde et un niveau donnés,
     * puis charge les valeurs du labyrinthe depuis le fichier du monde.
     *
     * @param nom nom du joueur
     * @param mondeIndex index du monde
     * @param niveauIndex index du niveau dans le monde
     */
    public Profil(String nom, int mondeIndex, int niveauIndex) {
        this.nom = nom;
        this.mondeIndex = mondeIndex;
        this.niveauIndex = niveauIndex;
        miseAJourValeurLabirinthe();
    }

    /**
     * Donne le nom du joueur.
     *
     * @return nom du joueur
     */
    public String getNom() {
        return nom;
    }

    /**
     * Change le nom du joueur.
     *
     * @param nom nouveau nom
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /**
     * Donne l'index du monde courant.
     *
     * @return index du monde
     */
    public int getMondeIndex() {
        return mondeIndex;
    }

    /**
     * Change l'index du monde courant et met à jour le fichier monde utilisé.
     * 0 -> facile.csv, 1 -> moyens.csv, 2 -> difficile.csv
     *
     * @param mondeIndex index du monde
     */
    public void setMondeIndex(int mondeIndex) {
        this.mondeIndex = mondeIndex;
        if (mondeIndex == 0) {
            setMonde("facile.csv");
        }
        if (getMondeIndex() == 1) {
            setMonde("moyens.csv");
        } else if (getMondeIndex() == 2) {
            setMonde("difficile.csv");
        }
    }

    /**
     * Donne l'index du niveau courant dans le monde.
     *
     * @return index du niveau
     */
    public int getNiveauIndex() {
        return niveauIndex;
    }

    /**
     * Change l'index du niveau courant dans le monde.
     *
     * @param niveauIndex nouvel index de niveau
     */
    public void setNiveauIndex(int niveauIndex) {
        this.niveauIndex = niveauIndex;
    }

    /**
     * Donne le nom du fichier monde utilisé.
     *
     * @return nom du fichier monde (ex: facile.csv)
     */
    public String getMonde() {
        return monde;
    }

    /**
     * Change le fichier monde utilisé.
     *
     * @param monde nom du fichier monde (ex: moyens.csv)
     */
    public void setMonde(String monde) {
        this.monde = monde;
    }

    /**
     * Passe au niveau suivant.
     * Si on a fini les 3 niveaux, on revient au niveau 0 et on va au monde suivant.
     * Recharge ensuite les valeurs du labyrinthe depuis le fichier.
     */
    public void debloquerNiveauSuivant() {
        setNiveauIndex(getNiveauIndex() + 1);
        if (getNiveauIndex() >= 3) {
            setNiveauIndex(0);
            setMondeIndex(getMondeIndex() + 1);
        }
        miseAJourValeurLabirinthe();
    }

    /**
     * Donne le pourcentage de murs pour le niveau courant.
     *
     * @return pourcentage de murs
     */
    public int getPct() {
        return pct;
    }

    /**
     * Donne la hauteur du labyrinthe pour le niveau courant.
     *
     * @return hauteur du labyrinthe
     */
    public int getHauteur() {
        return hauteur;
    }

    /**
     * Lit le fichier du monde courant pour mettre à jour la hauteur et le pourcentage de murs.
     * On ouvre le fichier dans les ressources: /monde/{nomFichier}.
     * On lit la ligne correspondant au niveau (niveauIndex + 1) et on récupère deux nombres:
     * hauteur et pourcentage de murs.
     * En cas de problème de lecture ou de format, on affiche le message d'erreur dans la console.
     */
    private void miseAJourValeurLabirinthe() {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(getClass().getResourceAsStream("/monde/" + getMonde()))
        )) {
            String[] ligne = null;     // valeurs de la ligne ciblée
            String ligneLue = "";      // ligne lue depuis le fichier
            int ligneActuelle = 0;     // compteur de ligne

            // On parcourt le fichier jusqu'à trouver la ligne du niveau voulu
            while ((ligneLue = reader.readLine()) != null) {
                if (ligneActuelle == this.getNiveauIndex() + 1) {
                    ligne = ligneLue.split(","); // on sépare par virgule
                }
                ligneActuelle++;
            }

            // Si on a trouvé la ligne, on lit les deux nombres
            if (ligne != null) {
                this.hauteur = Integer.parseInt(ligne[0]);
                pct = Integer.parseInt(ligne[1]);
            } else {
                throw new IOException(); // ligne manquante
            }

        } catch (IOException e) {
            System.out.println(e.getMessage()); // erreur de lecture du fichier
        } catch (NumberFormatException e) {
            System.out.println(e.getMessage()); // nombres mal écrits dans le fichier
        } catch (Exception e) {
            System.out.println(e.getMessage()); // autre erreur
        }
    }
}
