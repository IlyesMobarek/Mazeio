package labyrinthe.modele;


public class Profil {
    private String nom;
    private int mondeIndex;
    private int niveauIndex;


    public Profil(String nom, int mondeIndex, int niveauIndex) {
        this.nom = nom;
        this.mondeIndex = mondeIndex;
        this.niveauIndex = niveauIndex;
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
    }


    public int getNiveauIndex() {
        return niveauIndex;
    }


    public void setNiveauIndex(int niveauIndex) {
        this.niveauIndex = niveauIndex;
    }


    public void debloquerNiveauSuivant(){
        setNiveauIndex(getNiveauIndex()+1);
    }
}

