package view;

import model.Tuile;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;

public class TuileView extends JLayeredPane {
    private JLabel backgroundLabel;
    private JLabel contentLabel;
    private JLabel playerLabel;

    private JButton invisibleButton;
    private ArrayList<ActionListener> actionListeners = new ArrayList<>();

    private Tuile tuile;
    private boolean isHighlighted = false;
    private String players = "";

    private int size;

    private static Image waterImage;
    private static Image grassDrownedImage;
    private static Image grassDryImage;

    static {
        try {
            waterImage = ImageIO.read(new File("resources/images/water.png"));;
            grassDrownedImage = ImageIO.read(new File("resources/images/grass_drowned.png"));
            grassDryImage = ImageIO.read(new File("resources/images/grass_dry.png"));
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

        // Content (middle layer)
        contentLabel = new JLabel("", JLabel.CENTER);
        contentLabel.setBounds(0, 0, size, size);
        contentLabel.setFont(new Font("Dialog", Font.BOLD, size / 4));
        add(contentLabel, Integer.valueOf(1)); // Content layer

        // Player label (above content)
        playerLabel = new JLabel("", JLabel.CENTER);
        playerLabel.setBounds(0, 0, size, size / 2);
        playerLabel.setFont(new Font("Dialog", Font.BOLD, size / 3));
        add(playerLabel, Integer.valueOf(2)); // Player label layer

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

        // Update background image based on state
        Image backgroundImage;
        switch (etat) {
            case SUBMERGEE:
                backgroundImage = waterImage;
                break;
            case INONDEE:
                backgroundImage = grassDrownedImage;
                break;
            case NORMALE:
            default:
                backgroundImage = grassDryImage;
                break;
        }

        // Scale the background image to the current size
        backgroundLabel.setIcon(new ImageIcon(backgroundImage.getScaledInstance(size, size, Image.SCALE_SMOOTH)));

        // Update content label
        updateContentLabel();

        // Update player label
        playerLabel.setText(players);

        // Update border based on highlight status
        updateBorder();
    }

    /**
     * Updates the content label with appropriate text or icons
     */
    private void updateContentLabel() {
        String text = "";

        // Add special type indicators
        switch (tuile.getTypeSpecial()) {
            case HELICOPTERE:
                text = "🚁";
                break;
            case AIR:
                text = "💨";
                break;
            case EAU:
                text = "💧";
                break;
            case FEU:
                text = "🔥";
                break;
            case TERRE:
                text = "🌱";
                break;
        }

        // For submerged tiles, we might want to show nothing or just water
        if (tuile.isSubmergee()) {
            contentLabel.setText("");
        } else {
            contentLabel.setText(text);
        }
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
     * @param players String containing player emojis
     */
    public void setPlayers(String players) {
        this.players = players;
        playerLabel.setText(players);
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
    public void removeActionListener(ActionListener listener) {
        actionListeners.remove(listener);
    }
}