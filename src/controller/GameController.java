package controller;

import model.Grille;
import model.Joueur;
import model.TypeCle;
import model.TypeArtefact;
import model.Tuile;
import view.GameView;
import javax.swing.JButton;

import java.awt.*;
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
    private List<int[]> artefactTiles; // Track positions of artefact tiles

    public GameController(int taille) {
        grille = new Grille(taille);
        joueurs = new ArrayList<>();
        view = new GameView(taille);
        random = new Random();
        gameOver = false;
        artefactTiles = new ArrayList<>();

        // Création de joueurs
        joueurs.add(new Joueur("Explorateur", 0, 0));
        joueurs.add(new Joueur("Plongeur", taille - 1, taille - 1));

        joueurActuelIndex = 0;
        actionsRestantes = 3;
        modeAssechement = false;

        // Initialize special tiles
        initializeSpecialTiles();

        // Gestion des déplacements
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                int x = i, y = j;
                view.getButton(i, j).addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        Joueur joueurActuel = joueurs.get(joueurActuelIndex);

                        if (modeAssechement) {
                            if (actionsRestantes > 0 && estAssechementValide(joueurActuel, x, y)) {
                                grille.getTuile(x, y).assecher();
                                actionsRestantes--;
                                view.echo("Tuile (" + x + ", " + y + ") asséchée.");
                                modeAssechement = false;
                                mettreAJourVue();
                            } else {
                                view.echo("Impossible d'assécher cette case.");
                            }
                        } else {
                            if (actionsRestantes > 0 && estDeplacementValide(joueurActuel, x, y)) {
                                joueurActuel.deplacer(x, y);
                                actionsRestantes--;
                                view.echo(joueurActuel.getNom() + " déplacé en (" + x + ", " + y + ")");
                                verifierRecuperationArtefact(joueurActuel);
                                mettreAJourVue();
                            } else {
                                view.echo("Déplacement impossible");
                            }
                        }
                    }
                });
            }
        }

        // Gestion du bouton "Fin de Tour"
        view.getFinDeTourButton().addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (gameOver) return;
                
                grille.inonderTroisTuiles();
                view.echo("Trois tuiles ont été inondées.");
                
                // Distribution aléatoire de clés
                Joueur joueurActuel = joueurs.get(joueurActuelIndex);
                distribuerCleAleatoire(joueurActuel);
                
                verifierVictoire();
                if (!gameOver) {
                    passerAuJoueurSuivant();
                }
            }
        });

        // Gestion du bouton "Assécher"
        view.getAssecherButton().addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                modeAssechement = true;
                view.echo("Sélectionnez une case à assécher.");
            }
        });

        mettreAJourVue();
        view.setVisible(true);
    }

    private boolean arePositionsAdjacent(int x1, int y1, int x2, int y2) {
        // Check if positions are adjacent (including diagonally)
        return Math.abs(x1 - x2) <= 1 && Math.abs(y1 - y2) <= 1;
    }

    private boolean canPlaceArtefactType(List<int[]> existingPositions, Tuile.TypeTuileSpeciale type, int x, int y) {
        // Check if any existing tile of the same type is adjacent
        for (int[] pos : existingPositions) {
            if (grille.getTuile(pos[0], pos[1]).getTypeSpecial() == type &&
                arePositionsAdjacent(x, y, pos[0], pos[1])) {
                return false;
            }
        }
        return true;
    }

    private void initializeSpecialTiles() {
        // First, ensure all tiles are normal
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                grille.getTuile(i, j).setTypeSpecial(Tuile.TypeTuileSpeciale.NORMAL);
            }
        }

        List<int[]> placedPositions = new ArrayList<>();

        // Place HELICOPTERE
        List<int[]> availablePositions = new ArrayList<>();
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                availablePositions.add(new int[]{i, j});
            }
        }
        int[] heliPos = placeSpecialTile(availablePositions, Tuile.TypeTuileSpeciale.HELICOPTERE);
        if (heliPos != null) {
            placedPositions.add(heliPos);
        }

        // Place exactly two tiles for each artefact type
        Tuile.TypeTuileSpeciale[] artefactTypes = {
            Tuile.TypeTuileSpeciale.AIR,
            Tuile.TypeTuileSpeciale.EAU,
            Tuile.TypeTuileSpeciale.FEU,
            Tuile.TypeTuileSpeciale.TERRE
        };

        for (Tuile.TypeTuileSpeciale type : artefactTypes) {
            int placed = 0;
            while (placed < 2) {
                // Get all valid positions for this type
                List<int[]> validPositions = new ArrayList<>();
                for (int i = 0; i < grille.getTaille(); i++) {
                    for (int j = 0; j < grille.getTaille(); j++) {
                        if (grille.getTuile(i, j).getTypeSpecial() == Tuile.TypeTuileSpeciale.NORMAL &&
                            canPlaceArtefactType(placedPositions, type, i, j)) {
                            validPositions.add(new int[]{i, j});
                        }
                    }
                }

                if (!validPositions.isEmpty()) {
                    int index = random.nextInt(validPositions.size());
                    int[] pos = validPositions.get(index);
                    grille.getTuile(pos[0], pos[1]).setTypeSpecial(type);
                    placedPositions.add(pos);
                    artefactTiles.add(pos);
                    placed++;
                } else {
                    // If we can't place both tiles non-adjacently, reset and try again
                    initializeSpecialTiles();
                    return;
                }
            }
        }
    }

    private int[] placeSpecialTile(List<int[]> availablePositions, Tuile.TypeTuileSpeciale type) {
        if (!availablePositions.isEmpty()) {
            int index = random.nextInt(availablePositions.size());
            int[] pos = availablePositions.remove(index);
            grille.getTuile(pos[0], pos[1]).setTypeSpecial(type);
            return pos;
        }
        return null;
    }

    private void verifierRecuperationArtefact(Joueur joueur) {
        Tuile tuileActuelle = grille.getTuile(joueur.getX(), joueur.getY());
        Tuile.TypeTuileSpeciale typeTuile = tuileActuelle.getTypeSpecial();
        
        if (typeTuile != Tuile.TypeTuileSpeciale.NORMAL && typeTuile != Tuile.TypeTuileSpeciale.HELICOPTERE) {
            TypeCle cleNecessaire = TypeCle.valueOf(typeTuile.name());
            if (joueur.getCles().contains(cleNecessaire)) {
                joueur.getCles().remove(cleNecessaire);
                joueur.addArtefact(TypeArtefact.valueOf(typeTuile.name()));
                view.echo("Artefact " + typeTuile + " récupéré !");
            }
        }
    }

    private void verifierVictoire() {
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
            view.echo("Victoire ! Vous avez quitté l'île !");
            // Disable all buttons
            for (int i = 0; i < grille.getTaille(); i++) {
                for (int j = 0; j < grille.getTaille(); j++) {
                    view.getButton(i, j).setEnabled(false);
                }
            }
            view.getFinDeTourButton().setEnabled(false);
            view.getAssecherButton().setEnabled(false);
        }
    }

    private void passerAuJoueurSuivant() {
        joueurActuelIndex = (joueurActuelIndex + 1) % joueurs.size();
        actionsRestantes = 3;
        mettreAJourVue();
    }

    private boolean estDeplacementValide(Joueur joueur, int newX, int newY) {
        int currentX = joueur.getX();
        int currentY = joueur.getY();
        boolean estAdjacente = (Math.abs(newX - currentX) == 1 && newY == currentY) ||
                (Math.abs(newY - currentY) == 1 && newX == currentX);
        boolean caseNonSubmergee = !grille.getTuile(newX, newY).isSubmergee();
        return estAdjacente && caseNonSubmergee;
    }

    private boolean estAssechementValide(Joueur joueur, int newX, int newY) {
        int currentX = joueur.getX();
        int currentY = joueur.getY();
        boolean estAdjacenteOuMemeCase = (newX == currentX && newY == currentY) ||
                (Math.abs(newX - currentX) == 1 && newY == currentY) ||
                (Math.abs(newY - currentY) == 1 && newX == currentX);
        boolean caseInondee = grille.getTuile(newX, newY).isInondee();
        return estAdjacenteOuMemeCase && caseInondee;
    }

    private void mettreAJourVue() {
        if (gameOver) return;

        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                Tuile tuile = grille.getTuile(i, j);
                JButton button = view.getButton(i, j);
                
                // Set background color based on tile state
                switch (tuile.getEtat()) {
                    case NORMALE:
                        button.setBackground(Color.GREEN);
                        break;
                    case INONDEE:
                        button.setBackground(Color.BLUE);
                        break;
                    case SUBMERGEE:
                        button.setBackground(Color.DARK_GRAY);
                        break;
                }

                // Build button text
                StringBuilder buttonText = new StringBuilder();
                
                // Check if any players are on this tile
                boolean player1Here = false;
                boolean player2Here = false;
                
                if (joueurs.get(0).getX() == i && joueurs.get(0).getY() == j) {
                    buttonText.append("🚶");
                    player1Here = true;
                }
                if (joueurs.get(1).getX() == i && joueurs.get(1).getY() == j) {
                    buttonText.append("🧍");
                    player2Here = true;
                }

                // Add special tile icon if not submerged
                if (tuile.getEtat() != Tuile.Etat.SUBMERGEE) {
                    switch (tuile.getTypeSpecial()) {
                        case AIR:
                            buttonText.append("💨");
                            break;
                        case EAU:
                            buttonText.append("💧");
                            break;
                        case FEU:
                            buttonText.append("🔥");
                            break;
                        case TERRE:
                            buttonText.append("🌍");
                            break;
                        case HELICOPTERE:
                            buttonText.append("🚁");
                            break;
                    }
                }

                button.setText(buttonText.toString());
            }
        }

        Joueur joueurActuel = joueurs.get(joueurActuelIndex);
        view.setJoueurLabel(joueurActuel.getNom());
        view.setActionsLabel(actionsRestantes);

        // Build inventory strings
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

    private boolean isArtefactCollected(TypeArtefact artefact) {
        for (Joueur joueur : joueurs) {
            if (joueur.getArtefacts().contains(artefact)) {
                return true;
            }
        }
        return false;
    }

    private void distribuerCleAleatoire(Joueur joueur) {
        if (random.nextDouble() < 0.5) {
            // Get list of artefacts not yet collected
            List<TypeCle> clesDisponibles = new ArrayList<>();
            for (TypeCle cle : TypeCle.values()) {
                if (!isArtefactCollected(TypeArtefact.valueOf(cle.name()))) {
                    clesDisponibles.add(cle);
                }
            }
            
            if (!clesDisponibles.isEmpty()) {
                TypeCle cleTrouvee = clesDisponibles.get(random.nextInt(clesDisponibles.size()));
                joueur.addCle(cleTrouvee);
                view.echo(joueur.getNom() + " a trouvé une clé de " + cleTrouvee + " !");
            } else {
                view.echo("Plus de clés disponibles - tous les artefacts ont été collectés !");
            }
        } else {
            view.echo("Pas de clé trouvée cette fois.");
        }
    }

    private void checkDefeatConditions() {
        if (gameOver) return;

        // Check for submerged heliport
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                Tuile tuile = grille.getTuile(i, j);
                if (tuile.getTypeSpecial() == Tuile.TypeTuileSpeciale.HELICOPTERE && 
                    tuile.getEtat() == Tuile.Etat.SUBMERGEE) {
                    gameOver = true;
                    view.echo("Défaite : le héliport a été submergé...");
                    disableGame();
                    return;
                }
            }
        }

        // Check for submerged artefact tiles
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                Tuile tuile = grille.getTuile(i, j);
                if (tuile.getEtat() == Tuile.Etat.SUBMERGEE) {
                    Tuile.TypeTuileSpeciale type = tuile.getTypeSpecial();
                    if (type == Tuile.TypeTuileSpeciale.AIR || 
                        type == Tuile.TypeTuileSpeciale.EAU || 
                        type == Tuile.TypeTuileSpeciale.FEU || 
                        type == Tuile.TypeTuileSpeciale.TERRE) {
                        
                        // Check if any player has this artefact
                        boolean artefactCollected = false;
                        for (Joueur joueur : joueurs) {
                            if (joueur.getArtefacts().contains(TypeArtefact.valueOf(type.name()))) {
                                artefactCollected = true;
                                break;
                            }
                        }
                        
                        if (!artefactCollected) {
                            gameOver = true;
                            view.echo("Défaite : l'artefact " + type + " est devenu inaccessible.");
                            disableGame();
                            return;
                        }
                    }
                }
            }
        }
    }

    private void disableGame() {
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                view.getButton(i, j).setEnabled(false);
            }
        }
        view.getFinDeTourButton().setEnabled(false);
        view.getAssecherButton().setEnabled(false);
    }

    // Update inonderTroisTuiles to check defeat conditions
    public void inonderTroisTuiles() {
        List<Tuile> tuilesDisponibles = new ArrayList<>();
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                if (!grille.getTuile(i, j).isSubmergee()) {
                    tuilesDisponibles.add(grille.getTuile(i, j));
                }
            }
        }

        for (int i = 0; i < 3 && !tuilesDisponibles.isEmpty(); i++) {
            int index = random.nextInt(tuilesDisponibles.size());
            Tuile tuile = tuilesDisponibles.get(index);
            tuile.inonder();
            tuilesDisponibles.remove(index);
        }

        checkDefeatConditions();
    }
}
