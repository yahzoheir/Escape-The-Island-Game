package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import view.MainView;
import view.PlayerCountView;
import view.PlayerTypeView;

public class GameSetupController {
    private MainView mainView;
    private PlayerCountView playerCountView;
    private PlayerTypeView playerTypeView;
    private int totalPlayers;

    public GameSetupController(MainView mainView) {
        this.mainView = mainView;
        this.playerCountView = mainView.getPlayerCountView();
        this.playerTypeView = mainView.getPlayerTypeView();

        setupEventListeners();
    }

    // Mise en place des events listeners pour les vues de création de partie
    private void setupEventListeners() {
        // Vue de nombre de joueurs
        playerCountView.addTwoPlayersButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                totalPlayers = 2;
                mainView.showPlayerTypeSelection(totalPlayers);
            }
        });

        playerCountView.addThreePlayersButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                totalPlayers = 3;
                mainView.showPlayerTypeSelection(totalPlayers);
            }
        });

        playerCountView.addFourPlayersButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                totalPlayers = 4;
                mainView.showPlayerTypeSelection(totalPlayers);
            }
        });

        playerCountView.addBackButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainView.showMenu();
            }
        });

        // Vue de choix des personnages
        playerTypeView.addBackButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainView.showPlayerCountSelection();
            }
        });

        playerTypeView.addNextButtonListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (playerTypeView.isSelectionComplete()) {
                    startGame();
                } else {
                    playerTypeView.nextPlayer();
                }
            }
        });
    }

    // Lancement de la partie
    private void startGame() {
        int[] selectedTypes = playerTypeView.getSelectedPlayerTypes();
        startNewGame(selectedTypes);
    }
    
    private void startNewGame(int[] playerTypes) {
        // Create a new game with the selected number of players and types
        GameController gameController = new GameController(6, mainView, totalPlayers, playerTypes);
    }
}