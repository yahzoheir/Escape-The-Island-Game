package controller;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.Explorateur;
import model.Grille;
import model.Ingenieur;
import model.Plongeur;

public class PlayerControllerTest {
    private PlayerController playerController;
    private Grille grille;
    private Ingenieur normalJoueur;
    private Explorateur explorateur;
    private Plongeur plongeur;

    @BeforeEach
    public void setUp() {
        grille = new Grille(6);
        playerController = new PlayerController(null, grille);

        normalJoueur = new Ingenieur(2, 2);
        explorateur = new Explorateur(2, 2);
        plongeur = new Plongeur(2, 2);
    }

    @Test
    public void testNormalPlayerMovement() {
        assertTrue(playerController.estDeplacementValide(normalJoueur, 2, 3));
        assertTrue(playerController.estDeplacementValide(normalJoueur, 2, 1));
        assertTrue(playerController.estDeplacementValide(normalJoueur, 3, 2));
        assertTrue(playerController.estDeplacementValide(normalJoueur, 1, 2));

        assertFalse(playerController.estDeplacementValide(normalJoueur, 3, 3));
        assertFalse(playerController.estDeplacementValide(normalJoueur, 1, 1));

        assertFalse(playerController.estDeplacementValide(normalJoueur, 4, 4));
        assertFalse(playerController.estDeplacementValide(normalJoueur, 0, 0));
    }

    @Test
    public void testExplorateurMovement() {
        assertTrue(playerController.estDeplacementValide(explorateur, 2, 3));
        assertTrue(playerController.estDeplacementValide(explorateur, 2, 1));
        assertTrue(playerController.estDeplacementValide(explorateur, 3, 2));
        assertTrue(playerController.estDeplacementValide(explorateur, 1, 2));

        assertTrue(playerController.estDeplacementValide(explorateur, 3, 3));
        assertTrue(playerController.estDeplacementValide(explorateur, 1, 1));
        assertTrue(playerController.estDeplacementValide(explorateur, 3, 1));
        assertTrue(playerController.estDeplacementValide(explorateur, 1, 3));

        assertFalse(playerController.estDeplacementValide(explorateur, 4, 4));
        assertFalse(playerController.estDeplacementValide(explorateur, 0, 0));
    }

    @Test
    public void testPlongeurMovement() {
        grille.getTuile(3, 2).inonder();
        grille.getTuile(3, 2).inonder();

        assertFalse(playerController.estDeplacementValide(normalJoueur, 3, 2));

        assertTrue(playerController.estDeplacementValide(plongeur, 3, 2));
    }

    @Test
    public void testNormalPlayerDrying() {
        grille.getTuile(2, 3).inonder();
        grille.getTuile(3, 2).inonder();
        grille.getTuile(2, 2).inonder();

        assertTrue(playerController.estAssechementValide(normalJoueur, 2, 2)); // Current position
        assertTrue(playerController.estAssechementValide(normalJoueur, 2, 3)); // Adjacent
        assertTrue(playerController.estAssechementValide(normalJoueur, 3, 2)); // Adjacent

        assertFalse(playerController.estAssechementValide(normalJoueur, 3, 3));

        assertFalse(playerController.estAssechementValide(normalJoueur, 1, 2));
    }

    @Test
    public void testExplorateurDrying() {
        grille.getTuile(3, 3).inonder();

        assertTrue(playerController.estAssechementValide(explorateur, 3, 3));
    }

    @Test
    public void testSpecialActionState() {
        assertFalse(playerController.isSpecialActionActive());

        playerController.setSpecialActionActive(true);
        assertTrue(playerController.isSpecialActionActive());

        playerController.setSpecialActionActive(false);
        assertFalse(playerController.isSpecialActionActive());
    }

    @Test
    public void testPiloteFlightValid() {
        assertTrue(playerController.isPiloteFlightValid(0, 0));
        assertTrue(playerController.isPiloteFlightValid(5, 5));

        grille.getTuile(4, 4).inonder();
        grille.getTuile(4, 4).inonder();
        assertFalse(playerController.isPiloteFlightValid(4, 4));

        assertFalse(playerController.isPiloteFlightValid(-1, 0));
        assertFalse(playerController.isPiloteFlightValid(0, -1));
        assertFalse(playerController.isPiloteFlightValid(6, 0));
        assertFalse(playerController.isPiloteFlightValid(0, 6));
    }
}