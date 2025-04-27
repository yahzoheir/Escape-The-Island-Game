package view;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class PlayerCountView extends JPanel {
    private JButton twoPlayersButton;
    private JButton threePlayersButton;
    private JButton fourPlayersButton;
    private JButton backButton;
    private Image logoImage;
    private JPanel logoPanel;

    public PlayerCountView() {
        // Set the background color
        setBackground(new Color(0xc0d470));
        setLayout(new BorderLayout());

        // Set fixed size to match GameView
        setPreferredSize(new Dimension(MainView.WINDOW_WIDTH, MainView.WINDOW_HEIGHT));

        // Try to load the logo image
        try {
            logoImage = ImageIO.read(new File("resources/images/logo.png"));
        } catch (IOException e) {
            System.err.println("Error loading logo image: " + e.getMessage());
            // Create a placeholder if the image can't be loaded
            logoImage = new BufferedImage(400, 200, BufferedImage.TYPE_INT_ARGB);
            Graphics g = logoImage.getGraphics();
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.drawString("L'Île Interdite", 50, 100);
            g.dispose();
        }

        // Create a panel with a custom paintComponent to display the logo
        logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Draw the logo centered in the panel
                int x = (this.getWidth() - logoImage.getWidth(null)) / 2;
                int y = (this.getHeight() - logoImage.getHeight(null)) / 2;
                g.drawImage(logoImage, x, y, this);
            }
        };
        logoPanel.setPreferredSize(new Dimension(600, 200));
        logoPanel.setBackground(new Color(0xc0d470));

        // Create the title label
        JLabel titleLabel = new JLabel("Choisissez le nombre de joueurs", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));

        // Create the player count buttons
        twoPlayersButton = createButton("2 Joueurs");
        threePlayersButton = createButton("3 Joueurs");
        fourPlayersButton = createButton("4 Joueurs");
        backButton = createButton("Retour");
        backButton.setBackground(new Color(255, 160, 122));

        // Create a panel for the buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(4, 1, 0, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));
        buttonPanel.add(twoPlayersButton);
        buttonPanel.add(threePlayersButton);
        buttonPanel.add(fourPlayersButton);
        buttonPanel.add(backButton);
        buttonPanel.setBackground(new Color(0xc0d470));

        // Add components to the panel
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(0xc0d470));
        centerPanel.add(titleLabel, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);

        add(logoPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(200, 50));
        button.setBackground(new Color(135, 206, 250));
        return button;
    }

    // Add action listeners
    public void addTwoPlayersButtonListener(ActionListener listener) {
        twoPlayersButton.addActionListener(listener);
    }

    public void addThreePlayersButtonListener(ActionListener listener) {
        threePlayersButton.addActionListener(listener);
    }

    public void addFourPlayersButtonListener(ActionListener listener) {
        fourPlayersButton.addActionListener(listener);
    }

    public void addBackButtonListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }

    // Reset the view to its initial state
    public void reset() {
        // No states to reset
        revalidate();
        repaint();
    }

    public void resetListeners() {
        for (ActionListener al : twoPlayersButton.getActionListeners()) {
            twoPlayersButton.removeActionListener(al);
        }
        for (ActionListener al : threePlayersButton.getActionListeners()) {
            threePlayersButton.removeActionListener(al);
        }
        for (ActionListener al : fourPlayersButton.getActionListeners()) {
            fourPlayersButton.removeActionListener(al);
        }
        for (ActionListener al : backButton.getActionListeners()) {
            backButton.removeActionListener(al);
        }
    }

}