package view;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PlayerTypeView extends JPanel {
    private JLabel titleLabel;
    private JButton backButton;
    private JButton nextButton;
    private List<JButton> playerTypeButtons;
    private int currentPlayerNumber;
    private int totalPlayers;
    private int[] selectedTypes; // 0: Explorateur, 1: Ingenieur, 2: Pilote, 3: Plongeur
    private boolean[] typeAvailable; // Track which types are still available

    // Character descriptions
    private static final String[] CHARACTER_NAMES = {
            "Explorateur", "Ingenieur", "Pilote", "Plongeur"
    };

    private static final String[] CHARACTER_DESCRIPTIONS = {
            "Peut se déplacer et assécher en diagonale.",
            "Peut assécher deux tuiles pour une action.",
            "Peut voler vers n'importe quelle tuile non submergée une fois par tour.",
            "Peut traverser les tuiles submergées."
    };

    private static final String[] CHARACTER_ICONS = {
            "resources/player_idle/cat/idle_1.png",
            "resources/player_idle/raccoon/idle_1.png",
            "resources/player_idle/bird/idle_1.png",
            "resources/player_idle/fox/idle_1.png"
    };

    private int selectedPlayerType = -1;
    private List<JPanel> characterPanels;

    public PlayerTypeView() {
        setBackground(new Color(0xc0d470));
        setLayout(new BorderLayout());
        playerTypeButtons = new ArrayList<>();
        selectedTypes = new int[4]; // Store selected types for up to 4 players
        typeAvailable = new boolean[4]; // Track availability of each type
        characterPanels = new ArrayList<>();

        // Set fixed size to match GameView
        setPreferredSize(new Dimension(1024, 768));

        for (int i = 0; i < 4; i++) {
            selectedTypes[i] = -1; // -1 means not selected yet
            typeAvailable[i] = true; // All types initially available
        }

        // Create the title
        titleLabel = new JLabel("Joueur 1, choisissez votre personnage", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Create the character selection panel
        JPanel characterSelectionPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        characterSelectionPanel.setBackground(new Color(0xc0d470));
        characterSelectionPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Create character option panels
        for (int i = 0; i < CHARACTER_NAMES.length; i++) {
            JPanel characterPanel = createCharacterPanel(i);
            characterPanels.add(characterPanel);
            characterSelectionPanel.add(characterPanel);
        }

        // Create navigation buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        buttonPanel.setBackground(new Color(0xc0d470));

        backButton = new JButton("Retour");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        backButton.setPreferredSize(new Dimension(150, 50));
        backButton.setBackground(new Color(255, 160, 122));

        nextButton = new JButton("Suivant");
        nextButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        nextButton.setPreferredSize(new Dimension(150, 50));
        nextButton.setBackground(new Color(135, 206, 250));
        nextButton.setEnabled(false); // Disabled until a character is selected

        buttonPanel.add(backButton);
        buttonPanel.add(nextButton);

        // Add all components
        add(titleLabel, BorderLayout.NORTH);
        add(characterSelectionPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        currentPlayerNumber = 1;
    }

    private JPanel createCharacterPanel(final int characterIndex) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(0xD8E8C0));
        panel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));

        // Character name
        JLabel nameLabel = new JLabel(CHARACTER_NAMES[characterIndex], JLabel.CENTER);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        // Character image
        JLabel imageLabel = new JLabel();
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        try {
            ImageIcon icon = new ImageIcon(ImageIO.read(new File(CHARACTER_ICONS[characterIndex])));
            Image image = icon.getImage().getScaledInstance(96, 96, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(image));
        } catch (IOException e) {
            System.err.println("Error loading character image: " + e.getMessage());
            imageLabel.setText("Image not found");
        }

        // Character description
        JTextArea descArea = new JTextArea(CHARACTER_DESCRIPTIONS[characterIndex]);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setOpaque(false);
        descArea.setEditable(false);
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        descArea.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Select button
        JButton selectButton = new JButton("Sélectionner");
        selectButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectButton.setMaximumSize(new Dimension(150, 30));
        selectButton.setBackground(new Color(135, 206, 250));
        playerTypeButtons.add(selectButton);

        // Add action listener to the button
        final int typeIndex = characterIndex;
        selectButton.addActionListener(e -> {
            selectPlayerType(typeIndex);
        });

        // Add components to panel
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(nameLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(imageLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(descArea);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(selectButton);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        return panel;
    }

    private void selectPlayerType(int typeIndex) {
        // Update UI to show selection
        for (int i = 0; i < playerTypeButtons.size(); i++) {
            if (i == typeIndex) {
                playerTypeButtons.get(i).setBackground(new Color(100, 180, 100)); // Green for selected
                playerTypeButtons.get(i).setText("Sélectionné");
            } else {
                playerTypeButtons.get(i).setBackground(new Color(135, 206, 250)); // Reset others
                playerTypeButtons.get(i).setText("Sélectionner");
            }
        }

        // Store the selection
        selectedPlayerType = typeIndex;

        // Enable the Next button
        nextButton.setEnabled(true);
    }

    public void setTotalPlayers(int totalPlayers) {
        this.totalPlayers = totalPlayers;
        this.currentPlayerNumber = 1;

        // Reset all selections and availability
        for (int i = 0; i < typeAvailable.length; i++) {
            typeAvailable[i] = true;
            selectedTypes[i] = -1;
        }

        updateTitle();
        resetSelectionButtons();
        updateAvailableTypes();
    }

    public void nextPlayer() {
        if (selectedPlayerType != -1) {
            // Store this player's selection
            selectedTypes[currentPlayerNumber - 1] = selectedPlayerType;

            // Mark this type as unavailable for next players
            typeAvailable[selectedPlayerType] = false;

            // Reset selection for next player
            selectedPlayerType = -1;

            // Move to next player if not at the end
            if (currentPlayerNumber < totalPlayers) {
                currentPlayerNumber++;
                updateTitle();
                resetSelectionButtons();
                updateAvailableTypes();
                nextButton.setEnabled(false);
            }
        }
    }

    private void updateTitle() {
        titleLabel.setText("Joueur " + currentPlayerNumber + ", choisissez votre personnage");
    }

    private void resetSelectionButtons() {
        for (JButton button : playerTypeButtons) {
            button.setBackground(new Color(135, 206, 250));
            button.setText("Sélectionner");
        }
    }

    private void updateAvailableTypes() {
        // Update UI to show which types are available
        for (int i = 0; i < typeAvailable.length; i++) {
            JPanel panel = characterPanels.get(i);
            JButton button = playerTypeButtons.get(i);

            if (!typeAvailable[i]) {
                // Disable and gray out unavailable types
                panel.setBackground(new Color(200, 200, 200));
                button.setEnabled(false);
                button.setText("Déjà choisi");
            } else {
                // Ensure available types are properly displayed
                panel.setBackground(new Color(0xD8E8C0));
                button.setEnabled(true);
                button.setText("Sélectionner");
            }
        }
    }

    public boolean isSelectionComplete() {
        return currentPlayerNumber >= totalPlayers && selectedPlayerType != -1;
    }

    public int[] getSelectedPlayerTypes() {
        // Store the last player's selection before returning
        if (selectedPlayerType != -1) {
            selectedTypes[currentPlayerNumber - 1] = selectedPlayerType;
        }

        // Create an array with only the needed selections
        int[] result = new int[totalPlayers];
        for (int i = 0; i < totalPlayers; i++) {
            result[i] = selectedTypes[i];
        }
        return result;
    }

    // Add action listeners for navigation buttons
    public void addBackButtonListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }

    public void addNextButtonListener(ActionListener listener) {
        nextButton.addActionListener(listener);
    }

    // Reset the view for a new game
    public void reset() {
        // Reset player state
        currentPlayerNumber = 1;
        selectedPlayerType = -1;

        // Reset UI controls
        nextButton.setEnabled(false);
        updateTitle();

        // Reset all selections and availability
        for (int i = 0; i < typeAvailable.length; i++) {
            typeAvailable[i] = true;
            selectedTypes[i] = -1;
        }

        // Reset all character panels to available state
        for (int i = 0; i < characterPanels.size(); i++) {
            JPanel panel = characterPanels.get(i);
            panel.setBackground(new Color(0xD8E8C0));

            // Reset all selection buttons
            JButton button = playerTypeButtons.get(i);
            button.setEnabled(true);
            button.setBackground(new Color(135, 206, 250));
            button.setText("Sélectionner");
        }

        // Refresh the UI
        revalidate();
        repaint();
    }

    public void resetListeners() {
        for (ActionListener al : backButton.getActionListeners()) {
            backButton.removeActionListener(al);
        }
        for (ActionListener al : nextButton.getActionListeners()) {
            nextButton.removeActionListener(al);
        }
    }

}