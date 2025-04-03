package controller;

import model.Grille;
import model.Joueur;
import view.GameView;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class GameController {
    private Grille grille;
    private List<Joueur> joueurs;
    private int joueurActuelIndex;
    private GameView view;
    private int actionsRestantes;
    private boolean modeAssechement;

    public GameController(int taille) {
        grille = new Grille(taille);
        joueurs = new ArrayList<>();
        view = new GameView(taille);

        // Création de joueurs
        joueurs.add(new Joueur("Explorateur", 0, 0));
        joueurs.add(new Joueur("Plongeur", taille - 1, taille - 1));

        joueurActuelIndex = 0;
        actionsRestantes = 3;
        modeAssechement = false;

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
                grille.inonderTroisTuiles();
                view.echo("Trois tuiles ont été inondées.");
                passerAuJoueurSuivant();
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
        for (int i = 0; i < grille.getTaille(); i++) {
            for (int j = 0; j < grille.getTaille(); j++) {
                switch (grille.getTuile(i, j).getEtat()) {
                    case NORMALE:
                        view.getButton(i, j).setBackground(Color.GREEN);
                        break;
                    case INONDEE:
                        view.getButton(i, j).setBackground(Color.BLUE);
                        break;
                    case SUBMERGEE:
                        view.getButton(i, j).setBackground(Color.DARK_GRAY);
                        break;
                }
                view.getButton(i, j).setText("");
            }
        }

        for (Joueur joueur : joueurs) {
            view.getButton(joueur.getX(), joueur.getY()).setText("\uD83D\uDEB6");
        }

        view.setJoueurLabel(joueurs.get(joueurActuelIndex).getNom());
        view.setActionsLabel(actionsRestantes);
    }
}
