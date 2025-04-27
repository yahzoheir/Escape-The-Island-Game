package view;

import model.Joueur;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

public class PlayerView {
    private Joueur joueur;
    private Image[] idleFrames;
    private JLabel label;
    private int currentFrame = 0;
    private Timer idleTimer;

    public PlayerView(Joueur joueur) {
        this.joueur = joueur;
        // Chargement des images du joueur
        try {
            String playerFolder;
            if (joueur.getNom().equals("Explorateur")) {
                playerFolder = "cat";
            } else if (joueur.getNom().equals("Plongeur")) {
                playerFolder = "fox";
            } else if (joueur.getNom().equals("Ingenieur")) {
                playerFolder = "raccoon";
            } else if (joueur.getNom().equals("Pilote")) {
                playerFolder = "bird";
            } else {
                playerFolder = "cat"; // Default
            }

            this.idleFrames = new Image[] {
                    ImageIO.read(new File("resources/player_idle/" + playerFolder + "/idle_1.png")),
                    ImageIO.read(new File("resources/player_idle/" + playerFolder + "/idle_2.png")),
                    ImageIO.read(new File("resources/player_idle/" + playerFolder + "/idle_3.png")),
                    ImageIO.read(new File("resources/player_idle/" + playerFolder + "/idle_4.png")),
            };

            for (int i = 0; i < idleFrames.length; i++) {
                idleFrames[i] = idleFrames[i].getScaledInstance(
                        64,
                        72,
                        Image.SCALE_SMOOTH
                );
            }
        } catch (Exception e) {
            System.err.println("Error loading images: " + e.getMessage());
            e.printStackTrace();
        }

        this.label = new JLabel(new ImageIcon(idleFrames[0]));
        label.setBounds(joueur.getX() * GameView.TILE_SIZE, joueur.getY() * GameView.TILE_SIZE,
                GameView.TILE_SIZE, GameView.TILE_SIZE);
        startIdleAnimation();
    }

    // Méthode d'animation
    private void startIdleAnimation() {
        idleTimer = new Timer(300, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateIdleFrame();
            }
        });
        idleTimer.start();
    }

    // Mise à jour de l'animation
    private void updateIdleFrame() {
        currentFrame = (currentFrame + 1) % idleFrames.length;
        label.setIcon(new ImageIcon(idleFrames[currentFrame]));
    }

    // Legacy : gestion de la position
    public void setPosition(int x, int y) {
        joueur.deplacer(x, y);
        updatePosition();
    }

    // Gestion de la position
    public void updatePosition() {
        label.setBounds(joueur.getX() * GameView.TILE_SIZE, joueur.getY() * GameView.TILE_SIZE,
                GameView.TILE_SIZE, GameView.TILE_SIZE);
    }

    // Getters
    public Joueur getJoueur() {
        return joueur;
    }

    public JLabel getLabel() {
        return label;
    }
}