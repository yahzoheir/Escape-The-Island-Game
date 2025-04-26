// 5. UIUpdater class (UIUpdater.java)
package controller;

import model.Grille;
import model.Joueur;
import model.TypeArtefact;
import model.TypeCle;
import view.GameView;
import view.TuileView;

import java.util.List;

public class UIController {
    private GameView view;
    private Grille grille;
    private List<Joueur> joueurs;
    private PlayerController playerController;

    public UIController(GameView view, Grille grille, List<Joueur> joueurs) {
        this.view = view;
        this.grille = grille;
        this.joueurs = joueurs;
        this.playerController = new PlayerController(null, grille); // Just for validation methods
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

                    // Add player indicators if they're on this tile
                    boolean player1Here = (joueurs.get(0).getX() == i && joueurs.get(0).getY() == j);
                    boolean player2Here = (joueurs.get(1).getX() == i && joueurs.get(1).getY() == j);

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

                    // Add player indicators
                    if (player1Here || player2Here) {
                        String players = "";
                        if (player1Here) players += "🚶";
                        if (player2Here) players += "🚶";
                        setPlayersOnTuileView(tuileView, players);
                    } else {
                        setPlayersOnTuileView(tuileView, "");
                    }
                }
            }
        }

        view.setJoueurLabel(joueurActuel.getNom());
        view.setActionsLabel(actionsRestantes);

        // Build inventory strings
        updateInventoryDisplay();
    }

    private void updateInventoryDisplay() {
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

    // Helper method to set players on a TuileView
    private void setPlayersOnTuileView(TuileView tuileView, String players) {
        tuileView.setPlayers(players);
    }
}