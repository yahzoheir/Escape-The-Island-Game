package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Grille {
    private Tuile[][] tuiles;
    private int taille;
    private Random random;

    public Grille(int taille) {
        this.taille = taille;
        this.random = new Random();
        tuiles = new Tuile[taille][taille];
        
        // Initialisation des tuiles
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                tuiles[i][j] = new Tuile("Tuile " + i + "," + j);
            }
        }

        // Placement des tuiles spéciales
        placeSpecialTiles();
    }

    private void placeSpecialTiles() {
        List<int[]> availablePositions = new ArrayList<>();
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                availablePositions.add(new int[]{i, j});
            }
        }

        // Placement de l'Helicoptere
        placeSpecialTile(availablePositions, Tuile.TypeTuileSpeciale.HELICOPTERE);
        
        // Placement des artéfacts
        placeSpecialTile(availablePositions, Tuile.TypeTuileSpeciale.AIR);
        placeSpecialTile(availablePositions, Tuile.TypeTuileSpeciale.EAU);
        placeSpecialTile(availablePositions, Tuile.TypeTuileSpeciale.FEU);
        placeSpecialTile(availablePositions, Tuile.TypeTuileSpeciale.TERRE);
    }

    // Fonction auxiliaire de placement des tuiles spéciales
    private void placeSpecialTile(List<int[]> availablePositions, Tuile.TypeTuileSpeciale type) {
        if (!availablePositions.isEmpty()) {
            int index = random.nextInt(availablePositions.size());
            int[] pos = availablePositions.remove(index);
            tuiles[pos[0]][pos[1]].setTypeSpecial(type);
        }
    }

    // Getters
    public Tuile getTuile(int x, int y) { return tuiles[x][y]; }
    public Tuile[][] getTuiles() { return tuiles; }
    public int getTaille() {
        return taille;
    }

    // Legacy : Gestion de l'inondation
    public void inonderTroisTuiles() {
        List<Tuile> tuilesDisponibles = new ArrayList<>();
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                if (!tuiles[i][j].isSubmergee()) {
                    tuilesDisponibles.add(tuiles[i][j]);
                }
            }
        }

        for (int i = 0; i < 3 && !tuilesDisponibles.isEmpty(); i++) {
            int index = random.nextInt(tuilesDisponibles.size());
            tuilesDisponibles.get(index).inonder();
            tuilesDisponibles.remove(index);
        }
    }
}