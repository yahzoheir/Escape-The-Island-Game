package model;

public class Explorateur extends Joueur {

    public Explorateur(int x, int y) {
        super("Explorateur", x, y);
    }

    @Override
    public boolean hasSpecialAction() {
        return false; // Explorateur has passive special actions
    }

    @Override
    public String getIconFolder() {
        return "cat";
    }
}