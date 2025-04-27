package view;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import model.*;

public class GameView extends JPanel {
    // Static constant for tile size - changed from 128 to 96
    public static final int TILE_SIZE = 96;

    private GridTuileView gridTuileView;
    private JPanel gridPanel;
    private JButton finDeTourButton;
    private JButton assecherButton;
    private JButton specialActionsButton;
    private JButton replayButton;
    private JButton menuButton;
    private JButton donnerCleButton;
    private JPanel gameButtonsPanel;
    private JPanel gameOverButtonsPanel;
    private JLabel actionsLabel;
    private JTextArea logPanel;
    private JPanel playersPanel;
    private ArrayList<PlayerUIView> playerPanels = new ArrayList<>();
    private JPanel backgroundPanel;
    private int taille;

    // Player panel components
    private PlayerUIView player1Panel;
    private PlayerUIView player2Panel;

    // Artifacts panel
    private JPanel artifactsPanel;
    private JLabel artifactsLabel;

    // Icons for keys and artifacts
    private ImageIcon airIcon;
    private ImageIcon waterIcon;
    private ImageIcon fireIcon;
    private ImageIcon earthIcon;

    private Image backgroundImage;

    private boolean keyExchangeMode;

    public GameView(int taille) {
        this.taille = taille;

        int gridSize = taille * TILE_SIZE;
        int margin = 20;
        int infoWidth = 350;
        int windowWidth = gridSize + infoWidth + margin * 3;
        int windowHeight = gridSize + margin * 4;

        setSize(windowWidth, windowHeight);
        setLayout(null);
        setBackground(new Color(0xc0d470));

        // Load icons for keys and artifacts
        loadIcons();

        // Configure fonts
        Font largeEmojiFont = new Font("Dialog", Font.PLAIN, 20);
        Font regularFont = new Font("SansSerif", Font.PLAIN, 14);
        Font headingFont = new Font("SansSerif", Font.BOLD, 16);

        // Setup grid tuile view with fixed dimensions
        gridTuileView = new GridTuileView(taille, 0);

        // Background Panel
        try {
            backgroundImage = ImageIO.read(new File("resources/images/background_grid.png"));
        } catch (Exception e) {
            System.err.println("Error loading background image: " + e.getMessage());
            e.printStackTrace();
        }
        backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        backgroundPanel.setOpaque(false);
        backgroundPanel.setBounds(0, 0, 616, 624);
        add(backgroundPanel);

        // GRID PANEL
        gridPanel = new JPanel();
        gridPanel.setLayout(new BorderLayout());
        gridPanel.add(gridTuileView, BorderLayout.CENTER);
        gridPanel.setBounds(margin, margin, gridSize, gridSize);
        add(gridPanel);

        setComponentZOrder(backgroundPanel, getComponentCount() - 1);

        // INFO PANEL
        JPanel mainInfoPanel = new JPanel();
        mainInfoPanel.setLayout(new BoxLayout(mainInfoPanel, BoxLayout.Y_AXIS));
        mainInfoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainInfoPanel.setBounds(gridSize + margin * 2, margin, infoWidth, gridSize);
        add(mainInfoPanel);

        // ==================== PLAYERS PANEL ====================
        // Create a wrapper panel for label + playersPanel
        JPanel playersContainer = new JPanel();
        playersContainer.setLayout(new BoxLayout(playersContainer, BoxLayout.Y_AXIS));
        playersContainer.setBackground(new Color(0xc0d470));

        // Create the label "Joueurs"
        JLabel joueursLabel = new JLabel("Joueurs");
        joueursLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        joueursLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

// Update the setup in the constructor
        playersPanel = new JPanel(new GridLayout(2, 2, 10, 10)); // 2x2 grid for 4 players
        playersPanel.setBackground(new Color(0xc0d470));
        playersPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

// Create player UI views for all players
//        for (int i = 0; i < 4; i++) {
//            String playerType;
//            switch (i) {
//                case 0: playerType = "Explorateur"; break;
//                case 1: playerType = "Ingenieur"; break;
//                case 2: playerType = "Pilote"; break;
//                case 3: playerType = "Plongeur"; break;
//                default: playerType = "Joueur " + (i+1);
//            }
//            PlayerUIView playerPanel = new PlayerUIView(playerType);
//            playerPanels.add(playerPanel);
//            playersPanel.add(playerPanel);
//        }

        // Add label and playersPanel into the container
        playersContainer.add(joueursLabel);
        playersContainer.add(Box.createRigidArea(new Dimension(0, 5))); // small space
        playersContainer.add(playersPanel);

        // Add actions label
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actionsPanel.setBackground(null);
        actionsLabel = new JLabel("Actions restantes: 3");
        actionsLabel.setFont(regularFont);
        actionsPanel.add(actionsLabel);

        // ==================== LOG PANEL ====================
        JPanel logContainer = new JPanel(new BorderLayout());
        logContainer.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "Journal"));

        logPanel = new JTextArea();
        logPanel.setEditable(false);
        logPanel.setLineWrap(true);
        logPanel.setWrapStyleWord(true);
        logPanel.setFont(new Font("Dialog", Font.PLAIN, 12));

        JScrollPane logScrollPane = new JScrollPane(logPanel);
        logScrollPane.setPreferredSize(new Dimension(infoWidth - 30, 150));
        logScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        logScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        logScrollPane.setBorder(BorderFactory.createEmptyBorder());
        logContainer.add(logScrollPane, BorderLayout.CENTER);
        logContainer.setBackground(null);

        // ==================== ARTIFACTS PANEL ====================
        artifactsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        artifactsPanel.setBackground(null);
        artifactsPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "Artefacts Collectés"));

        artifactsLabel = new JLabel("Aucun artefact collecté");
        artifactsLabel.setPreferredSize(new Dimension(artifactsLabel.getPreferredSize().width, 24));
        artifactsLabel.setFont(regularFont);
        artifactsPanel.add(artifactsLabel);

        // ==================== GAME BUTTONS PANEL ====================
        gameButtonsPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        gameButtonsPanel.setBackground(null);
        gameButtonsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        assecherButton = new JButton("Assécher");
        assecherButton.setFont(regularFont);
        assecherButton.setBackground(new Color(135, 206, 250)); // Light blue
        assecherButton.setForeground(Color.BLACK);

        specialActionsButton = new JButton("Action spéciale");
        specialActionsButton.setFont(regularFont);
        specialActionsButton.setBackground(new Color(255, 160, 122)); // Light salmon
        specialActionsButton.setForeground(Color.BLACK);

        finDeTourButton = new JButton("Fin de Tour");
        finDeTourButton.setFont(regularFont);
        finDeTourButton.setBackground(new Color(255, 160, 122)); // Light salmon
        finDeTourButton.setForeground(Color.BLACK);

        gameButtonsPanel.add(assecherButton);
        gameButtonsPanel.add(specialActionsButton);
        gameButtonsPanel.add(finDeTourButton);

        // ==================== GAME OVER BUTTONS PANEL ====================
        gameOverButtonsPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        gameOverButtonsPanel.setBackground(null);
        gameOverButtonsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        replayButton = new JButton("Rejouer");
        replayButton.setFont(regularFont);
        replayButton.setBackground(new Color(135, 206, 250)); // Light blue
        replayButton.setForeground(Color.BLACK);

        menuButton = new JButton("Menu Principal");
        menuButton.setFont(regularFont);
        menuButton.setBackground(new Color(255, 160, 122)); // Light salmon
        menuButton.setForeground(Color.BLACK);

        gameOverButtonsPanel.add(replayButton);
        gameOverButtonsPanel.add(menuButton);

        // Initially hide the game over buttons
        gameOverButtonsPanel.setVisible(false);

        // Add all components to the main info panel
        mainInfoPanel.add(playersContainer);
        mainInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainInfoPanel.add(actionsPanel);
        mainInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainInfoPanel.add(logContainer);
        mainInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainInfoPanel.add(artifactsPanel);
        mainInfoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainInfoPanel.add(gameButtonsPanel);
        mainInfoPanel.add(gameOverButtonsPanel);  // Add the game over buttons panel
        mainInfoPanel.setBackground(new Color(0xc0d470));

        donnerCleButton = new JButton("Donner Clé");
        gameButtonsPanel.add(donnerCleButton);

        keyExchangeMode = false;
    }

    /**
     * Show game over buttons and hide game buttons
     */
    public void showGameOverButtons() {
        gameButtonsPanel.setVisible(false);
        gameOverButtonsPanel.setVisible(true);
    }

    /**
     * Loads icon images for keys and artifacts
     */
    private void loadIcons() {
        try {
            airIcon = new ImageIcon(ImageIO.read(new File("resources/images/air_icon.png")));
            waterIcon = new ImageIcon(ImageIO.read(new File("resources/images/water_icon.png")));
            fireIcon = new ImageIcon(ImageIO.read(new File("resources/images/fire_icon.png")));
            earthIcon = new ImageIcon(ImageIO.read(new File("resources/images/earth_icon.png")));

            // Resize icons to appropriate size
            int iconSize = 24;
            airIcon = resizeIcon(airIcon, iconSize, iconSize);
            waterIcon = resizeIcon(waterIcon, iconSize, iconSize);
            fireIcon = resizeIcon(fireIcon, iconSize, iconSize);
            earthIcon = resizeIcon(earthIcon, iconSize, iconSize);
        } catch (Exception e) {
            System.err.println("Error loading key/artifact icons: " + e.getMessage());
            e.printStackTrace();

            // Create placeholder icons if loading fails
            airIcon = new ImageIcon(new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB));
            waterIcon = new ImageIcon(new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB));
            fireIcon = new ImageIcon(new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB));
            earthIcon = new ImageIcon(new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB));
        }
    }

    /**
     * Resizes an icon to the specified dimensions
     */
    private ImageIcon resizeIcon(ImageIcon icon, int width, int height) {
        Image img = icon.getImage();
        Image resizedImage = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(resizedImage);
    }

    public void initializePlayers(int playerCount, int[] playerTypes) {
        // Clear existing panels
        playersPanel.removeAll();
        playerPanels.clear();

        // Update layout based on player count
        if (playerCount <= 2) {
            playersPanel.setLayout(new GridLayout(1, 2, 10, 10));
        } else {
            playersPanel.setLayout(new GridLayout(2, 2, 10, 10));
        }

        // Create player UI views for selected players only
        for (int i = 0; i < playerCount; i++) {
            String playerType;
            switch (playerTypes[i]) {
                case 0: playerType = "Explorateur"; break;
                case 1: playerType = "Ingenieur"; break;
                case 2: playerType = "Pilote"; break;
                case 3: playerType = "Plongeur"; break;
                default: playerType = "Joueur " + (i+1);
            }
            PlayerUIView playerPanel = new PlayerUIView(playerType);
            playerPanels.add(playerPanel);
            playersPanel.add(playerPanel);
        }

        playersPanel.revalidate();
        playersPanel.repaint();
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

    public JButton getReplayButton() {
        return replayButton;
    }

    public JButton getMenuButton() {
        return menuButton;
    }

    public JButton getDonnerCleButton() {
        return donnerCleButton;
    }

    public void setActionsLabel(int actions) {
        actionsLabel.setText("Actions restantes : " + actions);
    }

    /**
     * Update the active player highlight in the UI
     * @param playerIndex Index of the current active player (0 or 1)
     */
    public void setActivePlayer(int playerIndex) {
        for (int i = 0; i < playerPanels.size(); i++) {
            playerPanels.get(i).setActive(i == playerIndex);
        }
    }

    /**
     * Update the displayed keys for each player
     */
    public void updatePlayerKeys(String[][] playerKeys) {
        for (int i = 0; i < playerPanels.size() && i < playerKeys.length; i++) {
            playerPanels.get(i).setKeys(playerKeys[i]);
        }
    }

    /**
     * Update the displayed artifacts
     * @param artifacts Array of collected artifact types
     */
    public void updateArtifacts(String[] artifacts) {
        artifactsPanel.removeAll();

        if (artifacts.length == 0) {
            artifactsPanel.add(new JLabel("Aucun artefact collecté"));
        } else {
            for (String artifact : artifacts) {
                ImageIcon icon = getIconForType(artifact);
                JLabel artifactLabel = new JLabel(icon);
                artifactLabel.setToolTipText("Artefact: " + artifact);
                artifactsPanel.add(artifactLabel);
            }
        }

        artifactsPanel.revalidate();
        artifactsPanel.repaint();
    }

    /**
     * Get the appropriate icon for a key/artifact type
     */
    private ImageIcon getIconForType(String type) {
        switch (type.toUpperCase()) {
            case "AIR": return airIcon;
            case "EAU": return waterIcon;
            case "FEU": return fireIcon;
            case "TERRE": return earthIcon;
            default: return new ImageIcon();
        }
    }

    /**
     * Sets inventory display with appropriate icons
     */
    public void setInventory(String[] playerKeysArray, String sharedArtefacts) {
        // Convert emoji strings to arrays of key types for each player
        String[][] allPlayerKeys = new String[playerKeysArray.length][];
        for (int i = 0; i < playerKeysArray.length; i++) {
            allPlayerKeys[i] = convertEmojiToKeyTypes(playerKeysArray[i]);
        }

        // Update player keys display
        updatePlayerKeys(allPlayerKeys);

        // Convert and update artifacts
        String[] artifacts = convertEmojiToArtifactTypes(sharedArtefacts);
        updateArtifacts(artifacts);
    }

    /**
     * Convert emoji string to array of key types
     */
    private String[] convertEmojiToKeyTypes(String emojiString) {
        if (emojiString.equals("aucune")) {
            return new String[0];
        }

        java.util.List<String> keys = new java.util.ArrayList<>();
        if (emojiString.contains("💨")) keys.add("AIR");
        if (emojiString.contains("💧")) keys.add("EAU");
        if (emojiString.contains("🔥")) keys.add("FEU");
        if (emojiString.contains("🌍")) keys.add("TERRE");

        return keys.toArray(new String[0]);
    }

    /**
     * Convert emoji string to array of artifact types
     */
    private String[] convertEmojiToArtifactTypes(String emojiString) {
        if (emojiString.equals("aucun")) {
            return new String[0];
        }

        java.util.List<String> artifacts = new java.util.ArrayList<>();
        if (emojiString.contains("💨")) artifacts.add("AIR");
        if (emojiString.contains("💧")) artifacts.add("EAU");
        if (emojiString.contains("🔥")) artifacts.add("FEU");
        if (emojiString.contains("🌍")) artifacts.add("TERRE");

        return artifacts.toArray(new String[0]);
    }

    public void echo(String message) {
        logPanel.append(message + "\n");
        logPanel.setCaretPosition(logPanel.getDocument().getLength()); // Auto scroll
    }

    public JButton getSpecialActionButton() {
        return specialActionsButton;
    }

    public TypeCle showKeySelectionDialog(List<TypeCle> availableKeys) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Sélectionner une clé", true);
        JPanel panel = new JPanel(new GridLayout(availableKeys.size() + 1, 1));
        
        TypeCle[] selectedKey = new TypeCle[1];
        
        for (TypeCle key : availableKeys) {
            JButton keyButton = new JButton(key.toString());
            keyButton.addActionListener(e -> {
                selectedKey[0] = key;
                dialog.dispose();
            });
            panel.add(keyButton);
        }
        
        JButton cancelButton = new JButton("Annuler");
        cancelButton.addActionListener(e -> dialog.dispose());
        panel.add(cancelButton);
        
        dialog.add(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        
        return selectedKey[0];
    }

    public boolean isKeyExchangeMode() {
        return keyExchangeMode;
    }

    public void setKeyExchangeMode(boolean mode) {
        this.keyExchangeMode = mode;
    }
}