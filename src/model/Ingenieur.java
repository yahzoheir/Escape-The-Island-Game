package model;

public class Ingenieur extends Joueur {

    public Ingenieur(int x, int y) {
        super("Ingenieur", x, y);
        this.hasUsedSpecialActionThisTurn = false;
    }

    @Override
    public String getIconFolder() {
        return "raccoon";
    }
}