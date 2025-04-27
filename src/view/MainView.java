package view;

import controller.GameSetupController;

import javax.swing.*;
import java.awt.*;

public class MainView extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private MenuView menuView;
    private PlayerCountView playerCountView;
    private PlayerTypeView playerTypeView;
    public static int WINDOW_WIDTH, WINDOW_HEIGHT;
    private GameSetupController gameSetupController;

    public MainView() {
        setTitle("L'Île Interdite");

        // Using the same size as GameView would use for consistency
        int taille = 6; // Default game grid size
        int gridSize = taille * GameView.TILE_SIZE;
        int margin = 20;
        int infoWidth = 350;
        WINDOW_WIDTH = gridSize + infoWidth + margin * 3;
        WINDOW_HEIGHT = gridSize + margin * 4;

        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Initialize all views
        menuView = new MenuView(this);
        playerCountView = new PlayerCountView();
        playerTypeView = new PlayerTypeView();

        // Add views to the card layout
        mainPanel.add(menuView, "menu");
        mainPanel.add(playerCountView, "playerCount");
        mainPanel.add(playerTypeView, "playerType");

        // Show menu by default
        cardLayout.show(mainPanel, "menu");

        add(mainPanel);
        setVisible(true);

        gameSetupController = new GameSetupController(this);
    }

    public void showMenu() {
        playerCountView.reset();
        playerTypeView.reset();
//        playerCountView.resetListeners();
//        playerTypeView.resetListeners();
        cardLayout.show(mainPanel, "menu");
    }

    public void showPlayerCountSelection() {
        playerCountView.reset();
        //playerCountView.resetListeners();
        cardLayout.show(mainPanel, "playerCount");
    }

    public void showPlayerTypeSelection(int totalPlayers) {
        playerTypeView.setTotalPlayers(totalPlayers);
        cardLayout.show(mainPanel, "playerType");
    }

    public void showGame(JPanel gameView) {
        // Remove any previous game panel
        try {
            mainPanel.remove(mainPanel.getComponent(mainPanel.getComponentCount() - 1));
        } catch (ArrayIndexOutOfBoundsException e) {
            // No game panel yet, ignore
        }

        // Add the new game panel
        mainPanel.add(gameView, "game");
        cardLayout.show(mainPanel, "game");

        // Force revalidation
        revalidate();
        repaint();
    }

    public PlayerCountView getPlayerCountView() {
        return playerCountView;
    }

    public PlayerTypeView getPlayerTypeView() {
        return playerTypeView;
    }

//    public void reinitializeGameSetupController() {
//        playerCountView.resetListeners();
//        playerTypeView.resetListeners();
//        this.gameSetupController = new GameSetupController(this);
//    }


    public void resetGame() {
        // Safely remove the current GameView if it exists
        try {
            mainPanel.removeAll();
            playerCountView = new PlayerCountView();
            playerTypeView = new PlayerTypeView();
            mainPanel.add(menuView, "menu");
            mainPanel.add(playerCountView, "playerCount");
            mainPanel.add(playerTypeView, "playerType");

            gameSetupController = new GameSetupController(this);
        } catch (Exception e) {
            e.printStackTrace();
        }

        cardLayout.show(mainPanel, "menu");
        revalidate();
        repaint();
    }
}