package view;

import java.awt.*;
import javax.swing.*;

public class GameView extends JFrame {
    private JPanel gridPanel;
    private JButton[][] buttons;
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
        setSize(600, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Configure custom font for larger emojis
        Font largeEmojiFont = new Font("Dialog", Font.PLAIN, 20);
        Font regularFont = new Font("Dialog", Font.PLAIN, 14);

        // Setup grid panel
        gridPanel = new JPanel(new GridLayout(taille, taille));
        buttons = new JButton[taille][taille];
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                buttons[i][j] = new JButton();
                buttons[i][j].setOpaque(true);
                buttons[i][j].setContentAreaFilled(true);
                buttons[i][j].setBorderPainted(true);
                buttons[i][j].setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                buttons[i][j].setFont(largeEmojiFont);
                gridPanel.add(buttons[i][j]);
            }
        }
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

        // Center panel for player inventories
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        
        // Welcome message at top of center panel
        infoLabel = new JLabel("Bienvenue sur L'Île Interdite !", SwingConstants.CENTER);
        infoLabel.setFont(regularFont);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Player inventories panel
        JPanel inventoryPanel = new JPanel(new GridLayout(1, 2, 50, 0));
        inventoryPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        // Player 1 inventory (left)
        player1InventoryLabel = new JLabel("🚶 Clés: ", SwingConstants.LEFT);
        player1InventoryLabel.setFont(regularFont);
        
        // Player 2 inventory (right)
        player2InventoryLabel = new JLabel("🧍 Clés: ", SwingConstants.RIGHT);
        player2InventoryLabel.setFont(regularFont);
        
        inventoryPanel.add(player1InventoryLabel);
        inventoryPanel.add(player2InventoryLabel);

        // Add components to center panel
        centerPanel.add(infoLabel, BorderLayout.NORTH);
        centerPanel.add(inventoryPanel, BorderLayout.CENTER);

        // Bottom panel for artifacts and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 10));
        
        // Artifacts panel
        sharedArtefactsLabel = new JLabel("Artefacts: ", SwingConstants.CENTER);
        sharedArtefactsLabel.setFont(regularFont);
        sharedArtefactsLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        buttonPanel.setPreferredSize(new Dimension(200, 70));
        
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

    public JButton getButton(int x, int y) {
        return buttons[x][y];
    }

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
