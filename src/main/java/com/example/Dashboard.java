package com.example;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.sql.*;
import java.io.File;

public class Dashboard extends Application {

    TableView<Produit> table = new TableView<>();

    Label nbProduits = new Label();
    Label nbSucces = new Label();
    Label nbErreurs = new Label();
    Label message = new Label();

    @Override
    public void start(Stage stage) {

        Label titre = new Label("Integration des produits");
        titre.setStyle("-fx-font-size: 24px;");

        TableColumn<Produit, Integer> colId =
                new TableColumn<>("ID");

        colId.setCellValueFactory(p ->
                new ReadOnlyObjectWrapper<>(p.getValue().getId()));

        TableColumn<Produit, String> colNom =
                new TableColumn<>("Nom");

        colNom.setCellValueFactory(p ->
                new ReadOnlyObjectWrapper<>(p.getValue().getNom()));

        TableColumn<Produit, Double> colPrix =
                new TableColumn<>("Prix");

        colPrix.setCellValueFactory(p ->
                new ReadOnlyObjectWrapper<>(p.getValue().getPrix()));

        TableColumn<Produit, String> colDescription =
                new TableColumn<>("Description");

        colDescription.setCellValueFactory(p ->
                new ReadOnlyObjectWrapper<>(p.getValue().getDescription()));

        table.getColumns().add(colId);
        table.getColumns().add(colNom);
        table.getColumns().add(colPrix);
        table.getColumns().add(colDescription);

        colId.setPrefWidth(60);
        colNom.setPrefWidth(150);
        colPrix.setPrefWidth(100);
        colDescription.setPrefWidth(300);

        HBox statistiques = new HBox(
                30, nbProduits, nbSucces, nbErreurs);

        Button bouton = new Button("Lancer l'integration");

        bouton.setOnAction(e -> {
            App.main(new String[0]);
            actualiser();
        });

        VBox root = new VBox(
                15, titre, statistiques, bouton, table, message);

        root.setPadding(new Insets(20));

        actualiser();

        Scene scene = new Scene(root, 750, 500);

        stage.setTitle("Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    public void actualiser() {

        table.getItems().clear();

        try (Connection con = App.connecter()) {

            App.creerTable(con);

            Statement stmt = con.createStatement();

            ResultSet rs = stmt.executeQuery(
                    "SELECT * FROM produit");

            while (rs.next()) {

                Produit p = new Produit(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getDouble("prix"),
                        rs.getString("description")
                );

                table.getItems().add(p);
            }

            rs.close();
            stmt.close();

            nbProduits.setText("Produits : " +
                    table.getItems().size());

            nbSucces.setText("Succes : " +
                    compterFichiers("output"));

            nbErreurs.setText("Erreurs : " +
                    compterFichiers("errors"));

            message.setText("Donnees actualisees");

        } catch (ClassNotFoundException | SQLException e) {
            message.setText(e.getMessage());
        }
    }

    public int compterFichiers(String dossier) {

        File[] fichiers = new File(dossier).listFiles();

        int compteur = 0;

        if (fichiers != null) {
            for (File f : fichiers) {
                if (f.isFile() && f.getName().endsWith(".json")) {
                    compteur++;
                }
            }
        }

        return compteur;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
