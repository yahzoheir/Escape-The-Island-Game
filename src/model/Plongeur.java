package model;

public class Plongeur extends Joueur {

    public Plongeur(int x, int y) {
        super("Plongeur", x, y);
    }

    @Override
    public boolean hasSpecialAction() {
        return false; // Le plongeur a une action spéciale passive
    }

    @Override
    public String getIconFolder() {
        return "bird";
    }
}