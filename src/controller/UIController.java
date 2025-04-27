package controller;

import model.Grille;
import model.Joueur;
import model.TypeArtefact;
import model.TypeCle;
import view.GameView;
import view.PlayerView;
import view.TuileView;

import java.util.ArrayList;
import java.util.List;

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

        // Clear all highlights first
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                view.highlightTuile(i, j, false);
            }
        }

        Joueur joueurActuel = joueurs.get(joueurActuelIndex);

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
                        if (playerController.estDeplacementValide(joueurActuel, i, j)) {
                            view.highlightTuile(i, j, true);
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
        String[] player1Keys = getPlayerKeyTypes(joueurs.get(0));
        String[] player2Keys = getPlayerKeyTypes(joueurs.get(1));

        // Get collected artifacts as a string array
        String[] collectedArtifacts = getCollectedArtifactTypes();

        // Update the UI
        view.updatePlayerKeys(player1Keys, player2Keys);
        view.updateArtifacts(collectedArtifacts);

        // Also update the legacy inventory method to maintain compatibility
        updateLegacyInventoryDisplay();
    }

    /**
     * Get an array of key types a player has
     */
    private String[] getPlayerKeyTypes(Joueur joueur) {
        List<String> keyTypes = new ArrayList<>();

        for (TypeCle cle : TypeCle.values()) {
            if (joueur.getCles().contains(cle)) {
                keyTypes.add(cle.name());
            }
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

    /**
     * Update the legacy inventory display method (to maintain compatibility)
     */
    private void updateLegacyInventoryDisplay() {
        StringBuilder player1Keys = new StringBuilder();
        StringBuilder player2Keys = new StringBuilder();
        StringBuilder sharedArtefacts = new StringBuilder();

        // Keys for player 1
        for (TypeCle cle : TypeCle.values()) {
            if (joueurs.get(0).getCles().contains(cle)) {
                switch (cle) {
                    case AIR: player1Keys.append("💨"); break;
                    case EAU: player1Keys.append("💧"); break;
                    case FEU: player1Keys.append("🔥"); break;
                    case TERRE: player1Keys.append("🌍"); break;
                }
            }
        }

        // Keys for player 2
        for (TypeCle cle : TypeCle.values()) {
            if (joueurs.get(1).getCles().contains(cle)) {
                switch (cle) {
                    case AIR: player2Keys.append("💨"); break;
                    case EAU: player2Keys.append("💧"); break;
                    case FEU: player2Keys.append("🔥"); break;
                    case TERRE: player2Keys.append("🌍"); break;
                }
            }
        }

        // Shared artefacts
        for (TypeArtefact artefact : TypeArtefact.values()) {
            boolean artefactCollected = false;
            for (Joueur joueur : joueurs) {
                if (joueur.getArtefacts().contains(artefact)) {
                    artefactCollected = true;
                    break;
                }
            }
            if (artefactCollected) {
                switch (artefact) {
                    case AIR: sharedArtefacts.append("💨"); break;
                    case EAU: sharedArtefacts.append("💧"); break;
                    case FEU: sharedArtefacts.append("🔥"); break;
                    case TERRE: sharedArtefacts.append("🌍"); break;
                }
            }
        }

        view.setInventory(
                player1Keys.length() == 0 ? "aucune" : player1Keys.toString(),
                player2Keys.length() == 0 ? "aucune" : player2Keys.toString(),
                sharedArtefacts.length() == 0 ? "aucun" : sharedArtefacts.toString()
        );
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