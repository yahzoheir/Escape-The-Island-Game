package model;

public class Tuile {
    public enum Etat { NORMALE, INONDEE, SUBMERGEE }

    private String nom;
    private Etat etat;

    public Tuile(String nom) {
        this.nom = nom;
        this.etat = Etat.NORMALE;
    }

    public String getNom() { return nom; }
    public boolean isInondee() { return etat == Etat.INONDEE; }
    public boolean isSubmergee() { return etat == Etat.SUBMERGEE; }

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