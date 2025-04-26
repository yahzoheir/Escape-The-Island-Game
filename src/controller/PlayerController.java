// 2. PlayerActionHandler class (PlayerActionHandler.java)
package controller;

import model.Grille;
import model.Joueur;

public class PlayerController {
    private GameController controller;
    private Grille grille;

    public PlayerController(GameController controller, Grille grille) {
        this.controller = controller;
        this.grille = grille;
    }

    public boolean estDeplacementValide(Joueur joueur, int newX, int newY) {
        // Check bounds first
        if (newX < 0 || newX >= grille.getTaille() || newY < 0 || newY >= grille.getTaille()) {
            return false;
        }

        int currentX = joueur.getX();
        int currentY = joueur.getY();
        boolean estAdjacente = (Math.abs(newX - currentX) == 1 && newY == currentY) ||
                (Math.abs(newY - currentY) == 1 && newX == currentX);
        boolean caseNonSubmergee = !grille.getTuile(newX, newY).isSubmergee();
        return estAdjacente && caseNonSubmergee;
    }

    public boolean estAssechementValide(Joueur joueur, int newX, int newY) {
        // Check bounds first
        if (newX < 0 || newX >= grille.getTaille() || newY < 0 || newY >= grille.getTaille()) {
            return false;
        }

        int currentX = joueur.getX();
        int currentY = joueur.getY();
        boolean estAdjacenteOuMemeCase = (newX == currentX && newY == currentY) ||
                (Math.abs(newX - currentX) == 1 && newY == currentY) ||
                (Math.abs(newY - currentY) == 1 && newX == currentX);
        boolean caseInondee = grille.getTuile(newX, newY).isInondee();
        return estAdjacenteOuMemeCase && caseInondee;
    }
}