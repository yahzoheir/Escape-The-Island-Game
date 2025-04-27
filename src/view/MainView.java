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

        int taille = 6;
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

        // Initialisation des vues
        menuView = new MenuView(this);
        playerCountView = new PlayerCountView();
        playerTypeView = new PlayerTypeView();

        // Ajout des vues
        mainPanel.add(menuView, "menu");
        mainPanel.add(playerCountView, "playerCount");
        mainPanel.add(playerTypeView, "playerType");

        // Affichage du menu par défaut
        cardLayout.show(mainPanel, "menu");

        add(mainPanel);
        setVisible(true);

        gameSetupController = new GameSetupController(this);
    }

    // Méthode auxiliaire d'affichage du menu
    public void showMenu() {
        playerCountView.reset();
        playerTypeView.reset();
        cardLayout.show(mainPanel, "menu");
    }

    // Méthode auxiliaire d'affichage de la sélection du nombre de joueurs
    public void showPlayerCountSelection() {
        playerCountView.reset();
        cardLayout.show(mainPanel, "playerCount");
    }

    // Méthode auxiliaire d'affichage de la sélection des personnages
    public void showPlayerTypeSelection(int totalPlayers) {
        playerTypeView.setTotalPlayers(totalPlayers);
        cardLayout.show(mainPanel, "playerType");
    }

    // Méthode auxiliaire d'affichage du jeu
    public void showGame(JPanel gameView) {
        try {
            mainPanel.remove(mainPanel.getComponent(mainPanel.getComponentCount() - 1));
        } catch (ArrayIndexOutOfBoundsException e) {
            // Ignorer
        }

        // Ajout du nouveau GamePanel
        mainPanel.add(gameView, "game");
        cardLayout.show(mainPanel, "game");

        // Forcer la revalidation
        revalidate();
        repaint();
    }

    // Getters des vues
    public PlayerCountView getPlayerCountView() {
        return playerCountView;
    }

    public PlayerTypeView getPlayerTypeView() {
        return playerTypeView;
    }

    // Méthode auxiliaire de redémarrage / reset de l'UI
    public void resetGame() {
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