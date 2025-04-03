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
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                tuiles[i][j] = new Tuile("Tuile " + i + "," + j);
            }
        }
    }

    public Tuile getTuile(int x, int y) { return tuiles[x][y]; }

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

    public int getTaille() {
        return taille;
    }
}