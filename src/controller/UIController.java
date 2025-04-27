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
        this.playerController = new PlayerController(null, grille);

        // Création des vues des joueurs
        for (Joueur joueur : joueurs) {
            playerViews.add(new PlayerView(joueur));
        }
    }

    public void updateView(int joueurActuelIndex, int actionsRestantes, boolean modeAssechement) {
        // M.à.j. des boutons
        view.getAssecherButton().setEnabled(actionsRestantes > 0);
        view.getDonnerCleButton().setEnabled(actionsRestantes > 0);

        // Nettoyage des highlights
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                view.highlightTuile(i, j, false);
            }
        }

        Joueur joueurActuel = joueurs.get(joueurActuelIndex);
        view.getSpecialActionButton().setEnabled(joueurActuel.hasSpecialAction() && actionsRestantes > 0);

        // M.à.j des vues des tuiles
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                TuileView tuileView = view.getTuileView(i, j);
                if (tuileView != null) {
                    tuileView.updateView();

                    // Highlights
                    if (modeAssechement) {
                        if (playerController.estAssechementValide(joueurActuel, i, j)) {
                            view.highlightTuile(i, j, true);
                        }
                    } else {
                        if (view.isKeyExchangeMode()) {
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

        // M.à.J des infos des joueurs
        view.setActionsLabel(actionsRestantes);
        view.setActivePlayer(joueurActuelIndex);

        // M.à.J de l'inventaire
        updateInventoryDisplay();

        // M.à.J des positions des joueurs
        updatePlayerPositions();

        // M.à.J de la grille
        view.updateAllTuiles();
    }

    private void updateInventoryDisplay() {
        // Conversion
        String[][] playerKeys = new String[joueurs.size()][];
        for (int i = 0; i < joueurs.size(); i++) {
            playerKeys[i] = getPlayerKeyTypes(joueurs.get(i));
        }

        // Transformation en Strin Array
        String[] collectedArtifacts = getCollectedArtifactTypes();

        // M.à.J de l'UI
        view.updatePlayerKeys(playerKeys);
        view.updateArtifacts(collectedArtifacts);
    }

    // Fonction auxiliaire des clés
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

    // Fonction auxiliaire des artéfacts collectés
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

    // Fonction auxiliaire de M.à.J des positions des joueurs
    public void updatePlayerPositions() {
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                if (view.getTuileView(i, j) != null) {
                    view.getTuileView(i, j).clearPlayerViews();
                }
            }
        }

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