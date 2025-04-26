// 3. TileInitializer class (TileInitializer.java)
package controller;

import model.Grille;
import model.Tuile;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TileInitializer {
    private Grille grille;
    private Random random;
    private List<int[]> artefactTiles; // Track positions of artefact tiles

    public TileInitializer(Grille grille, Random random) {
        this.grille = grille;
        this.random = random;
        this.artefactTiles = new ArrayList<>();
    }

    public void initializeSpecialTiles() {
        // First, ensure all tiles are normal
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                grille.getTuile(i, j).setTypeSpecial(Tuile.TypeTuileSpeciale.NORMAL);
            }
        }

        List<int[]> placedPositions = new ArrayList<>();
        artefactTiles.clear();

        // Place HELICOPTERE
        List<int[]> availablePositions = new ArrayList<>();
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                availablePositions.add(new int[]{i, j});
            }
        }
        int[] heliPos = placeSpecialTile(availablePositions, Tuile.TypeTuileSpeciale.HELICOPTERE);
        if (heliPos != null) {
            placedPositions.add(heliPos);
        }

        // Place exactly two tiles for each artefact type
        Tuile.TypeTuileSpeciale[] artefactTypes = {
                Tuile.TypeTuileSpeciale.AIR,
                Tuile.TypeTuileSpeciale.EAU,
                Tuile.TypeTuileSpeciale.FEU,
                Tuile.TypeTuileSpeciale.TERRE
        };

        for (Tuile.TypeTuileSpeciale type : artefactTypes) {
            int placed = 0;
            while (placed < 2) {
                // Get all valid positions for this type
                List<int[]> validPositions = new ArrayList<>();
                for (int i = 0; i < grille.getTaille(); i++) {
                    for (int j = 0; j < grille.getTaille(); j++) {
                        if (grille.getTuile(i, j).getTypeSpecial() == Tuile.TypeTuileSpeciale.NORMAL &&
                                canPlaceArtefactType(placedPositions, type, i, j)) {
                            validPositions.add(new int[]{i, j});
                        }
                    }
                }

                if (!validPositions.isEmpty()) {
                    int index = random.nextInt(validPositions.size());
                    int[] pos = validPositions.get(index);
                    grille.getTuile(pos[0], pos[1]).setTypeSpecial(type);
                    placedPositions.add(pos);
                    artefactTiles.add(pos);
                    placed++;
                } else {
                    // If we can't place both tiles non-adjacently, reset and try again
                    initializeSpecialTiles();
                    return;
                }
            }
        }
    }

    private boolean arePositionsAdjacent(int x1, int y1, int x2, int y2) {
        // Check if positions are adjacent (including diagonally)
        return Math.abs(x1 - x2) <= 1 && Math.abs(y1 - y2) <= 1;
    }

    private boolean canPlaceArtefactType(List<int[]> existingPositions, Tuile.TypeTuileSpeciale type, int x, int y) {
        // Check if any existing tile of the same type is adjacent
        for (int[] pos : existingPositions) {
            if (grille.getTuile(pos[0], pos[1]).getTypeSpecial() == type &&
                    arePositionsAdjacent(x, y, pos[0], pos[1])) {
                return false;
            }
        }
        return true;
    }

    private int[] placeSpecialTile(List<int[]> availablePositions, Tuile.TypeTuileSpeciale type) {
        if (!availablePositions.isEmpty()) {
            int index = random.nextInt(availablePositions.size());
            int[] pos = availablePositions.remove(index);
            grille.getTuile(pos[0], pos[1]).setTypeSpecial(type);
            return pos;
        }
        return null;
    }

    public List<int[]> getArtefactTiles() {
        return artefactTiles;
    }
}