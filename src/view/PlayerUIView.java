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

    // Player icon
    private static ImageIcon playerIcon;

    // Map to store key icons
    private static Map<String, ImageIcon> keyIcons = new HashMap<>();

    /**
     * Load key icons images
     */
    private static void loadKeyIcons() {
        try {
            // Load key icons
            ImageIcon airIcon = new ImageIcon(ImageIO.read(new File("resources/images/air_icon.png")));
            ImageIcon waterIcon = new ImageIcon(ImageIO.read(new File("resources/images/water_icon.png")));
            ImageIcon fireIcon = new ImageIcon(ImageIO.read(new File("resources/images/fire_icon.png")));
            ImageIcon earthIcon = new ImageIcon(ImageIO.read(new File("resources/images/earth_icon.png")));

            // Resize key icons
            int iconSize = 24;
            airIcon = resizeIcon(airIcon, iconSize, iconSize);
            waterIcon = resizeIcon(waterIcon, iconSize, iconSize);
            fireIcon = resizeIcon(fireIcon, iconSize, iconSize);
            earthIcon = resizeIcon(earthIcon, iconSize, iconSize);

            // Add to map
            keyIcons.put("AIR", airIcon);
            keyIcons.put("EAU", waterIcon);
            keyIcons.put("FEU", fireIcon);
            keyIcons.put("TERRE", earthIcon);
        } catch (Exception e) {
            System.err.println("Error loading key icons: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Resize an icon to the specified dimensions
     */
    private static ImageIcon resizeIcon(ImageIcon icon, int width, int height) {
        Image img = icon.getImage();
        Image resizedImage = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(resizedImage);
    }

    public PlayerUIView(String playerName) {
        // Load key icons if not already loaded
        if (keyIcons.isEmpty()) {
            loadKeyIcons();
        }

        // Use BorderLayout for the main panel
        setLayout(new BorderLayout(5, 5));

        // Create name label at the top
        nameLabel = new JLabel(playerName, JLabel.CENTER);
        nameLabel.setFont(new Font("Dialog", Font.BOLD, 14));
        add(nameLabel, BorderLayout.NORTH);

        // Create a panel for the icon and keys side by side
        JPanel contentPanel = new JPanel(new BorderLayout(10, 0));
        contentPanel.setBackground(null);

        // Add the player icon on the left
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

        // Create keys panel on the right side
        keysPanel = new JPanel();
        keysPanel.setLayout(new BoxLayout(keysPanel, BoxLayout.Y_AXIS));
        keysPanel.setBackground(null);

        // "Clés:" label
        JLabel keysTitleLabel = new JLabel("Clés:");
        keysTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        keysPanel.add(keysTitleLabel);

        // Panel for the key icons
        JPanel iconsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        iconsPanel.setBackground(null);

        // If no keys, show "Aucune"
        iconsPanel.add(new JLabel("Aucune"));

        // Add icons panel under the "Clés:" label
        keysPanel.add(iconsPanel);
        contentPanel.add(keysPanel, BorderLayout.CENTER);

        // Add the content panel to the main panel
        add(contentPanel, BorderLayout.CENTER);

        // Set default background
        setBackground(new Color(0xc0d470));
    }

    /**
     * Update the keys display with icons
     * @param keys Array of key types this player has
     */
    public void setKeys(String[] keys) {
        // keysPanel has 2 components:
        // - 0: the "Clés:" label
        // - 1: the icons panel

        JPanel iconsPanel = (JPanel) keysPanel.getComponent(1);
        iconsPanel.removeAll();

        if (keys.length == 0) {
            JLabel noKeysLabel = new JLabel("Aucune");
            noKeysLabel.setPreferredSize(new Dimension(noKeysLabel.getPreferredSize().width, 96)); // same size as an icon
            noKeysLabel.setHorizontalAlignment(JLabel.RIGHT);
            noKeysLabel.setVerticalAlignment(JLabel.CENTER);
            iconsPanel.add(noKeysLabel);
        } else {
            for (String keyInfo : keys) {
                String keyType = keyInfo.split(" x")[0]; // Get the key type without the count
                ImageIcon keyIcon = keyIcons.get(keyType);
                if (keyIcon != null) {
                    JPanel keyContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                    keyContainer.setSize(keyContainer.getWidth(), 96);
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
                        keyContainer.add(countLabel);
                    }

                    iconsPanel.add(keyContainer);
                }
            }
        }

        keysPanel.revalidate();
        keysPanel.repaint();
    }

    /**
     * Set whether this player is active
     */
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