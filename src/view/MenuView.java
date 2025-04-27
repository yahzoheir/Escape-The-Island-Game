package view;

import controller.GameController;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class MenuView extends JPanel {
    private JButton playButton;
    private JButton exitButton;
    private Image logoImage;
    private JPanel logoPanel;
    private MainView mainFrame;

    public MenuView(MainView mainFrame) {
        this.mainFrame = mainFrame;

        // Set the background color
        setBackground(new Color(0xc0d470));
        setLayout(new BorderLayout());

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
        logoPanel.setPreferredSize(new Dimension(600, 300));
        logoPanel.setBackground(new Color(0xc0d470));

        // Create the buttons
        playButton = new JButton("Jouer");
        playButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        playButton.setPreferredSize(new Dimension(200, 60));
        playButton.setBackground(new Color(135, 206, 250));

        exitButton = new JButton("Quitter");
        exitButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        exitButton.setPreferredSize(new Dimension(200, 60));
        exitButton.setBackground(new Color(255, 160, 122));

        // Create a panel for the buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 50, 20));
        buttonPanel.add(playButton);
        buttonPanel.add(exitButton);
        buttonPanel.setBackground(new Color(0xc0d470));

        // Add components to the panel
        add(logoPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        playButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startNewGame();
            }
        });
    }

    private void startNewGame() {
        // Start a new game with grid size 6
        GameController gameController = new GameController(6, this.mainFrame);
    }
}