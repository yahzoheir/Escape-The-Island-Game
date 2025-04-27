package model;

public class Plongeur extends Joueur {

    public Plongeur(int x, int y) {
        super("Plongeur", x, y);
    }

    @Override
    public boolean hasSpecialAction() {
        return false; // Plongeur has passive special action
    }

    @Override
    public String getIconFolder() {
        return "bird";
    }
}