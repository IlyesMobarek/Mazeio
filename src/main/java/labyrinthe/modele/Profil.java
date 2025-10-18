package labyrinthe.modele;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Profil {
    private String nom;
    private int mondeIndex;
    private int niveauIndex;
    private String monde;
    private int hauteur;
    private int pct;
    public Profil(String nom) {
        this.nom = nom;
        this.mondeIndex = 0;
        this.niveauIndex = 0;
        this.monde = "facile.csv";
        miseAJourValeurLabirinthe();
    }
    public Profil(String nom, int mondeIndex, int niveauIndex) {
        this.nom = nom;
        this.mondeIndex = mondeIndex;
        this.niveauIndex = niveauIndex;
        miseAJourValeurLabirinthe();
    }


    public String getNom() {
        return nom;
    }


    public void setNom(String nom) {
        this.nom = nom;
    }


    public int getMondeIndex() {
        return mondeIndex;
    }


    public void setMondeIndex(int mondeIndex) {
        this.mondeIndex = mondeIndex;
        if(mondeIndex == 0){
            setMonde("facile.csv");
        }
        if(getMondeIndex()==1){
            setMonde("moyens.csv");
        }
        else if(getMondeIndex()==2){
            setMonde("difficile.csv");
        }
    }


    public int getNiveauIndex() {
        return niveauIndex;
    }


    public void setNiveauIndex(int niveauIndex) {
        this.niveauIndex = niveauIndex;
    }

    public String getMonde() {
        return monde;
    }
    public void setMonde(String monde) {
        this.monde = monde;
    }



    public void debloquerNiveauSuivant(){
        setNiveauIndex(getNiveauIndex()+1);
        if(getNiveauIndex()>=3){
            setNiveauIndex(0);
            setMondeIndex(getMondeIndex()+1);
        }
        miseAJourValeurLabirinthe();
    }

    public int getPct() {
        return pct;
    }

    public int getHauteur() {
        return hauteur;
    }

    //function rappel durant le le passage a un nouveau niveau fin de metre a jour les characteristic du labyrinthine
    private void miseAJourValeurLabirinthe(){
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(getClass().getResourceAsStream("/monde/" + getMonde()))
        )) {
            String[] ligne = null;     // tableau contenant les valeurs de la ligne ciblée
            String ligneLue = "";      // ligne lue depuis le fichier
            int ligneActuelle = 0;     // compteur de ligne

            // Lecture ligne par ligne jusqu'à atteindre celle correspondant au niveau du profil
            while ((ligneLue = reader.readLine()) != null) {
                if (ligneActuelle == this.getNiveauIndex() + 1) {
                    ligne = ligneLue.split(","); // séparation des valeurs par virgule
                }
                ligneActuelle++;
            }

            // Si la ligne a été trouvée, on extrait les valeurs
            if (ligne != null) {

                this.hauteur = Integer.parseInt(ligne[0]); // hauteur (attention : probablement une erreur ici)
                pct = Integer.parseInt(ligne[1]); // pourcentage de murs
            } else {
                throw new IOException(); // si la ligne n'existe pas, on déclenche une exception
            }

        } catch (IOException e) {
            System.out.println(e.getMessage()); // erreur de lecture du fichier
        } catch (NumberFormatException e) {
            System.out.println(e.getMessage()); // erreur de conversion des valeurs
        } catch (Exception e) {
            System.out.println(e.getMessage()); // autre erreur
        }
    }
}



