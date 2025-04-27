package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.Grille;
import model.Joueur;
import model.TypeArtefact;
import model.TypeCle;
import view.GameView;
import view.PlayerView;
import view.TuileView;

public class UIController {
    private GameView view;
    private Grille grille;
    private List<Joueur> joueurs;
    private PlayerController playerController;

    private ArrayList<PlayerView> playerViews = new ArrayList<>();

    public UIController(GameView view, Grille grille, List<Joueur> joueurs) {
        this.view = view;
        this.grille = grille;
        this.joueurs = joueurs;
        this.playerController = new PlayerController(null, grille); // Just for validation methods

        // Create player views
        for (Joueur joueur : joueurs) {
            playerViews.add(new PlayerView(joueur));
        }
    }

    public void updateView(int joueurActuelIndex, int actionsRestantes, boolean modeAssechement) {
        // Update button states
        view.getAssecherButton().setEnabled(actionsRestantes > 0);
        view.getDonnerCleButton().setEnabled(actionsRestantes > 0);

        // Clear all highlights first
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                view.highlightTuile(i, j, false);
            }
        }

        Joueur joueurActuel = joueurs.get(joueurActuelIndex);
        view.getSpecialActionButton().setEnabled(joueurActuel.hasSpecialAction() && actionsRestantes > 0);

        // Update all tile views
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                TuileView tuileView = view.getTuileView(i, j);
                if (tuileView != null) {
                    // Update the tile view (it will handle its own appearance)
                    tuileView.updateView();

                    // Highlight tiles that are valid moves for the current player
                    if (modeAssechement) {
                        if (playerController.estAssechementValide(joueurActuel, i, j)) {
                            view.highlightTuile(i, j, true);
                        }
                    } else {
                        // Check if we're in key exchange mode
                        if (view.isKeyExchangeMode()) {
                            // Highlight tiles with other players on the same tile as the current player
                            if (i == joueurActuel.getX() && j == joueurActuel.getY()) {
                                for (Joueur otherPlayer : joueurs) {
                                    if (otherPlayer != joueurActuel && 
                                        otherPlayer.getX() == i && 
                                        otherPlayer.getY() == j) {
                                        view.highlightTuile(i, j, true);
                                        break;
                                    }
                                }
                            }
                        } else {
                            if (playerController.estDeplacementValide(joueurActuel, i, j)) {
                                view.highlightTuile(i, j, true);
                            }
                        }
                    }
                }
            }
        }

        // Update player info
        //view.setJoueurLabel(joueurActuel.getNom());
        view.setActionsLabel(actionsRestantes);
        view.setActivePlayer(joueurActuelIndex);

        // Update inventory display
        updateInventoryDisplay();

        // Update player positions on the grid
        updatePlayerPositions();

        // Update the grid
        view.updateAllTuiles();
    }

    private void updateInventoryDisplay() {
        // Convert player keys to string arrays for the new UI
        String[][] playerKeys = new String[joueurs.size()][];
        for (int i = 0; i < joueurs.size(); i++) {
            playerKeys[i] = getPlayerKeyTypes(joueurs.get(i));
        }

        // Get collected artifacts as a string array
        String[] collectedArtifacts = getCollectedArtifactTypes();

        // Update the UI
        view.updatePlayerKeys(playerKeys);
        view.updateArtifacts(collectedArtifacts);
    }

    /**
     * Get an array of key types a player has
     */
    private String[] getPlayerKeyTypes(Joueur joueur) {
        List<String> keyTypes = new ArrayList<>();
        Map<TypeCle, Integer> keyCounts = joueur.getKeyCounts();

        for (Map.Entry<TypeCle, Integer> entry : keyCounts.entrySet()) {
            String keyType = entry.getKey().name();
            int count = entry.getValue();
            if (count > 1) {
                keyType += " x" + count;
            }
            keyTypes.add(keyType);
        }

        return keyTypes.toArray(new String[0]);
    }

    /**
     * Get an array of collected artifact types
     */
    private String[] getCollectedArtifactTypes() {
        List<String> artifactTypes = new ArrayList<>();

        for (TypeArtefact artefact : TypeArtefact.values()) {
            boolean artefactCollected = false;
            for (Joueur joueur : joueurs) {
                if (joueur.getArtefacts().contains(artefact)) {
                    artefactCollected = true;
                    break;
                }
            }

            if (artefactCollected) {
                artifactTypes.add(artefact.name());
            }
        }

        return artifactTypes.toArray(new String[0]);
    }

    public void updatePlayerPositions() {
        // First clear all player views from all tiles
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                if (view.getTuileView(i, j) != null) {
                    view.getTuileView(i, j).clearPlayerViews();
                }
            }
        }

        // Then place player views on their current tiles
        for (int i = 0; i < joueurs.size(); i++) {
            Joueur joueur = joueurs.get(i);
            int x = joueur.getX();
            int y = joueur.getY();

            if (view.getTuileView(x, y) != null) {
                ArrayList<PlayerView> playersOnTile = new ArrayList<>();

                // Find all players on this tile
                for (int j = 0; j < joueurs.size(); j++) {
                    if (joueurs.get(j).getX() == x && joueurs.get(j).getY() == y) {
                        playersOnTile.add(playerViews.get(j));
                    }
                }

                view.getTuileView(x, y).setPlayerViews(playersOnTile);
            }
        }
    }
}