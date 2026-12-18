package com.exemple.collection;

public class Jeu {
    private String titre;
    private String studio;
    private String plateforme;
    private int annee;
    private String genre;
    private int note; // Note sur 20
    private String imagePath;

    public Jeu() {}

    public Jeu(String titre, String studio, String plateforme, int annee, String genre, int note) {
        this(titre, studio, plateforme, annee, genre, note, null);
    }

    public Jeu(String titre, String studio, String plateforme, int annee, String genre, int note, String imagePath) {
        this.titre = titre;
        this.studio = studio;
        this.plateforme = plateforme;
        this.annee = annee;
        this.genre = genre;
        this.note = note;
        this.imagePath = imagePath;
    }

    // Getters et Setters
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getStudio() { return studio; }
    public void setStudio(String studio) { this.studio = studio; }

    public String getPlateforme() { return plateforme; }
    public void setPlateforme(String plateforme) { this.plateforme = plateforme; }

    public int getAnnee() { return annee; }
    public void setAnnee(int annee) { this.annee = annee; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getNote() { return note; }
    public void setNote(int note) { this.note = note; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    @Override
    public String toString() {
        return titre + " (" + plateforme + ")";
    }
}
