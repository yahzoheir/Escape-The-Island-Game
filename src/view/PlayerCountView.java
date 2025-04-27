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
        setBackground(new Color(0xc0d470));
        setLayout(new BorderLayout());

        setPreferredSize(new Dimension(MainView.WINDOW_WIDTH, MainView.WINDOW_HEIGHT));

        // Placeholder / Logo
        logoImage = new BufferedImage(400, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics g = logoImage.getGraphics();
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 36));
        g.drawString("L'Île Interdite", 50, 100);
        g.dispose();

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

        JLabel titleLabel = new JLabel("Choisissez le nombre de joueurs", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));

        twoPlayersButton = createButton("2 Joueurs");
        threePlayersButton = createButton("3 Joueurs");
        fourPlayersButton = createButton("4 Joueurs");
        backButton = createButton("Retour");
        backButton.setBackground(new Color(255, 160, 122));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(4, 1, 0, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));
        buttonPanel.add(twoPlayersButton);
        buttonPanel.add(threePlayersButton);
        buttonPanel.add(fourPlayersButton);
        buttonPanel.add(backButton);
        buttonPanel.setBackground(new Color(0xc0d470));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(0xc0d470));
        centerPanel.add(titleLabel, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);

        add(logoPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    // Méthode auxiliare de création de bouton
    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(200, 50));
        button.setBackground(new Color(135, 206, 250));
        return button;
    }

    // Ajout d'ActionListeners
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

    // Reset la vue
    public void reset() {
        // No states to reset
        revalidate();
        repaint();
    }

    // Legacy : reset les ActionListeners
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