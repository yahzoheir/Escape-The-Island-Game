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
            
            // Compter le nombre de clés
            int keyCount = 0;
            for (TypeCle cle : joueur.getCles()) {
                if (cle == cleNecessaire) {
                    keyCount++;
                }
            }
            
            if (keyCount >= 4) {
                // Si c'est bon, on retire les 4 clés.
                for (int i = 0; i < 4; i++) {
                    joueur.getCles().remove(cleNecessaire);
                }
                joueur.addArtefact(TypeArtefact.valueOf(typeTuile.name()));
                tuileActuelle.setTypeSpecial(Tuile.TypeTuileSpeciale.NORMAL);
                controller.getView().echo("Artefact " + typeTuile + " récupéré !");
            }
        }
    }

    // Vérification des conditions de victoire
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

    // A chaque tour, on inonde trois tuiles aléatoirement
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

    // Vérification des conditions de défaite
    private void checkDefeatConditions() {
        // Héliport submergé
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                Tuile tuile = grille.getTuile(i, j);
                if (tuile.getTypeSpecial() == Tuile.TypeTuileSpeciale.HELICOPTERE &&
                        tuile.getEtat() == Tuile.Etat.SUBMERGEE) {

                    controller.getView().echo("Défaite : le héliport a été submergé...");

                    // Pour être sûr que les echo s'effectuent
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        // Ignoré
                    }

                    controller.setGameOver(true);
                }
            }
        }

        // Vérification des artéfacts submergés : on ne doit pas l'avoir collecté ET il ne reste plus aucune case non submergée de cet artefact
        for (TypeArtefact typeSpecial : TypeArtefact.values()) {
            boolean artefactCollected = false;
            for (Joueur joueur : joueurs) {
                if (joueur.getArtefacts().contains(TypeArtefact.valueOf(typeSpecial.name()))) {
                    artefactCollected = true;
                    break;
                }
            }

            if (artefactCollected) {
                continue;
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
                controller.getView().echo("Défaite : l'artefact " + typeSpecial + " est devenu inaccessible.");

                // Pour être sûr que les echo s'effectuent
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    // Ignore
                }

                controller.setGameOver(true);
            }
        }
    }

    // A chaque tour, on distribue ou non une clé aléatoirement
    public void distribuerCleAleatoire(Joueur joueur) {
        if(!controller.getGameOver()) {
            if (controller.getRandom().nextDouble() < 0.5) {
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