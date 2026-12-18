package com.exemple.collection;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GestionnaireCollection {
    private final ObservableList<Jeu> listeJeux = FXCollections.observableArrayList();
    private final FilteredList<Jeu> listeFiltree = new FilteredList<>(listeJeux, p -> true);
    private final SortedList<Jeu> listeTriee = new SortedList<>(listeFiltree);
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();


    public void ajouter(Jeu jeu) {
        listeJeux.add(jeu);
    }

    public void supprimer(Jeu jeu) {
        listeJeux.remove(jeu);
    }

    public ObservableList<Jeu> getListeTriee() {
        return listeTriee;
    }

    // Filtrage multi-critères
    public void filtrer(String texte, String genre, String plateforme) {
        listeFiltree.setPredicate(jeu -> {
            boolean matchTitre = (texte == null || texte.isEmpty() || 
                                 jeu.getTitre().toLowerCase().contains(texte.toLowerCase()));
            
            boolean matchGenre = (genre == null || genre.equals("Tous les genres") || 
                                 jeu.getGenre().toLowerCase().contains(genre.toLowerCase()));
            
            boolean matchPlateforme = (plateforme == null || plateforme.equals("Toutes les plateformes") || 
                                       jeu.getPlateforme().toLowerCase().contains(plateforme.toLowerCase()));

            return matchTitre && matchGenre && matchPlateforme;
        });
    }

    // Tri par titre ou année
    public void trier(String critere, boolean croissant) {
        if (critere == null) return;
        
        Comparator<Jeu> comparator;
        if (critere.equals("Année")) {
            comparator = Comparator.comparingInt(Jeu::getAnnee);
        } else {
            comparator = Comparator.comparing(jeu -> jeu.getTitre() != null ? jeu.getTitre() : "", String.CASE_INSENSITIVE_ORDER);
        }
        
        if (!croissant) {
            comparator = comparator.reversed();
        }
        listeTriee.setComparator(comparator);
    }


    // exportation en JSON
    public void exporter(File fichier) throws IOException {
        String json = gson.toJson(new ArrayList<>(listeJeux));
        Files.writeString(fichier.toPath(), json, StandardCharsets.UTF_8);
    }


    // importation depuis JSON
    public void importer(File fichier) throws IOException {
        String json = Files.readString(fichier.toPath(), StandardCharsets.UTF_8);
        Type listType = new TypeToken<ArrayList<Jeu>>(){}.getType();
        List<Jeu> importes = gson.fromJson(json, listType);
        if (importes != null) {
            listeJeux.setAll(importes);
        }
    }
}
