package controller;

import model.Grille;
import model.Joueur;
import model.Explorateur;
import model.Plongeur;

public class PlayerController {
    private GameController controller;
    private Grille grille;
    private boolean specialActionActive;

    public PlayerController(GameController controller, Grille grille) {
        this.controller = controller;
        this.grille = grille;
        this.specialActionActive = false;
    }

    public boolean estDeplacementValide(Joueur joueur, int newX, int newY) {
        // Check bounds first
        if (newX < 0 || newX >= grille.getTaille() || newY < 0 || newY >= grille.getTaille()) {
            return false;
        }

        int currentX = joueur.getX();
        int currentY = joueur.getY();

        // Special case for Explorateur: can move diagonally
        if (joueur instanceof Explorateur) {
            boolean estAdjacenteOuDiagonale = (Math.abs(newX - currentX) <= 1 && Math.abs(newY - currentY) <= 1);
            boolean caseNonSubmergee = !grille.getTuile(newX, newY).isSubmergee();
            return estAdjacenteOuDiagonale && caseNonSubmergee;
        }
        // Special case for Plongeur: can move through submerged tiles
        else if (joueur instanceof Plongeur) {
            // Check if it's an adjacent tile (no diagonal)
            boolean estAdjacente = (Math.abs(newX - currentX) == 1 && newY == currentY) ||
                    (Math.abs(newY - currentY) == 1 && newX == currentX);

            // Plongeur can go to a submerged tile
            return estAdjacente;
        }
        // Normal movement for other player types
        else {
            boolean estAdjacente = (Math.abs(newX - currentX) == 1 && newY == currentY) ||
                    (Math.abs(newY - currentY) == 1 && newX == currentX);
            boolean caseNonSubmergee = !grille.getTuile(newX, newY).isSubmergee();
            return estAdjacente && caseNonSubmergee;
        }
    }

    public boolean estAssechementValide(Joueur joueur, int newX, int newY) {
        // Check bounds first
        if (newX < 0 || newX >= grille.getTaille() || newY < 0 || newY >= grille.getTaille()) {
            return false;
        }

        int currentX = joueur.getX();
        int currentY = joueur.getY();

        // Explorateur can dry diagonally
        if (joueur instanceof Explorateur) {
            boolean estAdjacenteOuMemeCase = (Math.abs(newX - currentX) <= 1 && Math.abs(newY - currentY) <= 1);
            boolean caseInondee = grille.getTuile(newX, newY).isInondee();
            return estAdjacenteOuMemeCase && caseInondee;
        }
        // Normal drying for other player types
        else {
            boolean estAdjacenteOuMemeCase = (newX == currentX && newY == currentY) ||
                    (Math.abs(newX - currentX) == 1 && newY == currentY) ||
                    (Math.abs(newY - currentY) == 1 && newX == currentX);
            boolean caseInondee = grille.getTuile(newX, newY).isInondee();
            return estAdjacenteOuMemeCase && caseInondee;
        }
    }

    public boolean isSpecialActionActive() {
        return specialActionActive;
    }

    public void setSpecialActionActive(boolean active) {
        this.specialActionActive = active;
    }

    public boolean isPiloteFlightValid(int newX, int newY) {
        // Check bounds
        if (newX < 0 || newX >= grille.getTaille() || newY < 0 || newY >= grille.getTaille()) {
            return false;
        }

        // Check if destination is not submerged
        return !grille.getTuile(newX, newY).isSubmergee();
    }
}