package view;

import model.Tuile;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TuileView extends JLayeredPane {
    private JLabel backgroundLabel;
    private JLabel contentLabel;
    private JPanel playerPanel; // To hold player view components
    private ArrayList<PlayerView> playerViewsOnTuile = new ArrayList<>();

    private JButton invisibleButton;
    private ArrayList<ActionListener> actionListeners = new ArrayList<>();

    private Tuile tuile;
    private boolean isHighlighted = false;
    private String players = "";

    private int size;

    private static Image waterImage;
    private static Image grassDrownedImage;
    private static Image grassDryImage;

    // Maps to store special tile images
    private static Map<Tuile.TypeTuileSpeciale, Image> grassDrySpecialImages = new HashMap<>();
    private static Map<Tuile.TypeTuileSpeciale, Image> grassDrownedSpecialImages = new HashMap<>();

    static {
        try {
            // Load basic tile images
            waterImage = ImageIO.read(new File("resources/images/water.png"));
            grassDrownedImage = ImageIO.read(new File("resources/images/grass_drowned.png"));
            grassDryImage = ImageIO.read(new File("resources/images/grass_dry.png"));

            // Load special tile images - dry state
            grassDrySpecialImages.put(Tuile.TypeTuileSpeciale.AIR, ImageIO.read(new File("resources/images/grass_dry_air.png")));
            grassDrySpecialImages.put(Tuile.TypeTuileSpeciale.EAU, ImageIO.read(new File("resources/images/grass_dry_water.png")));
            grassDrySpecialImages.put(Tuile.TypeTuileSpeciale.FEU, ImageIO.read(new File("resources/images/grass_dry_fire.png")));
            grassDrySpecialImages.put(Tuile.TypeTuileSpeciale.TERRE, ImageIO.read(new File("resources/images/grass_dry_earth.png")));
            grassDrySpecialImages.put(Tuile.TypeTuileSpeciale.HELICOPTERE, ImageIO.read(new File("resources/images/grass_dry_helicopter.png")));

            // Load special tile images - drowned state
            grassDrownedSpecialImages.put(Tuile.TypeTuileSpeciale.AIR, ImageIO.read(new File("resources/images/grass_drowned_air.png")));
            grassDrownedSpecialImages.put(Tuile.TypeTuileSpeciale.EAU, ImageIO.read(new File("resources/images/grass_drowned_water.png")));
            grassDrownedSpecialImages.put(Tuile.TypeTuileSpeciale.FEU, ImageIO.read(new File("resources/images/grass_drowned_fire.png")));
            grassDrownedSpecialImages.put(Tuile.TypeTuileSpeciale.TERRE, ImageIO.read(new File("resources/images/grass_drowned_earth.png")));
            grassDrownedSpecialImages.put(Tuile.TypeTuileSpeciale.HELICOPTERE, ImageIO.read(new File("resources/images/grass_drowned_helicopter.png")));

        } catch (Exception e) {
            System.err.println("Error loading images: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public TuileView(Tuile tuile) {
        this(tuile, GameView.TILE_SIZE);
    }

    /**
     * Create a new TuileView with a specified size
     * @param tuile The model tile this view represents
     * @param size The size of the tile in pixels
     */
    public TuileView(Tuile tuile, int size) {
        this.tuile = tuile;
        this.size = size;
        setLayout(null);
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));

        // Background (lowest layer)
        backgroundLabel = new JLabel();
        backgroundLabel.setBounds(0, 0, size, size);
        add(backgroundLabel, Integer.valueOf(0)); // Background layer

        // Content (middle layer) - removing since we will show special tiles in background
        contentLabel = new JLabel("", JLabel.CENTER);
        contentLabel.setBounds(0, 0, size, size);
        contentLabel.setFont(new Font("Dialog", Font.BOLD, size / 4));
        add(contentLabel, Integer.valueOf(1)); // Content layer

        // Player Panel (above content)
        playerPanel = new JPanel();
        playerPanel.setOpaque(false);
        playerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
        playerPanel.setBounds(16, 9, 64, 72);
        add(playerPanel, Integer.valueOf(2)); // Player panel layer

        // Invisible button (highest layer, click capture only)
        invisibleButton = new JButton();
        invisibleButton.setBounds(0, 0, size, size);
        invisibleButton.setOpaque(false);
        invisibleButton.setContentAreaFilled(false);
        invisibleButton.setBorderPainted(false);
        invisibleButton.addActionListener(e -> {
            for (ActionListener listener : actionListeners) {
                listener.actionPerformed(new ActionEvent(this, e.getID(), e.getActionCommand()));
            }
        });
        add(invisibleButton, Integer.valueOf(3)); // Button layer

        updateView();
    }

    /**
     * Updates the view based on the current state of the tile
     */
    public void updateView() {
        Tuile.Etat etat = tuile.getEtat();
        Tuile.TypeTuileSpeciale tileType = tuile.getTypeSpecial();

        // Determine which image to show based on tile state and type
        Image backgroundImage;

        switch (etat) {
            case SUBMERGEE:
                backgroundImage = waterImage;
                break;
            case INONDEE:
                // If it's a special tile and we have a special image for it in drowned state
                if (tileType != Tuile.TypeTuileSpeciale.NORMAL && grassDrownedSpecialImages.containsKey(tileType)) {
                    backgroundImage = grassDrownedSpecialImages.get(tileType);
                } else {
                    backgroundImage = grassDrownedImage;
                }
                break;
            case NORMALE:
            default:
                // If it's a special tile and we have a special image for it in dry state
                if (tileType != Tuile.TypeTuileSpeciale.NORMAL && grassDrySpecialImages.containsKey(tileType)) {
                    backgroundImage = grassDrySpecialImages.get(tileType);
                } else {
                    backgroundImage = grassDryImage;
                }
                break;
        }

        // Scale the background image to the current size
        backgroundLabel.setIcon(new ImageIcon(backgroundImage.getScaledInstance(size, size, Image.SCALE_SMOOTH)));

        // Clear the content label since we're showing images now
        contentLabel.setText("");

        // Update border based on highlight status
        updateBorder();
    }

    /**
     * Updates the border based on highlight status
     */
    private void updateBorder() {
        if (isHighlighted) {
            setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
        } else {
            setBorder(null); // No border when not highlighted
        }
    }

    /**
     * Set the highlight state of this tile
     */
    public void setHighlighted(boolean highlighted) {
        this.isHighlighted = highlighted;
        updateBorder();
    }

    /**
     * Set player indicators on this tile
     * @param playerViews String containing player sprites
     */
    public void setPlayerViews(ArrayList<PlayerView> playerViews) {
        playerPanel.removeAll();
        playerViewsOnTuile.clear();

        for (PlayerView pv : playerViews) {
            playerPanel.add(pv.getLabel());
            playerViewsOnTuile.add(pv);
        }

        playerPanel.revalidate();
        playerPanel.repaint();
    }

    public void clearPlayerViews() {
        playerPanel.removeAll();
        playerViewsOnTuile.clear();
        playerPanel.revalidate();
        playerPanel.repaint();
    }

    /**
     * Get the tile model this view represents
     */
    public Tuile getTuile() {
        return tuile;
    }

    // Button functionality methods

    /**
     * Add an action listener to this tile view
     */
    public void addActionListener(ActionListener listener) {
        actionListeners.add(listener);
    }

    /**
     * Remove an action listener from this tile view
     */
    public void removeActionListener() {
        actionListeners.clear();
    }
}