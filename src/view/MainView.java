package view;

import controller.GameController;
import javax.swing.*;
import java.awt.*;

public class MainView extends JFrame {
    private MenuView menuView;
    private GameView gameView;
    private CardLayout cardLayout;
    private JPanel mainPanel;

    public static final String MENU_PANEL = "MENU";
    public static final String GAME_PANEL = "GAME";

    public MainView() {
        setTitle("L'Île Interdite");

        // Using the same size as GameView would use for consistency
        int taille = 6; // Default game grid size
        int gridSize = taille * GameView.TILE_SIZE;
        int margin = 20;
        int infoWidth = 350;
        int windowWidth = gridSize + infoWidth + margin * 3;
        int windowHeight = gridSize + margin * 4;

        setSize(windowWidth, windowHeight);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        // Create the card layout and main panel
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Create the menu view (now a JPanel)
        menuView = new MenuView(this);
        mainPanel.add(menuView, MENU_PANEL);

        // Add the main panel to the frame
        add(mainPanel);

        // Show the menu first
        cardLayout.show(mainPanel, MENU_PANEL);
    }

    public void showGame(GameView gameView) {
        this.gameView = gameView;

        // Remove any existing game panel first
        try {
            mainPanel.remove(mainPanel.getComponent(1));
        } catch (IndexOutOfBoundsException e) {
            // No game panel exists yet, which is fine
        }

        // Add the new game view and show it
        mainPanel.add(gameView, GAME_PANEL);
        cardLayout.show(mainPanel, GAME_PANEL);

        // Make sure the UI is updated
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public void showMenu() {
        cardLayout.show(mainPanel, MENU_PANEL);
    }
}