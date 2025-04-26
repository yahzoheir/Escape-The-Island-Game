package view;

import model.Tuile;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * GridTuileView handles the grid of tiles in the Forbidden Island game.
 * It manages the grid panel and its tile views, allowing for easy resizing.
 */
public class GridTuileView extends JPanel {
    private TuileView[][] tuileViews;
    private final int taille;
    private final int gridGap;

    /**
     * Create a new GridTuileView with default settings
     * @param taille The size of the grid (taille x taille)
     */
    public GridTuileView(int taille) {
        this(taille, 0); // Default with no gap
    }

    /**
     * Create a new GridTuileView with custom settings
     * @param taille The size of the grid (taille x taille)
     * @param gridGap The gap between cells in pixels
     */
    public GridTuileView(int taille, int gridGap) {
        this.taille = taille;
        this.gridGap = gridGap;
        this.tuileViews = new TuileView[taille][taille];

        // Use GridLayout with the specified gap
        setLayout(new GridLayout(taille, taille, gridGap, gridGap));

        // Initialize with empty panels
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                JPanel emptyPanel = new JPanel();
                emptyPanel.setPreferredSize(new Dimension(GameView.TILE_SIZE, GameView.TILE_SIZE));
                emptyPanel.setOpaque(false);
                add(emptyPanel);
            }
        }
    }

    /**
     * Initialize the grid with tuiles
     * @param tuiles The 2D array of tuiles from the model
     */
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
                    // For null tuiles
                    JPanel emptyPanel = new JPanel();
                    emptyPanel.setPreferredSize(new Dimension(GameView.TILE_SIZE, GameView.TILE_SIZE));
                    emptyPanel.setBackground(Color.BLACK); // Match the grid background
                    add(emptyPanel);
                }
            }
        }

        updateAllTuiles();
        revalidate();
        repaint();
    }

    /**
     * Get the TuileView at the specified coordinates
     */
    public TuileView getTuileView(int x, int y) {
        if (x < 0 || x >= taille || y < 0 || y >= taille) {
            return null;
        }
        return tuileViews[x][y];
    }

    /**
     * Add an action listener to a specific tuile
     */
    public void addTuileActionListener(int x, int y, ActionListener listener) {
        if (x >= 0 && x < taille && y >= 0 && y < taille && tuileViews[x][y] != null) {
            tuileViews[x][y].addActionListener(listener);
        }
    }

    /**
     * Update the visual representation of a specific tuile
     */
    public void updateTuile(int x, int y) {
        if (x >= 0 && x < taille && y >= 0 && y < taille && tuileViews[x][y] != null) {
            tuileViews[x][y].updateView();
        }
    }

    /**
     * Update all tuiles in the grid
     */
    public void updateAllTuiles() {
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                if (tuileViews[i][j] != null) {
                    tuileViews[i][j].updateView();
                }
            }
        }
    }

    /**
     * Highlight a specific tuile (for possible moves, etc.)
     */
    public void highlightTuile(int x, int y, boolean highlight) {
        if (x >= 0 && x < taille && y >= 0 && y < taille && tuileViews[x][y] != null) {
            tuileViews[x][y].setHighlighted(highlight);
        }
    }

    /**
     * Clear all highlights in the grid
     */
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