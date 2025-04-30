package view;

import java.awt.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;

public class PlayerUIView extends JPanel {
    private JLabel nameLabel;
    private JLabel iconLabel;
    private JPanel keysPanel;
    private boolean isActive;

    private static ImageIcon playerIcon;

    private static Map<String, ImageIcon> keyIcons = new HashMap<>();

    // Chargement des icônes de clés
    private static void loadKeyIcons() {
        try {
            // Load key icons
            ImageIcon airIcon = new ImageIcon(ImageIO.read(new File("resources/images/air_icon.png")));
            ImageIcon waterIcon = new ImageIcon(ImageIO.read(new File("resources/images/water_icon.png")));
            ImageIcon fireIcon = new ImageIcon(ImageIO.read(new File("resources/images/fire_icon.png")));
            ImageIcon earthIcon = new ImageIcon(ImageIO.read(new File("resources/images/earth_icon.png")));

            // Resize des images
            int iconSize = 24;
            airIcon = resizeIcon(airIcon, iconSize, iconSize);
            waterIcon = resizeIcon(waterIcon, iconSize, iconSize);
            fireIcon = resizeIcon(fireIcon, iconSize, iconSize);
            earthIcon = resizeIcon(earthIcon, iconSize, iconSize);

            // Ajout au HashMap
            keyIcons.put("AIR", airIcon);
            keyIcons.put("EAU", waterIcon);
            keyIcons.put("FEU", fireIcon);
            keyIcons.put("TERRE", earthIcon);
        } catch (Exception e) {
            System.err.println("Error loading key icons: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Méthode auxiliaire de redimensionnement
    private static ImageIcon resizeIcon(ImageIcon icon, int width, int height) {
        Image img = icon.getImage();
        Image resizedImage = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(resizedImage);
    }

    public PlayerUIView(String playerName) {
        if (keyIcons.isEmpty()) {
            loadKeyIcons();
        }

        // Affichage

        setLayout(new BorderLayout(5, 5));

        nameLabel = new JLabel(playerName, JLabel.CENTER);
        nameLabel.setFont(new Font("Dialog", Font.BOLD, 14));
        add(nameLabel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 0));
        contentPanel.setBackground(null);

        // Ajout de l'icône de joueur
        try {
            String iconPath;
            if (playerName.equals("Explorateur")) {
                iconPath = "resources/player_idle/cat/icon.png";
            } else if (playerName.equals("Plongeur")) {
                iconPath = "resources/player_idle/fox/icon.png";
            } else if (playerName.equals("Ingenieur")) {
                iconPath = "resources/player_idle/raccoon/icon.png";
            } else if (playerName.equals("Pilote")) {
                iconPath = "resources/player_idle/bird/icon.png";
            } else {
                iconPath = "resources/player_idle/cat/icon.png"; // Default
            }

            Image img = ImageIO.read(new File(iconPath));
            Image resizedImg = img.getScaledInstance(48, 48, Image.SCALE_SMOOTH);
            ImageIcon playerTypeIcon = new ImageIcon(resizedImg);
            iconLabel = new JLabel(playerTypeIcon, JLabel.CENTER);
        } catch (Exception e) {
            System.err.println("Error loading player type icon: " + e.getMessage());
            e.printStackTrace();
            iconLabel = new JLabel(playerIcon, JLabel.CENTER);
        }

        JPanel iconPanel = new JPanel(new BorderLayout());
        iconPanel.setBackground(null);
        iconPanel.add(iconLabel, BorderLayout.CENTER);
        contentPanel.add(iconPanel, BorderLayout.WEST);

        keysPanel = new JPanel();
        keysPanel.setLayout(new BoxLayout(keysPanel, BoxLayout.Y_AXIS));
        keysPanel.setBackground(null);

        JLabel keysTitleLabel = new JLabel("Clés:");
        keysTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        keysPanel.add(keysTitleLabel);

        JPanel iconsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 2));
        iconsPanel.setBackground(null);

        iconsPanel.add(new JLabel("Aucune"));

        keysPanel.add(iconsPanel);
        contentPanel.add(keysPanel, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);

        setBackground(new Color(0xc0d470));
    }

    // Setter de l'affichage des clés
    public void setKeys(String[] keys) {
        JPanel iconsPanel = (JPanel) keysPanel.getComponent(1);
        iconsPanel.removeAll();
        iconsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 2, 2)); // Reduced spacing

        if (keys.length == 0) {
            JLabel noKeysLabel = new JLabel("Aucune");
            noKeysLabel.setPreferredSize(new Dimension(60, 24)); // Smaller fixed height
            noKeysLabel.setHorizontalAlignment(JLabel.LEFT);
            noKeysLabel.setVerticalAlignment(JLabel.CENTER);
            iconsPanel.add(noKeysLabel);
        } else {
            for (String keyInfo : keys) {
                String keyType = keyInfo.split(" x")[0];
                ImageIcon keyIcon = keyIcons.get(keyType);
                if (keyIcon != null) {
                    JPanel keyContainer = new JPanel();
                    keyContainer.setLayout(new BoxLayout(keyContainer, BoxLayout.X_AXIS));
                    keyContainer.setBackground(null);
                    
                    JLabel keyLabel = new JLabel(keyIcon);
                    keyLabel.setToolTipText("Clé: " + keyType);
                    keyContainer.add(keyLabel);

                    // Add count label if there's more than one key
                    if (keyInfo.contains(" x")) {
                        String count = keyInfo.split(" x")[1];
                        JLabel countLabel = new JLabel("x" + count);
                        countLabel.setFont(new Font("Dialog", Font.PLAIN, 10));
                        countLabel.setForeground(Color.BLACK);
                        // Add some padding between icon and count
                        countLabel.setBorder(BorderFactory.createEmptyBorder(0, 1, 0, 3));
                        keyContainer.add(countLabel);
                    }

                    iconsPanel.add(keyContainer);
                }
            }
        }

        // Set a fixed size for the icons panel to prevent resizing issues
        iconsPanel.setPreferredSize(new Dimension(120, 28));
        
        keysPanel.revalidate();
        keysPanel.repaint();
    }

    // Highlighting du joueur courant
    public void setActive(boolean active) {
        isActive = active;

        if (active) {
            setBackground(new Color(0x78a158)); // Light green when active
        } else {
            setBackground(new Color(0xc0d470)); // Default background
        }

        repaint();
    }
}