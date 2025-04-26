package view;

import model.Tuile;
import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;

public class GameView extends JFrame {
    // Static constant for tile size - changed from 128 to 96
    public static final int TILE_SIZE = 96;

    private GridTuileView gridTuileView;
    private JPanel gridPanel;
    private JButton finDeTourButton;
    private JButton assecherButton;
    private JLabel joueurLabel;
    private JLabel actionsLabel;
    private JLabel infoLabel;
    private JLabel player1InventoryLabel;
    private JLabel player2InventoryLabel;
    private JLabel sharedArtefactsLabel;
    private int taille;

    public GameView(int taille) {
        this.taille = taille;
        setTitle("L'Île Interdite");

        // Set fixed size based on tile size
        int width = taille * TILE_SIZE;
        int height = width + 300; // Additional height for controls
        setSize(width, height);
        setResizable(false); // Disable resizing
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Configure custom font for larger emojis
        Font largeEmojiFont = new Font("Dialog", Font.PLAIN, 20);
        Font regularFont = new Font("Dialog", Font.PLAIN, 14);

        // Setup grid tuile view with fixed dimensions
        gridTuileView = new GridTuileView(taille, 0);

        // Wrap GridTuileView in a panel with fixed dimensions
        gridPanel = new JPanel();
        gridPanel.add(gridTuileView, BorderLayout.CENTER);
        gridPanel.setSize(width, width);

        // No scroll pane
        add(gridPanel, BorderLayout.CENTER);

        // Create main info panel with padding
        JPanel mainInfoPanel = new JPanel(new BorderLayout(0, 10));
        mainInfoPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        // Top status panel (player info and actions)
        JPanel statusPanel = new JPanel(new BorderLayout());
        joueurLabel = new JLabel("Joueur : ", SwingConstants.LEFT);
        actionsLabel = new JLabel("Actions restantes : 3", SwingConstants.RIGHT);
        joueurLabel.setFont(regularFont);
        actionsLabel.setFont(regularFont);
        statusPanel.add(joueurLabel, BorderLayout.WEST);
        statusPanel.add(actionsLabel, BorderLayout.EAST);

        // Center panel for player inventories and info
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));

        // Welcome message at top of center panel
        infoLabel = new JLabel("Bienvenue sur L'Île Interdite !", SwingConstants.CENTER);
        infoLabel.setFont(regularFont);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Player inventories panel (simplified)
        JPanel inventoryPanel = new JPanel(new GridLayout(1, 2, 50, 0));
        inventoryPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        player1InventoryLabel = new JLabel("🚶 Clés: ", SwingConstants.LEFT);
        player1InventoryLabel.setFont(regularFont);

        player2InventoryLabel = new JLabel("🧍 Clés: ", SwingConstants.RIGHT);
        player2InventoryLabel.setFont(regularFont);

        inventoryPanel.add(player1InventoryLabel);
        inventoryPanel.add(player2InventoryLabel);

        centerPanel.add(infoLabel, BorderLayout.NORTH);
        centerPanel.add(inventoryPanel, BorderLayout.CENTER);

        // Bottom panel (simplified)
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 10));

        sharedArtefactsLabel = new JLabel("Artefacts: ", SwingConstants.CENTER);
        sharedArtefactsLabel.setFont(regularFont);
        sharedArtefactsLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 20, 0));

        finDeTourButton = new JButton("Fin de Tour");
        assecherButton = new JButton("Assécher");
        finDeTourButton.setFont(regularFont);
        assecherButton.setFont(regularFont);

        buttonPanel.add(finDeTourButton);
        buttonPanel.add(assecherButton);

        // Center the button panel
        JPanel buttonContainer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonContainer.add(buttonPanel);

        bottomPanel.add(sharedArtefactsLabel, BorderLayout.NORTH);
        bottomPanel.add(buttonContainer, BorderLayout.CENTER);

        // Add all sections to main panel
        mainInfoPanel.add(statusPanel, BorderLayout.NORTH);
        mainInfoPanel.add(centerPanel, BorderLayout.CENTER);
        mainInfoPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainInfoPanel, BorderLayout.SOUTH);
    }

    /**
     * Initialize the grid with tuiles
     * @param tuiles The 2D array of tuiles from the model
     */
    public void initializeGrid(Tuile[][] tuiles) {
        gridTuileView.initializeGrid(tuiles);
    }

    /**
     * Update the visual representation of a specific tuile
     */
    public void updateTuile(int x, int y) {
        gridTuileView.updateTuile(x, y);
    }

    /**
     * Update all tuiles in the grid
     */
    public void updateAllTuiles() {
        gridTuileView.updateAllTuiles();
    }

    /**
     * Highlight a specific tuile (for possible moves, etc.)
     */
    public void highlightTuile(int x, int y, boolean highlight) {
        gridTuileView.highlightTuile(x, y, highlight);
    }

    /**
     * Get the TuileView at the specified coordinates
     */
    public TuileView getTuileView(int x, int y) {
        return gridTuileView.getTuileView(x, y);
    }

    /**
     * Add an action listener to a specific tuile
     */
    public void addTuileActionListener(int x, int y, ActionListener listener) {
        gridTuileView.addTuileActionListener(x, y, listener);
    }

    /**
     * Get the GridTuileView component
     */
    public GridTuileView getGridTuileView() {
        return gridTuileView;
    }

    // Getters for UI components
    public JButton getFinDeTourButton() {
        return finDeTourButton;
    }

    public JButton getAssecherButton() {
        return assecherButton;
    }

    public void setJoueurLabel(String nom) {
        joueurLabel.setText("Joueur : " + nom);
    }

    public void setActionsLabel(int actions) {
        actionsLabel.setText("Actions restantes : " + actions);
    }

    public void setInventory(String player1Keys, String player2Keys, String sharedArtefacts) {
        player1InventoryLabel.setText("🚶 Clés: " + player1Keys);
        player2InventoryLabel.setText("🧍 Clés: " + player2Keys);
        sharedArtefactsLabel.setText("Artefacts: " + sharedArtefacts);
    }

    public void echo(String message) {
        infoLabel.setText(message);
    }
}