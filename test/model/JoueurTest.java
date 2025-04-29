package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class JoueurTest {

    private Joueur joueur1;
    private Joueur joueur2;

    @BeforeEach
    public void setUp() {
        joueur1 = new Joueur("Alice", 0, 0);
        joueur2 = new Joueur("Bob", 1, 1);
    }

    @Test
    public void testCreationJoueur() {
        assertEquals("Alice", joueur1.getNom());
        assertEquals(0, joueur1.getX());
        assertEquals(0, joueur1.getY());
        assertTrue(joueur1.getCles().isEmpty());
        assertTrue(joueur1.getArtefacts().isEmpty());
    }

    @Test
    public void testAjoutCle() {
        joueur1.addCle(TypeCle.EAU);
        assertEquals(1, joueur1.getCles().size());
        assertTrue(joueur1.getCles().contains(TypeCle.EAU));
    }

    @Test
    public void testAjoutArtefact() {
        joueur1.addArtefact(TypeArtefact.FEU);
        assertEquals(1, joueur1.getArtefacts().size());
        assertTrue(joueur1.getArtefacts().contains(TypeArtefact.FEU));
    }

    @Test
    public void testDeplacement() {
        joueur1.deplacer(2, 3);
        assertEquals(2, joueur1.getX());
        assertEquals(3, joueur1.getY());
    }

    @Test
    public void testGiveKeyTo() {
        joueur1.addCle(TypeCle.TERRE);
        boolean result = joueur1.giveKeyTo(joueur2, TypeCle.TERRE);
        assertTrue(result);
        assertFalse(joueur1.getCles().contains(TypeCle.TERRE));
        assertTrue(joueur2.getCles().contains(TypeCle.TERRE));
    }

    @Test
    public void testGiveKeyFailsIfKeyAbsent() {
        boolean result = joueur1.giveKeyTo(joueur2, TypeCle.FEU);
        assertFalse(result);
    }

    @Test
    public void testKeyCount() {
        joueur1.addCle(TypeCle.EAU);
        joueur1.addCle(TypeCle.EAU);
        joueur1.addCle(TypeCle.FEU);

        var counts = joueur1.getKeyCounts();
        assertEquals(2, counts.get(TypeCle.EAU));
        assertEquals(1, counts.get(TypeCle.FEU));
    }

    @Test
    public void testSpecialActionFlag() {
        assertFalse(joueur1.hasUsedSpecialActionThisTurn());
        joueur1.setHasUsedSpecialActionThisTurn(true);
        assertTrue(joueur1.hasUsedSpecialActionThisTurn());
    }
}
