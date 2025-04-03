package view;

import javax.swing.*;
import java.awt.*;

public class GameView extends JFrame {
    private JPanel gridPanel;
    private JButton[][] buttons;
    private JButton finDeTourButton;
    private JButton assecherButton;
    private JLabel joueurLabel;
    private JLabel actionsLabel;
    private JLabel infoLabel; // Nouveau label pour afficher des messages
    private int taille;

    public GameView(int taille) {
        this.taille = taille;
        setTitle("L'Île Interdite");
        setSize(600, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        gridPanel = new JPanel(new GridLayout(taille, taille));
        buttons = new JButton[taille][taille];

        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                buttons[i][j] = new JButton();
                gridPanel.add(buttons[i][j]);
            }
        }
        add(gridPanel, BorderLayout.CENTER);

        // Ajout du panneau d'informations
        JPanel infoPanel = new JPanel(new GridLayout(5, 1));
        joueurLabel = new JLabel("Joueur : ", SwingConstants.CENTER);
        actionsLabel = new JLabel("Actions restantes : 3", SwingConstants.CENTER);
        infoLabel = new JLabel("Bienvenue sur L'Île Interdite !", SwingConstants.CENTER);
        finDeTourButton = new JButton("Fin de Tour");
        assecherButton = new JButton("Assécher");

        infoPanel.add(infoLabel);
        infoPanel.add(joueurLabel);
        infoPanel.add(actionsLabel);
        infoPanel.add(finDeTourButton);
        infoPanel.add(assecherButton);
        add(infoPanel, BorderLayout.SOUTH);
    }

    public JButton getButton(int x, int y) {
        return buttons[x][y];
    }

    public JButton getFinDeTourButton() {
        return finDeTourButton;
    }

    public JButton getAssecherButton() {
        return assecherButton;
    }

    public void setJoueurLabel(String nom) {
        joueurLabel.setText("Joueur : " + nom);
    }

    public void setActionsLabel(int actions) {
        actionsLabel.setText("Actions restantes : " + actions);
    }

    public void echo(String message) {
        infoLabel.setText(message);
    }
}
