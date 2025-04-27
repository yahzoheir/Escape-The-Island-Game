package model;

public class Pilote extends Joueur {

    public Pilote(int x, int y) {
        super("Pilote", x, y);
    }

    @Override
    public String getIconFolder() {
        return "fox";
    }
}