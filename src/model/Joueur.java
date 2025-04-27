package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Joueur {
    private String nom;
    private int x, y;
    private List<TypeCle> cles;
    private List<TypeArtefact> artefacts;
    boolean hasUsedSpecialActionThisTurn = false;

    public Joueur(String nom, int x, int y) {
        this.nom = nom;
        this.x = x;
        this.y = y;
        this.cles = new ArrayList<>();
        this.artefacts = new ArrayList<>();
    }

    // Getters
    public String getNom() { return nom; }
    public int getX() { return x; }
    public int getY() { return y; }
    public List<TypeCle> getCles() { return cles; }
    public List<TypeArtefact> getArtefacts() { return artefacts; }
    public Map<TypeCle, Integer> getKeyCounts() {
        Map<TypeCle, Integer> counts = new HashMap<>();
        for (TypeCle cle : cles) {
            counts.put(cle, counts.getOrDefault(cle, 0) + 1);
        }
        return counts;
    }

    // Ajout de clé
    public void addCle(TypeCle cle) {
        cles.add(cle);
    }

    // Ajout d'artefact
    public void addArtefact(TypeArtefact artefact) {
        artefacts.add(artefact);
    }

    // Déplacement logique
    public void deplacer(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    // Pour l'affichage de l'icône dans l'UI
    public String getIconFolder() {
        return "cat"; // Default folder
    }

    // Récupération du type
    public String getTypeName() {
        return this.getClass().getSimpleName();
    }

    // Gestion des actions spéciales
    public boolean hasSpecialAction() {
        return true;
    }

    public boolean hasUsedSpecialActionThisTurn() {
        return hasUsedSpecialActionThisTurn;
    }

    public void setHasUsedSpecialActionThisTurn(boolean hasUsed) {
        this.hasUsedSpecialActionThisTurn = hasUsed;
    }

    // Legacy : gestion des clés
    public boolean hasKey(TypeCle cle) {
        return cles.contains(cle);
    }

    // Gestion de l'échange de clé
    public boolean giveKeyTo(Joueur otherPlayer, TypeCle cle) {
        if (cles.contains(cle)) {
            cles.remove(cle);
            otherPlayer.addCle(cle);
            return true;
        }
        return false;
    }
}