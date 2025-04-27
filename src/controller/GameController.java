package controller;

import model.Grille;
import model.Joueur;
import view.GameView;
import view.MainView;
import view.MainView;
import view.MenuView;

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
    private Random random;
    private boolean gameOver;
    private MainView mainFrame;

    // Components for different responsibilities
    private TileInitializer tileInitializer;
    private PlayerController playerController;
    private GameStateController gameStateController;
    private UIController uiController;

    public GameController(int taille, MainView mainFrame) {
        this.mainFrame = mainFrame;
        grille = new Grille(taille);
        joueurs = new ArrayList<>();
        view = new GameView(taille);
        random = new Random();
        gameOver = false;

        // Création de joueurs
        joueurs.add(new Joueur("Explorateur", 0, 0));
        joueurs.add(new Joueur("Plongeur", taille - 1, taille - 1));

        joueurActuelIndex = 0;
        actionsRestantes = 3;
        modeAssechement = false;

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

        // Replay button listener
        view.getReplayButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Start a new game
                new GameController(grille.getTaille(), mainFrame);
            }
        });

        // Menu button listener
        view.getMenuButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Show the menu view
                mainFrame.showMenu();
            }
        });
    }

    // The rest of the GameController methods remain the same...
    private void handleTileClick(int x, int y) {
        Joueur joueurActuel = joueurs.get(joueurActuelIndex);

        if (modeAssechement) {
            if (actionsRestantes > 0 && playerController.estAssechementValide(joueurActuel, x, y)) {
                grille.getTuile(x, y).assecher();
                actionsRestantes--;
                view.echo("Tuile (" + x + ", " + y + ") asséchée.");
                modeAssechement = false;
                uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
            } else {
                view.echo("Impossible d'assécher cette case.");
            }
        } else {
            if (actionsRestantes > 0 && playerController.estDeplacementValide(joueurActuel, x, y)) {
                joueurActuel.deplacer(x, y);
                actionsRestantes--;
                view.echo(joueurActuel.getNom() + " déplacé en (" + x + ", " + y + ")");

                // Update UI to show player in new position
                uiController.updatePlayerPositions();

                gameStateController.verifierRecuperationArtefact(joueurActuel);
                uiController.updateView(joueurActuelIndex, actionsRestantes, modeAssechement);
            } else {
                view.echo("Déplacement impossible");
            }
        }
    }

    private void passerAuJoueurSuivant() {
        joueurActuelIndex = (joueurActuelIndex + 1) % joueurs.size();
        actionsRestantes = 3;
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
}