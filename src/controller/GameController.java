package controller;

import model.*;
import view.GameView;
import view.MainView;
import view.PlayerView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameController {
    private Grille grille;
    private List<Joueur> joueurs;
    private int joueurActuelIndex;
    private GameView view;
    private int actionsRestantes;
    private boolean modeAssechement;
    private boolean modeKeyExchange;
    private Random random;
    private boolean gameOver;
    private MainView mainFrame;

    // Components for different responsibilities
    private TileInitializer tileInitializer;
    private PlayerController playerController;
    private GameStateController gameStateController;
    private UIController uiController;

    // Constructor for default game (all 4 classes)
    public GameController(int taille, MainView mainFrame) {
        this(taille, mainFrame, 4, new int[]{0, 1, 2, 3}); // All 4 player types
    }

    // Constructor with player count and types
    public GameController(int taille, MainView mainFrame, int playerCount, int[] playerTypes) {
        this.mainFrame = mainFrame;
        grille = new Grille(taille);
        joueurs = new ArrayList<>();
        view = new GameView(taille);
        random = new Random();
        gameOver = false;

        // Create players based on selection
        createPlayers(playerCount, playerTypes, taille);

        // Initialize the player panels in the view with only the selected players
        view.initializePlayers(playerCount, playerTypes);

        joueurActuelIndex = 0;
        actionsRestantes = 3;
        modeAssechement = false;
        modeKeyExchange = false;

        // Initialize components
        tileInitializer = new TileInitializer(grille, random);
        playerController = new PlayerController(this, grille);
        gameStateController = new GameStateController(this, grille, joueurs);
        uiController = new UIController(view, grille, joueurs);

        // Initialize special tiles
        tileInitializer.initializeSpecialTiles();

        // Initialize the GameView with tuiles
        view.initializeGrid(grille.getTuiles());

        setupEventListeners();

        uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);

        // Show the game in the main application frame
        mainFrame.showGame(view);
    }

    // Create players based on selection
    private void createPlayers(int playerCount, int[] playerTypes, int taille) {
        // Starting positions for players based on count
        int[][] startingPositions;

        if (playerCount == 2) {
            startingPositions = new int[][]{
                    {0, 0},                 // Top left
                    {taille - 1, taille - 1} // Bottom right
            };
        } else if (playerCount == 3) {
            startingPositions = new int[][]{
                    {0, 0},                 // Top left
                    {0, taille - 1},        // Top right
                    {taille - 1, taille - 1} // Bottom right
            };
        } else { // 4 players
            startingPositions = new int[][]{
                    {0, 0},                 // Top left
                    {0, taille - 1},        // Top right
                    {taille - 1, 0},        // Bottom left
                    {taille - 1, taille - 1} // Bottom right
            };
        }

        // Create players with their chosen types
        for (int i = 0; i < playerCount; i++) {
            int playerType = playerTypes[i];
            int x = startingPositions[i][0];
            int y = startingPositions[i][1];

            switch (playerType) {
                case 0:
                    joueurs.add(new Explorateur(x, y));
                    break;
                case 1:
                    joueurs.add(new Ingenieur(x, y));
                    break;
                case 2:
                    joueurs.add(new Pilote(x, y));
                    break;
                case 3:
                    joueurs.add(new Plongeur(x, y));
                    break;
                default:
                    // Fallback to explorer if invalid type
                    joueurs.add(new Explorateur(x, y));
            }
        }
    }

    private void setupEventListeners() {
        // Setup tile click listeners
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                final int x = i, y = j;
                view.addTuileActionListener(x, y, new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        handleTileClick(x, y);
                    }
                });
            }
        }

        // Gestion du bouton "Fin de Tour"
        view.getFinDeTourButton().addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!gameOver) {
                    // Inonder les tuiles et vérifier si le jeu est terminé
                    boolean gameOverAfterInondation = gameStateController.inonderTroisTuiles();

                    // Ne continuer que si le jeu n'est pas terminé
                    if (!gameOverAfterInondation) {
                        view.echo("Trois tuiles ont été inondées.");

                        // Distribution aléatoire de clés
                        Joueur joueurActuel = joueurs.get(joueurActuelIndex);
                        gameStateController.distribuerCleAleatoire(joueurActuel);

                        gameStateController.verifierVictoire();
                        passerAuJoueurSuivant();
                    }
                    else {
                        view.updateAllTuiles();
                    }
                }
            }
        });

        // Gestion du bouton "Assécher"
        view.getAssecherButton().addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(modeAssechement) {
                    modeAssechement = false;
                    view.echo("Sélectionnez une case sur laquelle se déplacer.");
                }
                else {
                    modeAssechement = true;
                    view.echo("Sélectionnez une case à assécher.");
                }
                uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
            }
        });

        // Gestion du bouton "Donner Clé"
        view.getDonnerCleButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (modeKeyExchange) {
                    modeKeyExchange = false;
                    view.setKeyExchangeMode(false);
                    view.echo("Sélectionnez une case sur laquelle se déplacer.");
                } else {
                    modeKeyExchange = true;
                    view.setKeyExchangeMode(true);
                    view.echo("Sélectionnez un joueur à qui donner une clé.");
                }
                uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
            }
        });

        // Special Action button listener
        view.getSpecialActionButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSpecialAction();
            }
        });

        // Replay button listener
        view.getReplayButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Re-initialize the GameSetupController to reattach all listeners
                mainFrame.resetGame();
                mainFrame.showPlayerCountSelection();
            }
        });

        // Menu button listener
        view.getMenuButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Show the menu view
                mainFrame.resetGame();
                mainFrame.showMenu();
            }
        });
    }

    private void handleSpecialAction() {
        Joueur joueurActuel = joueurs.get(joueurActuelIndex);

        // Check if special action is already active - cancel it
        if (playerController.isSpecialActionActive()) {
            playerController.setSpecialActionActive(false);
            modeAssechement = false;
            view.echo("Action spéciale annulée.");

            // Reset highlighting of tiles
            for (int i = 0; i < grille.getTaille(); i++) {
                for (int j = 0; j < grille.getTaille(); j++) {
                    view.highlightTuile(i, j, false);
                }
            }

            uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
            return;
        }

        // Check if player has actions left
        if (actionsRestantes <= 0) {
            view.echo("Vous n'avez plus d'actions disponibles pour ce tour.");
            return;
        }

        // Handle special action based on player type
        if (joueurActuel instanceof Ingenieur) {
            handleIngenieurSpecialAction();
        } else if (joueurActuel instanceof Pilote) {
            handlePiloteSpecialAction();
        } else if (joueurActuel instanceof Explorateur) {
            view.echo("L'Explorateur peut se déplacer et assécher en diagonale sans action spéciale.");
        } else if (joueurActuel instanceof Plongeur) {
            view.echo("Le Plongeur peut traverser les tuiles submergées sans action spéciale.");
        } else {
            view.echo("Ce joueur n'a pas d'action spéciale à activer.");
        }
    }

    private void handlePiloteSpecialAction() {
        Pilote pilote = (Pilote) joueurs.get(joueurActuelIndex);

        if (pilote.hasUsedSpecialActionThisTurn()) {
            view.echo("Vous avez déjà utilisé votre capacité de vol ce tour-ci.");
            return;
        }

        // Enter flight mode
        playerController.setSpecialActionActive(true);
        view.echo("Pilote: Cliquez sur n'importe quelle case non submergée pour vous y téléporter.");

        // Highlight all valid tiles for flight
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                if (playerController.isPiloteFlightValid(i, j)) {
                    view.highlightTuile(i, j, true);
                }
            }
        }
    }

    private void handleIngenieurSpecialAction() {
        Ingenieur ingenieur = (Ingenieur) joueurs.get(joueurActuelIndex);

        if (actionsRestantes > 0) {
            if (!ingenieur.hasUsedSpecialActionThisTurn()) {
                modeAssechement = true;
                playerController.setSpecialActionActive(true);
                view.echo("Ingénieur: Vous pouvez assécher deux tuiles pour une action. Sélectionnez la première tuile.");
                uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
            } else {
                view.echo("Vous avez déjà utilisé votre capacité spéciale ce tour-ci.");
            }
        } else {
            view.echo("Vous n'avez plus d'actions disponibles pour ce tour.");
        }
    }

    private void handleKeyExchange(int x, int y) {
        Joueur currentPlayer = joueurs.get(joueurActuelIndex);
        Tuile currentTile = grille.getTuile(currentPlayer.getX(), currentPlayer.getY());
        Tuile targetTile = grille.getTuile(x, y);

        // Check if the target tile is the same as the current player's tile
        if (currentTile != targetTile) {
            view.echo("Vous ne pouvez donner une clé qu'à un joueur sur la même case que vous.");
            return;
        }

        // Find the target player
        Joueur targetPlayer = null;
        for (Joueur player : joueurs) {
            if (player.getX() == x && player.getY() == y && player != currentPlayer) {
                targetPlayer = player;
                break;
            }
        }

        if (targetPlayer == null) {
            view.echo("Aucun joueur trouvé sur cette case.");
            return;
        }

        // Show key selection dialog
        List<TypeCle> availableKeys = currentPlayer.getCles();
        if (availableKeys.isEmpty()) {
            view.echo("Vous n'avez pas de clés à donner.");
            return;
        }

        TypeCle selectedKey = view.showKeySelectionDialog(availableKeys);
        if (selectedKey != null) {
            if (currentPlayer.giveKeyTo(targetPlayer, selectedKey)) {
                actionsRestantes--;
                view.echo("Clé donnée avec succès à " + targetPlayer.getNom());
                uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
            }
        }

        modeKeyExchange = false;
    }

    private void handleTileClick(int x, int y) {
        if (gameOver) return;

        Joueur currentPlayer = joueurs.get(joueurActuelIndex);
        Tuile currentTile = grille.getTuile(currentPlayer.getX(), currentPlayer.getY());
        Tuile targetTile = grille.getTuile(x, y);

        if (modeKeyExchange) {
            handleKeyExchange(x, y);
            return;
        }

        // Handle Pilote's flight ability
        if (playerController.isSpecialActionActive() && currentPlayer instanceof Pilote) {
            if (playerController.isPiloteFlightValid(x, y)) {
                currentPlayer.deplacer(x, y);
                actionsRestantes--;
                currentPlayer.setHasUsedSpecialActionThisTurn(true);
                playerController.setSpecialActionActive(false);
                view.echo("Pilote s'est téléporté en (" + x + ", " + y + ")");

                // Update UI
                uiController.updatePlayerPositions();
                uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);

                // Check for artifact retrieval
                gameStateController.verifierRecuperationArtefact(currentPlayer);
                return;
            } else {
                view.echo("Cette case est submergée, vous ne pouvez pas vous y téléporter.");
                return;
            }
        }

        if (modeAssechement) {
            // Handle Ingenieur's special action (dry two tiles for one action)
            if (playerController.isSpecialActionActive() && currentPlayer instanceof Ingenieur) {
                Ingenieur ingenieur = (Ingenieur) currentPlayer;

                if (playerController.estAssechementValide(currentPlayer, x, y)) {
                    grille.getTuile(x, y).assecher();
                    view.echo("Tuile (" + x + ", " + y + ") asséchée.");

                    if (ingenieur.hasUsedSpecialActionThisTurn()) {
                        // This is the second tile being dried
                        actionsRestantes--;
                        modeAssechement = false;
                        playerController.setSpecialActionActive(false);
                        ingenieur.setHasUsedSpecialActionThisTurn(false);
                        view.echo("Ingénieur a asséché deux tuiles pour une action.");
                    } else {
                        // This is the first tile being dried
                        ingenieur.setHasUsedSpecialActionThisTurn(true);
                        view.echo("Sélectionnez une deuxième tuile à assécher (même action).");
                    }

                    uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
                } else {
                    view.echo("Impossible d'assécher cette case.");
                }
            }
            // Regular drying action
            else if (actionsRestantes > 0 && playerController.estAssechementValide(currentPlayer, x, y)) {
                grille.getTuile(x, y).assecher();
                actionsRestantes--;
                view.echo("Tuile (" + x + ", " + y + ") asséchée.");
                modeAssechement = false;
                uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
            } else {
                view.echo("Impossible d'assécher cette case.");
            }
        } else {
            if (actionsRestantes > 0 && playerController.estDeplacementValide(currentPlayer, x, y)) {
                currentPlayer.deplacer(x, y);
                actionsRestantes--;
                view.echo(currentPlayer.getNom() + " déplacé en (" + x + ", " + y + ")");

                // Update UI to show player in new position
                uiController.updatePlayerPositions();

                gameStateController.verifierRecuperationArtefact(currentPlayer);
                uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
            } else {
                view.echo("Déplacement impossible");
            }
        }
    }

    private void passerAuJoueurSuivant() {
        joueurActuelIndex = (joueurActuelIndex + 1) % joueurs.size();
        actionsRestantes = 3;
        modeAssechement = false;
        playerController.setSpecialActionActive(false);

        // Reset any player-specific state
        Joueur nextJoueur = joueurs.get(joueurActuelIndex);
        if (nextJoueur instanceof Ingenieur || nextJoueur instanceof Pilote) {
            nextJoueur.setHasUsedSpecialActionThisTurn(false);
        }

        gameStateController.verifierRecuperationArtefact(nextJoueur);
        uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
        if (gameOver) {
            disableGame();

            // Show the game over buttons and hide the game buttons
            view.showGameOverButtons();
        }

        view.revalidate();
        view.repaint();
    }

    private void disableGame() {
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                if (view.getTuileView(i, j) != null) {
                    view.getTuileView(i, j).setEnabled(false);
                    view.getTuileView(i, j).removeActionListener();
                }
            }
        }
        view.getFinDeTourButton().setEnabled(false);
        view.getAssecherButton().setEnabled(false);
        view.getSpecialActionButton().setEnabled(false);
    }

    public boolean getGameOver() {
        return gameOver;
    }

    // Getters needed by other classes
    public GameView getView() {
        return view;
    }

    public List<Joueur> getJoueurs() {
        return joueurs;
    }

    public Random getRandom() {
        return random;
    }

    public Joueur getCurrentJoueur() {
        return joueurs.get(joueurActuelIndex);
    }
}