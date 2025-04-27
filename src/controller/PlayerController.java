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

    // Vérification du potentiel déplacement du joueur
    public boolean estDeplacementValide(Joueur joueur, int newX, int newY) {
        if (newX < 0 || newX >= grille.getTaille() || newY < 0 || newY >= grille.getTaille()) {
            return false;
        }

        int currentX = joueur.getX();
        int currentY = joueur.getY();

        // L'Explorateur peut faire des mouvements en diagonale
        if (joueur instanceof Explorateur) {
            boolean estAdjacenteOuDiagonale = (Math.abs(newX - currentX) <= 1 && Math.abs(newY - currentY) <= 1);
            boolean caseNonSubmergee = !grille.getTuile(newX, newY).isSubmergee();
            return estAdjacenteOuDiagonale && caseNonSubmergee;
        }
        // Le Plongeur peut se déplacer sur des cases submergées
        else if (joueur instanceof Plongeur) {
            boolean estAdjacente = (Math.abs(newX - currentX) == 1 && newY == currentY) ||
                    (Math.abs(newY - currentY) == 1 && newX == currentX);

            return estAdjacente;
        }
        // Mouvements "classiques"
        else {
            boolean estAdjacente = (Math.abs(newX - currentX) == 1 && newY == currentY) ||
                    (Math.abs(newY - currentY) == 1 && newX == currentX);
            boolean caseNonSubmergee = !grille.getTuile(newX, newY).isSubmergee();
            return estAdjacente && caseNonSubmergee;
        }
    }

    // Vérification du potentiel assèchement de la case par le joueur courant
    public boolean estAssechementValide(Joueur joueur, int newX, int newY) {
        if (newX < 0 || newX >= grille.getTaille() || newY < 0 || newY >= grille.getTaille()) {
            return false;
        }

        int currentX = joueur.getX();
        int currentY = joueur.getY();

        // L'Explorateur peut assécher en diagonale
        if (joueur instanceof Explorateur) {
            boolean estAdjacenteOuMemeCase = (Math.abs(newX - currentX) <= 1 && Math.abs(newY - currentY) <= 1);
            boolean caseInondee = grille.getTuile(newX, newY).isInondee();
            return estAdjacenteOuMemeCase && caseInondee;
        }
        // Assèchement "classique"
        else {
            boolean estAdjacenteOuMemeCase = (newX == currentX && newY == currentY) ||
                    (Math.abs(newX - currentX) == 1 && newY == currentY) ||
                    (Math.abs(newY - currentY) == 1 && newX == currentX);
            boolean caseInondee = grille.getTuile(newX, newY).isInondee();
            return estAdjacenteOuMemeCase && caseInondee;
        }
    }

    // Gestion des actions spéciales actives des joueurs
    public boolean isSpecialActionActive() {
        return specialActionActive;
    }

    public void setSpecialActionActive(boolean active) {
        this.specialActionActive = active;
    }

    // Gestion du vol (action spéciale du Pilote)
    public boolean isPiloteFlightValid(int newX, int newY) {
        if (newX < 0 || newX >= grille.getTaille() || newY < 0 || newY >= grille.getTaille()) {
            return false;
        }

        return !grille.getTuile(newX, newY).isSubmergee();
    }
}