package controller;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import model.Grille;
import model.Tuile;
import java.util.List;
import java.util.Random;

public class TileInitializerTest {
    private Grille grille;
    private TileInitializer tileInitializer;
    private Random random;

    @BeforeEach
    public void setUp() {
        grille = new Grille(6);
        // Use a fixed seed for reproducible tests
        random = new Random(12345);
        tileInitializer = new TileInitializer(grille, random);
    }

    @Test
    @DisplayName("Test special tiles initialization")
    public void testInitializeSpecialTiles() {
        tileInitializer.initializeSpecialTiles();

        // Check that exactly one helicopter tile exists
        int helicopterCount = 0;
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                if (grille.getTuile(i, j).getTypeSpecial() == Tuile.TypeTuileSpeciale.HELICOPTERE) {
                    helicopterCount++;
                }
            }
        }
        assertEquals(1, helicopterCount, "There should be exactly one helicopter tile");

        // Check that there are exactly two tiles for each artifact type
        int airCount = 0, waterCount = 0, fireCount = 0, earthCount = 0;
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                switch (grille.getTuile(i, j).getTypeSpecial()) {
                    case AIR:
                        airCount++;
                        break;
                    case EAU:
                        waterCount++;
                        break;
                    case FEU:
                        fireCount++;
                        break;
                    case TERRE:
                        earthCount++;
                        break;
                }
            }
        }

        assertEquals(2, airCount, "There should be exactly two AIR tiles");
        assertEquals(2, waterCount, "There should be exactly two EAU tiles");
        assertEquals(2, fireCount, "There should be exactly two FEU tiles");
        assertEquals(2, earthCount, "There should be exactly two TERRE tiles");
    }

    @Test
    @DisplayName("Test artifact tiles tracking")
    public void testArtefactTilesTracking() {
        tileInitializer.initializeSpecialTiles();

        List<int[]> artefactTiles = tileInitializer.getArtefactTiles();

        // Should have tracked 8 artifact tiles (2 for each of the 4 types)
        assertEquals(8, artefactTiles.size(), "Should track 8 artifact tiles");

        // Verify that each position in the list corresponds to an actual artifact tile
        for (int[] pos : artefactTiles) {
            Tuile.TypeTuileSpeciale tileType = grille.getTuile(pos[0], pos[1]).getTypeSpecial();
            assertTrue(
                    tileType == Tuile.TypeTuileSpeciale.AIR ||
                            tileType == Tuile.TypeTuileSpeciale.EAU ||
                            tileType == Tuile.TypeTuileSpeciale.FEU ||
                            tileType == Tuile.TypeTuileSpeciale.TERRE,
                    "Tracked position should be an artifact tile"
            );
        }
    }

    @Test
    @DisplayName("Test that artifact tiles of same type are not adjacent")
    public void testArtefactTilesNotAdjacent() {
        tileInitializer.initializeSpecialTiles();

        // For each artifact type, find its tiles and ensure they're not adjacent
        for (Tuile.TypeTuileSpeciale type : new Tuile.TypeTuileSpeciale[]{
                Tuile.TypeTuileSpeciale.AIR,
                Tuile.TypeTuileSpeciale.EAU,
                Tuile.TypeTuileSpeciale.FEU,
                Tuile.TypeTuileSpeciale.TERRE
        }) {
            int[] pos1 = null;
            int[] pos2 = null;

            // Find both tiles of this type
            for (int i = 0; i < grille.getTaille(); i++) {
                for (int j = 0; j < grille.getTaille(); j++) {
                    if (grille.getTuile(i, j).getTypeSpecial() == type) {
                        if (pos1 == null) {
                            pos1 = new int[]{i, j};
                        } else {
                            pos2 = new int[]{i, j};
                            break;
                        }
                    }
                }
                if (pos2 != null) break;
            }

            // Both positions should be found
            assertNotNull(pos1, "First tile of type " + type + " should exist");
            assertNotNull(pos2, "Second tile of type " + type + " should exist");

            // Check that they are not adjacent
            boolean areAdjacent = Math.abs(pos1[0] - pos2[0]) <= 1 && Math.abs(pos1[1] - pos2[1]) <= 1;
            assertFalse(areAdjacent, "Tiles of type " + type + " should not be adjacent");
        }
    }
}