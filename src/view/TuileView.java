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

    private static Map<Tuile.TypeTuileSpeciale, Image> grassDrySpecialImages = new HashMap<>();
    private static Map<Tuile.TypeTuileSpeciale, Image> grassDrownedSpecialImages = new HashMap<>();

    static {
        // Chargement des images de tuiles
        try {
            waterImage = ImageIO.read(new File("resources/images/water.png"));
            grassDrownedImage = ImageIO.read(new File("resources/images/grass_drowned.png"));
            grassDryImage = ImageIO.read(new File("resources/images/grass_dry.png"));

            grassDrySpecialImages.put(Tuile.TypeTuileSpeciale.AIR, ImageIO.read(new File("resources/images/grass_dry_air.png")));
            grassDrySpecialImages.put(Tuile.TypeTuileSpeciale.EAU, ImageIO.read(new File("resources/images/grass_dry_water.png")));
            grassDrySpecialImages.put(Tuile.TypeTuileSpeciale.FEU, ImageIO.read(new File("resources/images/grass_dry_fire.png")));
            grassDrySpecialImages.put(Tuile.TypeTuileSpeciale.TERRE, ImageIO.read(new File("resources/images/grass_dry_earth.png")));
            grassDrySpecialImages.put(Tuile.TypeTuileSpeciale.HELICOPTERE, ImageIO.read(new File("resources/images/grass_dry_helicopter.png")));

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

    public TuileView(Tuile tuile, int size) {
        this.tuile = tuile;
        this.size = size;
        setLayout(null);
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));

        backgroundLabel = new JLabel();
        backgroundLabel.setBounds(0, 0, size, size);
        add(backgroundLabel, Integer.valueOf(0));

        contentLabel = new JLabel("", JLabel.CENTER);
        contentLabel.setBounds(0, 0, size, size);
        contentLabel.setFont(new Font("Dialog", Font.BOLD, size / 4));
        add(contentLabel, Integer.valueOf(1)); // Content layer

        playerPanel = new JPanel();
        playerPanel.setOpaque(false);
        playerPanel.setLayout(new GridLayout(2, 0, 5, 0));
        playerPanel.setBounds(0, 0, size, size);
        add(playerPanel, Integer.valueOf(2));

        // Bouton invisible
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

    // Gestion de la mise à jour de la vue de la tuile
    public void updateView() {
        Tuile.Etat etat = tuile.getEtat();
        Tuile.TypeTuileSpeciale tileType = tuile.getTypeSpecial();

        Image backgroundImage;

        switch (etat) {
            case SUBMERGEE:
                backgroundImage = waterImage;
                break;
            case INONDEE:
                if (tileType != Tuile.TypeTuileSpeciale.NORMAL && grassDrownedSpecialImages.containsKey(tileType)) {
                    backgroundImage = grassDrownedSpecialImages.get(tileType);
                } else {
                    backgroundImage = grassDrownedImage;
                }
                break;
            case NORMALE:
            default:
                if (tileType != Tuile.TypeTuileSpeciale.NORMAL && grassDrySpecialImages.containsKey(tileType)) {
                    backgroundImage = grassDrySpecialImages.get(tileType);
                } else {
                    backgroundImage = grassDryImage;
                }
                break;
        }

        // Redimensionnement
        backgroundLabel.setIcon(new ImageIcon(backgroundImage.getScaledInstance(size, size, Image.SCALE_SMOOTH)));

        contentLabel.setText("");

        updateBorder();
    }

    // Legacy : Highlighting
    private void updateBorder() {
        if (isHighlighted) {
            setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
        } else {
            setBorder(null); // No border when not highlighted
        }
    }

    public void setHighlighted(boolean highlighted) {
        this.isHighlighted = highlighted;
        updateBorder();
    }

    // Affichage des joueurs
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

    // Getter de la Tuile logique (modèle)
    public Tuile getTuile() {
        return tuile;
    }

    // ActionListeners des Boutons
    public void addActionListener(ActionListener listener) {
        actionListeners.add(listener);
    }

    public void removeActionListener() {
        actionListeners.clear();
    }
}