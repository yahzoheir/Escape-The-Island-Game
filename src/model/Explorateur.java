package model;

public class Explorateur extends Joueur {

    public Explorateur(int x, int y) {
        super("Explorateur", x, y);
    }

    @Override
    public boolean hasSpecialAction() {
        return false; // L'explorateur a une action spéciale passive
    }

    @Override
    public String getIconFolder() {
        return "cat";
    }
}