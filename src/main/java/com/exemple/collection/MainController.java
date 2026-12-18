package com.exemple.collection;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.Optional;

public class MainController {
    @FXML private ListView<Jeu> gameListView;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> genreFilter;
    @FXML private ComboBox<String> platformFilter;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private ToggleButton sortOrderButton;
    @FXML private TextField titleDetail, studioDetail, platformDetail, yearDetail, genreDetail;
    @FXML private Spinner<Integer> noteDetail;
    @FXML private Label statsLabel;
    @FXML private ImageView gameImageView;
    @FXML private BorderPane rootPane;
    @FXML private VBox detailsBox;
    @FXML private ToggleButton themeToggleButton;

    private final GestionnaireCollection gestionnaire = new GestionnaireCollection();
    private String currentImagePath;

    @FXML
    public void initialize() {
        // Chargement de quelques jeux
        chargerJeuxParDefaut();

        gameListView.setItems(gestionnaire.getListeTriee());

        // CellFactory personnalisée pour afficher l'image et le texte
        gameListView.setCellFactory(param -> new ListCell<>() {
            private final ImageView imageView = new ImageView();
            private final Label label = new Label();
            private final HBox layout = new HBox(10, imageView, label);

            {
                imageView.setFitHeight(40);
                imageView.setFitWidth(40);
                imageView.setPreserveRatio(true);
                layout.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(Jeu jeu, boolean empty) {
                super.updateItem(jeu, empty);
                if (empty || jeu == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    label.setText(jeu.getTitre() + " (" + jeu.getPlateforme() + ")");
                    if (jeu.getImagePath() != null && !jeu.getImagePath().isEmpty()) {
                        Image img = new Image(jeu.getImagePath(), 40, 40, true, true, true);
                        imageView.setImage(img);
                    } else {
                        imageView.setImage(null);
                    }
                    setGraphic(layout);
                }
            }
        });

        gameListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> afficherDetails(newVal));
        
        // Configuration des filtres
        genreFilter.getItems().addAll("Tous les genres", "Action", "Aventure", "RPG", "FPS", "Simulation", "Plateforme", "Metroidvania");
        genreFilter.setValue("Tous les genres");
        platformFilter.getItems().addAll("Toutes les plateformes", "PC", "PS5", "Xbox", "Switch", "PSP", "PS4");
        platformFilter.setValue("Toutes les plateformes");

        searchField.textProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());
        genreFilter.valueProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());
        platformFilter.valueProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());

        // Tri
        sortComboBox.getItems().addAll("Titre", "Année");
        sortComboBox.setValue("Titre");
        sortComboBox.valueProperty().addListener((obs, oldVal, newVal) -> appliquerTri());
        sortOrderButton.selectedProperty().addListener((obs, oldVal, newVal) -> {
            sortOrderButton.setText(newVal ? "Décroissant" : "Croissant");
            appliquerTri();
        });

        mettreAJourStats();
    }

    private void afficherDetails(Jeu jeu) {
        if (jeu != null) {
            titleDetail.setText(jeu.getTitre());
            studioDetail.setText(jeu.getStudio());
            platformDetail.setText(jeu.getPlateforme());
            yearDetail.setText(String.valueOf(jeu.getAnnee()));
            genreDetail.setText(jeu.getGenre());
            noteDetail.getValueFactory().setValue(jeu.getNote());
            currentImagePath = jeu.getImagePath();
            chargerImage(currentImagePath);
        } else {
            viderDetails();
        }
    }

    private void chargerImage(String path) {
        if (path != null && !path.isEmpty()) {
            try {
                // On utilise le chargement asynchrone mais on vérifie l'exception
                Image img = new Image(path, true);
                img.exceptionProperty().addListener((obs, oldEx, newEx) -> {
                    if (newEx != null) {
                        System.err.println("Erreur chargement image: " + path);
                        gameImageView.setImage(null);
                    }
                });
                gameImageView.setImage(img);
            } catch (Exception e) {
                gameImageView.setImage(null);
            }
        } else {
            gameImageView.setImage(null);
        }
    }

    private void viderDetails() {
        titleDetail.clear();
        studioDetail.clear();
        platformDetail.clear();
        yearDetail.clear();
        genreDetail.clear();
        noteDetail.getValueFactory().setValue(0);
        gameImageView.setImage(null);
        currentImagePath = null;
    }

    @FXML
    private void handleChoisirImage() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une image");
        fc.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File selectedFile = fc.showOpenDialog(null);
        if (selectedFile != null) {
            currentImagePath = selectedFile.toURI().toString();
            chargerImage(currentImagePath);
        }
    }


    @FXML
    private void handleAjouter() {
        try {
            Jeu nouveau = new Jeu(
                titleDetail.getText(),
                studioDetail.getText(),
                platformDetail.getText(),
                Integer.parseInt(yearDetail.getText()),
                genreDetail.getText(),
                noteDetail.getValue(),
                currentImagePath
            );
            gestionnaire.ajouter(nouveau);
            mettreAJourStats();
        } catch (NumberFormatException e) {
            alerteErreur("Année invalide");
        }
    }

    @FXML
    private void handleModifier() {
        Jeu selectionne = gameListView.getSelectionModel().getSelectedItem();
        if (selectionne != null) {
            try {
                selectionne.setTitre(titleDetail.getText());
                selectionne.setStudio(studioDetail.getText());
                selectionne.setPlateforme(platformDetail.getText());
                selectionne.setAnnee(Integer.parseInt(yearDetail.getText()));
                selectionne.setGenre(genreDetail.getText());
                selectionne.setNote(noteDetail.getValue());
                selectionne.setImagePath(currentImagePath);
                gameListView.refresh();
                mettreAJourStats();
            } catch (NumberFormatException e) {
                alerteErreur("Année invalide");
            }
        }
    }

    @FXML
    private void handleSupprimer() {
        Jeu selectionne = gameListView.getSelectionModel().getSelectedItem();
        if (selectionne != null) {
            gestionnaire.supprimer(selectionne);
            mettreAJourStats();
        }
    }

    private void appliquerTri() {
        gestionnaire.trier(sortComboBox.getValue(), !sortOrderButton.isSelected());
    }

    private void appliquerFiltres() {
        gestionnaire.filtrer(searchField.getText(), genreFilter.getValue(), platformFilter.getValue());
        mettreAJourStats();
    }

    private void mettreAJourStats() {
        int total = gestionnaire.getListeTriee().size();
        statsLabel.setText("Total : " + total + " jeux");
    }

    @FXML
    private void handleImporter() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        File f = fc.showOpenDialog(null);
        if (f != null) {
            try {
                gestionnaire.importer(f);
                mettreAJourStats();
            } catch (Exception e) {
                alerteErreur("Erreur lors de l'import : " + e.getMessage());
            }
        }
    }


    @FXML
    private void handleExporter() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        fc.setInitialFileName("ma_collection.json");
        File f = fc.showSaveDialog(null);
        if (f != null) {
            try {
                gestionnaire.exporter(f);
            } catch (Exception e) {
                alerteErreur("Erreur lors de l'export : " + e.getMessage());
            }
        }
    }

    @FXML private void handleQuitter() { System.exit(0); }

    @FXML
    private void handleToggleTheme() {
        if (themeToggleButton.isSelected()) {
            rootPane.getStyleClass().add("dark-theme");
            detailsBox.setStyle("-fx-background-color: #2b2b2b;");
            themeToggleButton.setText("Thème Clair");
        } else {
            rootPane.getStyleClass().remove("dark-theme");
            detailsBox.setStyle("-fx-background-color: #f4f4f4;");
            themeToggleButton.setText("Thème Sombre");
        }
    }

    private void chargerJeuxParDefaut() {
        gestionnaire.ajouter(new Jeu("Counter-Strike 2", "Valve", "PC", 2023, "FPS", 18, "https://cdn.cloudflare.steamstatic.com/steam/apps/730/header.jpg"));
        gestionnaire.ajouter(new Jeu("Grand Theft Auto V", "Rockstar North", "PC/PS5/Xbox", 2013, "Action-Aventure", 19, "https://media-rockstargames-com.akamaized.net/rockstargames-newsite/img/global/games/fob/640/V.jpg"));
        gestionnaire.ajouter(new Jeu("Red Dead Redemption", "Rockstar San Diego", "PS4/Switch", 2010, "Action-Aventure", 20, "https://media-rockstargames-com.akamaized.net/rockstargames-newsite/img/global/games/fob/640/reddeadredemption.jpg"));
        gestionnaire.ajouter(new Jeu("Clair Obscur: Expedition 33", "Sandfall Interactive", "PC/PS5/Xbox", 2025, "RPG", 19, "https://cdn.cloudflare.steamstatic.com/steam/apps/1903340/header.jpg"));
        gestionnaire.ajouter(new Jeu("Cyberpunk 2077", "CD Projekt Red", "PC/PS5/Xbox", 2020, "RPG", 18, "https://cdn.cloudflare.steamstatic.com/steam/apps/1091500/header.jpg"));
        gestionnaire.ajouter(new Jeu("The Legend of Zelda: BOTW", "Nintendo", "Switch", 2017, "Aventure", 20, "https://assets.nintendo.com/image/upload/ar_16:9,c_lpad,w_1200,f_auto,q_auto/v1/ncom/en_US/games/switch/t/the-legend-of-zelda-breath-of-the-wild-switch/hero"));
        gestionnaire.ajouter(new Jeu("Elden Ring", "FromSoftware", "PC/PS5/Xbox", 2022, "Action-RPG", 19, "https://cdn.cloudflare.steamstatic.com/steam/apps/1245620/header.jpg"));
        gestionnaire.ajouter(new Jeu("Red Dead Redemption 2", "Rockstar Games", "PC/PS4/Xbox", 2018, "Action-Aventure", 20, "https://media-rockstargames-com.akamaized.net/rockstargames-newsite/img/global/games/fob/640/reddeadredemption2.jpg"));
        
        gestionnaire.ajouter(new Jeu("GTA: Vice City Stories", "Rockstar Leeds", "PSP/PS2", 2006, "Action", 16, "https://media-rockstargames-com.akamaized.net/rockstargames-newsite/img/global/games/fob/640/vicecitystories.jpg"));
        gestionnaire.ajouter(new Jeu("GTA: Liberty City Stories", "Rockstar Leeds", "PSP/PS2", 2005, "Action", 16, "https://media-rockstargames-com.akamaized.net/rockstargames-newsite/img/global/games/fob/640/libertycitystories.jpg"));
        gestionnaire.ajouter(new Jeu("Hollow Knight", "Team Cherry", "PC/Switch", 2017, "Metroidvania", 19, "https://cdn.cloudflare.steamstatic.com/steam/apps/367520/header.jpg"));
        gestionnaire.ajouter(new Jeu("Stardew Valley", "ConcernedApe", "PC/Switch", 2016, "Simulation", 18, "https://cdn.cloudflare.steamstatic.com/steam/apps/413150/header.jpg"));
        gestionnaire.ajouter(new Jeu("Celeste", "Extremely OK Games", "PC/Switch", 2018, "Plateforme", 19, "https://cdn.cloudflare.steamstatic.com/steam/apps/504230/header.jpg"));
    }

    private void alerteErreur(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }
}
