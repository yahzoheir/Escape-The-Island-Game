package model;

public class Joueur {
    private String nom;
    private int x, y;

    public Joueur(String nom, int x, int y) {
        this.nom = nom;
        this.x = x;
        this.y = y;
    }

    public String getNom() { return nom; }
    public int getX() { return x; }
    public int getY() { return y; }

    public void deplacer(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }
}
