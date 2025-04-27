package view;

import model.Tuile;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class GridTuileView extends JPanel {
    private TuileView[][] tuileViews;
    private final int taille;
    private final int gridGap;

    public GridTuileView(int taille) {
        this(taille, 0); // Default with no gap
    }

    public GridTuileView(int taille, int gridGap) {
        this.taille = taille;
        this.gridGap = gridGap;
        this.tuileViews = new TuileView[taille][taille];

        setLayout(new GridLayout(taille, taille, gridGap, gridGap));

        // Initialisation avec des Panels vides
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                JPanel emptyPanel = new JPanel();
                emptyPanel.setPreferredSize(new Dimension(GameView.TILE_SIZE, GameView.TILE_SIZE));
                emptyPanel.setOpaque(false);
                add(emptyPanel);
            }
        }
    }

    // Initialisation des tuiles
    public void initializeGrid(Tuile[][] tuiles) {
        removeAll();
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                if (tuiles[i][j] != null) {
                    tuileViews[i][j] = new TuileView(tuiles[i][j], GameView.TILE_SIZE);
                    tuileViews[i][j].setMaximumSize(new Dimension(GameView.TILE_SIZE, GameView.TILE_SIZE));
                    tuileViews[i][j].setPreferredSize(new Dimension(GameView.TILE_SIZE, GameView.TILE_SIZE));
                    add(tuileViews[i][j]);
                } else {
                    JPanel emptyPanel = new JPanel();
                    emptyPanel.setPreferredSize(new Dimension(GameView.TILE_SIZE, GameView.TILE_SIZE));
                    emptyPanel.setBackground(Color.BLACK);
                    add(emptyPanel);
                }
            }
        }

        updateAllTuiles();
        revalidate();
        repaint();
    }

    // Getter de TuileView
    public TuileView getTuileView(int x, int y) {
        if (x < 0 || x >= taille || y < 0 || y >= taille) {
            return null;
        }
        return tuileViews[x][y];
    }

    // Ajout d'un ActionListener à une Tuile
    public void addTuileActionListener(int x, int y, ActionListener listener) {
        if (x >= 0 && x < taille && y >= 0 && y < taille && tuileViews[x][y] != null) {
            tuileViews[x][y].addActionListener(listener);
        }
    }

    // M.à.J de l'affichage d'une tuile
    public void updateTuile(int x, int y) {
        if (x >= 0 && x < taille && y >= 0 && y < taille && tuileViews[x][y] != null) {
            tuileViews[x][y].updateView();
        }
    }

    // M.à.J de l'affichage de toutes les tuiles de la grille
    public void updateAllTuiles() {
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                if (tuileViews[i][j] != null) {
                    tuileViews[i][j].updateView();
                }
            }
        }
    }

    // Gestion de l'highlighting
    public void highlightTuile(int x, int y, boolean highlight) {
        if (x >= 0 && x < taille && y >= 0 && y < taille && tuileViews[x][y] != null) {
            tuileViews[x][y].setHighlighted(highlight);
        }
    }
    public void clearAllHighlights() {
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                if (tuileViews[i][j] != null) {
                    tuileViews[i][j].setHighlighted(false);
                }
            }
        }
    }
}