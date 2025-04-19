package model;

public class Tuile {
    public enum Etat { NORMALE, INONDEE, SUBMERGEE }
    public enum TypeTuileSpeciale { NORMAL, HELICOPTERE, AIR, EAU, FEU, TERRE }

    private String nom;
    private Etat etat;
    private TypeTuileSpeciale typeSpecial;

    public Tuile(String nom) {
        this.nom = nom;
        this.etat = Etat.NORMALE;
        this.typeSpecial = TypeTuileSpeciale.NORMAL;
    }

    public String getNom() { return nom; }
    public boolean isInondee() { return etat == Etat.INONDEE; }
    public boolean isSubmergee() { return etat == Etat.SUBMERGEE; }
    public TypeTuileSpeciale getTypeSpecial() { return typeSpecial; }
    public void setTypeSpecial(TypeTuileSpeciale type) { this.typeSpecial = type; }

    public void inonder() {
        if (etat == Etat.NORMALE) etat = Etat.INONDEE;
        else if (etat == Etat.INONDEE) etat = Etat.SUBMERGEE;
    }
    public void assecher() {
        if (etat == Etat.INONDEE) {
            etat = Etat.NORMALE;
        }
    }

    public Etat getEtat() {
        return etat;
    }
}