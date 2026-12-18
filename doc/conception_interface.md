# Conception de l'Interface

## Esquisse de l'interface
L'interface est divisée en trois zones principales au sein d'un `BorderPane` :
1. **Haut (Top)** : Barre de menus pour les fichiers et zone de recherche/tri.
2. **Centre (Center)** : Une `ListView` occupant l'espace majeur pour l'affichage global des jeux.
3. **Droite (Right)** : Un panneau latéral pour la vue détaillée et les actions de modification.

```
+-------------------------------------------------+
| [ Fichier ] [ Rechercher... ] [ Trier par v ]   |
+--------------------------+----------------------+
|                          |   Détails du Jeu     |
|   Liste des Jeux         |   Titre: [________]  |
|   - Jeu 1                |   Studio: [_______]  |
|   - Jeu 2                |   ...                |
|   - ...                  |                      |
|                          |   [Ajouter][Modifier]|
|                          |   [Supprimer]        |
|                          |                      |
|                          |   Stats: 10 jeux     |
+--------------------------+----------------------+
```

## Hiérarchie des composants
- **BorderPane** (Racine)
    - **top**: **VBox**
        - **MenuBar** (Menu Fichier -> Importer, Exporter, Quitter)
        - **HBox** (Champ de recherche, ComboBox de tri, Bouton ordre)
    - **center**: **ListView** (Vue globale)
    - **right**: **VBox** (Vue détaillée)
        - **Label** (Titre de section)
        - **GridPane** (Labels et TextFields pour les propriétés du jeu)
        - **HBox** (Boutons d'action : Ajouter, Modifier, Supprimer)
        - **Separator**
        - **Label** (Statistiques en temps réel)
