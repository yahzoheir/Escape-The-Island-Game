// 4. GameStateManager class (GameStateManager.java)
package controller;

import java.util.ArrayList;
import java.util.List;
import model.Grille;
import model.Joueur;
import model.Tuile;
import model.TypeArtefact;
import model.TypeCle;

public class GameStateController {
    private GameController controller;
    private Grille grille;
    private List<Joueur> joueurs;

    public GameStateController(GameController controller, Grille grille, List<Joueur> joueurs) {
        this.controller = controller;
        this.grille = grille;
        this.joueurs = joueurs;
    }

    public void verifierRecuperationArtefact(Joueur joueur) {
        Tuile tuileActuelle = grille.getTuile(joueur.getX(), joueur.getY());
        Tuile.TypeTuileSpeciale typeTuile = tuileActuelle.getTypeSpecial();

        if (typeTuile != Tuile.TypeTuileSpeciale.NORMAL && typeTuile != Tuile.TypeTuileSpeciale.HELICOPTERE) {
            TypeCle cleNecessaire = TypeCle.valueOf(typeTuile.name());
            
            // Count how many keys of the required type the player has
            int keyCount = 0;
            for (TypeCle cle : joueur.getCles()) {
                if (cle == cleNecessaire) {
                    keyCount++;
                }
            }
            
            if (keyCount >= 4) {
                // Remove four keys of the required type
                for (int i = 0; i < 4; i++) {
                    joueur.getCles().remove(cleNecessaire);
                }
                joueur.addArtefact(TypeArtefact.valueOf(typeTuile.name()));
                tuileActuelle.setTypeSpecial(Tuile.TypeTuileSpeciale.NORMAL);
                controller.getView().echo("Artefact " + typeTuile + " récupéré !");
            }
        }
    }

    public void verifierVictoire() {
        boolean tousLesArtefacts = true;
        for (TypeArtefact type : TypeArtefact.values()) {
            boolean artefactTrouve = false;
            for (Joueur joueur : joueurs) {
                if (joueur.getArtefacts().contains(type)) {
                    artefactTrouve = true;
                    break;
                }
            }
            if (!artefactTrouve) {
                tousLesArtefacts = false;
                break;
            }
        }

        boolean tousSurHelicoptere = true;
        for (Joueur joueur : joueurs) {
            Tuile tuile = grille.getTuile(joueur.getX(), joueur.getY());
            if (tuile.getTypeSpecial() != Tuile.TypeTuileSpeciale.HELICOPTERE) {
                tousSurHelicoptere = false;
                break;
            }
        }

        if (tousLesArtefacts && tousSurHelicoptere) {
            controller.getView().echo("Victoire ! Vous avez quitté l'île !");
            controller.setGameOver(true);
        }
    }

    public boolean inonderTroisTuiles() {
        List<Tuile> tuilesDisponibles = new ArrayList<>();

        // Créer une liste de tuiles inondables
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                Tuile currentTuile = grille.getTuile(i,j);
                if (!currentTuile.isSubmergee()) {
                    tuilesDisponibles.add(currentTuile);
                    for (Joueur joueur : joueurs) {
                        if (i == joueur.getX() && j == joueur.getY() && currentTuile.isInondee()) {
                            tuilesDisponibles.remove(currentTuile);
                        }
                    }
                }
            }
        }

        // Inonder 3 tuiles aléatoirement
        for (int i = 0; i < 3 && !tuilesDisponibles.isEmpty(); i++) {
            int index = controller.getRandom().nextInt(tuilesDisponibles.size());
            Tuile tuile = tuilesDisponibles.get(index);
            tuile.inonder();
            tuilesDisponibles.remove(index);
        }

        checkDefeatConditions();

        return controller.getGameOver();
    }

    private void checkDefeatConditions() {
        // Check for submerged heliport
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                Tuile tuile = grille.getTuile(i, j);
                if (tuile.getTypeSpecial() == Tuile.TypeTuileSpeciale.HELICOPTERE &&
                        tuile.getEtat() == Tuile.Etat.SUBMERGEE) {

                    controller.getView().echo("Défaite : le héliport a été submergé...");

                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        // Ignore
                    }

                    controller.setGameOver(true);
                }
            }
        }

        // Check for submerged artefact tiles
        for (TypeArtefact typeSpecial : TypeArtefact.values()) {
            boolean artefactCollected = false;
            for (Joueur joueur : joueurs) {
                if (joueur.getArtefacts().contains(TypeArtefact.valueOf(typeSpecial.name()))) {
                    artefactCollected = true;
                    break;
                }
            }

            if (artefactCollected) {
                continue; // No need to check if the artefact is already collected
            }

            boolean atLeastOneTileNotSubmerged = false;
            for (int i = 0; i < grille.getTaille(); i++) {
                for (int j = 0; j < grille.getTaille(); j++) {
                    Tuile tuile = grille.getTuile(i, j);
                    if (tuile.getTypeSpecial() == Tuile.TypeTuileSpeciale.valueOf(typeSpecial.name()) && tuile.getEtat() != Tuile.Etat.SUBMERGEE) {
                        atLeastOneTileNotSubmerged = true;
                        break;
                    }
                }
                if (atLeastOneTileNotSubmerged) {
                    break;
                }
            }

            if (!atLeastOneTileNotSubmerged) {
                // All tiles for this artefact are submerged, and it's not collected => defeat
                controller.getView().echo("Défaite : l'artefact " + typeSpecial + " est devenu inaccessible.");

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    // Ignore
                }

                controller.setGameOver(true);
            }
        }
    }

    public void distribuerCleAleatoire(Joueur joueur) {
        if(!controller.getGameOver()) {
            if (controller.getRandom().nextDouble() < 0.5) {
                // Get list of artefacts not yet collected
                List<TypeCle> clesDisponibles = new ArrayList<>();
                for (TypeCle cle : TypeCle.values()) {
                    if (!isArtefactCollected(TypeArtefact.valueOf(cle.name()))) {
                        clesDisponibles.add(cle);
                    }
                }

                if (!clesDisponibles.isEmpty()) {
                    TypeCle cleTrouvee = clesDisponibles.get(controller.getRandom().nextInt(clesDisponibles.size()));
                    joueur.addCle(cleTrouvee);
                    controller.getView().echo(joueur.getNom() + " a trouvé une clé de " + cleTrouvee + " !");
                } else {
                    controller.getView().echo("Plus de clés disponibles - tous les artefacts ont été collectés !");
                }
            } else {
                controller.getView().echo("Pas de clé trouvée cette fois.");
            }
        }
    }

    private boolean isArtefactCollected(TypeArtefact artefact) {
        for (Joueur joueur : joueurs) {
            if (joueur.getArtefacts().contains(artefact)) {
                return true;
            }
        }
        return false;
    }
}