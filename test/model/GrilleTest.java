package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GrilleTest {

    private Grille grille;
    private final int TAILLE = 5;

    @BeforeEach
    public void setUp() {
        grille = new Grille(TAILLE);
    }

    @Test
    public void testInitialisationGrille() {
        assertEquals(TAILLE, grille.getTaille());
        Tuile[][] tuiles = grille.getTuiles();
        assertEquals(TAILLE, tuiles.length);
        for (int i = 0; i < TAILLE; i++) {
            assertEquals(TAILLE, tuiles[i].length);
            for (int j = 0; j < TAILLE; j++) {
                assertNotNull(tuiles[i][j]);
                assertTrue(tuiles[i][j].getNom().startsWith("Tuile "));
            }
        }
    }

    @Test
    public void testTuilesSpecialesPlacees() {
        int helico = 0, air = 0, eau = 0, feu = 0, terre = 0;
        Tuile[][] tuiles = grille.getTuiles();

        for (int i = 0; i < TAILLE; i++) {
            for (int j = 0; j < TAILLE; j++) {
                Tuile.TypeTuileSpeciale type = tuiles[i][j].getTypeSpecial();
                switch (type) {
                    case HELICOPTERE -> helico++;
                    case AIR -> air++;
                    case EAU -> eau++;
                    case FEU -> feu++;
                    case TERRE -> terre++;
                }
            }
        }

        assertEquals(1, helico, "Il doit y avoir 1 tuile HELICOPTERE");
        assertEquals(1, air, "Il doit y avoir 1 tuile AIR");
        assertEquals(1, eau, "Il doit y avoir 1 tuile EAU");
        assertEquals(1, feu, "Il doit y avoir 1 tuile FEU");
        assertEquals(1, terre, "Il doit y avoir 1 tuile TERRE");
    }
}
