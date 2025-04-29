package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TuileTest {

    private Tuile tuile;

    @BeforeEach
    public void setUp() {
        tuile = new Tuile("Temple de l'Eau");
    }

    @Test
    public void testInitialisation() {
        assertEquals("Temple de l'Eau", tuile.getNom());
        assertEquals(Tuile.Etat.NORMALE, tuile.getEtat());
        assertEquals(Tuile.TypeTuileSpeciale.NORMAL, tuile.getTypeSpecial());
        assertFalse(tuile.isInondee());
        assertFalse(tuile.isSubmergee());
    }

    @Test
    public void testInonderDepuisNormale() {
        tuile.inonder();
        assertEquals(Tuile.Etat.INONDEE, tuile.getEtat());
        assertTrue(tuile.isInondee());
        assertFalse(tuile.isSubmergee());
    }

    @Test
    public void testInonderDepuisInondee() {
        tuile.inonder(); // devient INONDEE
        tuile.inonder(); // devient SUBMERGEE
        assertEquals(Tuile.Etat.SUBMERGEE, tuile.getEtat());
        assertFalse(tuile.isInondee());
        assertTrue(tuile.isSubmergee());
    }

    @Test
    public void testInonderDepuisSubmergee() {
        tuile.inonder();
        tuile.inonder(); // maintenant SUBMERGEE
        tuile.inonder(); // devrait rester SUBMERGEE
        assertEquals(Tuile.Etat.SUBMERGEE, tuile.getEtat());
    }

    @Test
    public void testAssecherDepuisInondee() {
        tuile.inonder(); // devient INONDEE
        tuile.assecher(); // revient à NORMALE
        assertEquals(Tuile.Etat.NORMALE, tuile.getEtat());
    }

    @Test
    public void testAssecherDepuisNormaleNeChangeRien() {
        tuile.assecher();
        assertEquals(Tuile.Etat.NORMALE, tuile.getEtat());
    }

    @Test
    public void testAssecherDepuisSubmergeeNeChangeRien() {
        tuile.inonder();
        tuile.inonder(); // SUBMERGEE
        tuile.assecher(); // doit rester SUBMERGEE
        assertEquals(Tuile.Etat.SUBMERGEE, tuile.getEtat());
    }

    @Test
    public void testSetTypeSpecial() {
        tuile.setTypeSpecial(Tuile.TypeTuileSpeciale.EAU);
        assertEquals(Tuile.TypeTuileSpeciale.EAU, tuile.getTypeSpecial());
    }
}
