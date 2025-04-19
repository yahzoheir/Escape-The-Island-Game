package model;

import java.util.ArrayList;
import java.util.List;

public class Joueur {
    private String nom;
    private int x, y;
    private List<TypeCle> cles;
    private List<TypeArtefact> artefacts;

    public Joueur(String nom, int x, int y) {
        this.nom = nom;
        this.x = x;
        this.y = y;
        this.cles = new ArrayList<>();
        this.artefacts = new ArrayList<>();
    }

    public String getNom() { return nom; }
    public int getX() { return x; }
    public int getY() { return y; }
    public List<TypeCle> getCles() { return cles; }
    public List<TypeArtefact> getArtefacts() { return artefacts; }

    public void addCle(TypeCle cle) {
        cles.add(cle);
    }

    public void addArtefact(TypeArtefact artefact) {
        artefacts.add(artefact);
    }

    public void deplacer(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }
}
