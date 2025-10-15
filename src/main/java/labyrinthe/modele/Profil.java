package labyrinthe.modele;


public class Profil {
    private String nom;
    private int mondeIndex;
    private int niveauIndex;
    private String monde;
    public Profil(String nom) {
        this.nom = nom;
        int mondeIndex = 0;
        int niveauIndex = 0;
        this.monde = "facile.csv";
    }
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
    }
}

