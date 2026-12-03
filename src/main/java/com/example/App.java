package com.example;

import java.io.*;
import java.util.List;
import java.sql.*;
import java.nio.file.Files;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

public class App {

    // Connexion a la base de donnees
    public static Connection connecter()
            throws ClassNotFoundException, SQLException {

        Class.forName("org.sqlite.JDBC");

        Connection con = DriverManager.getConnection(
                "jdbc:sqlite:produits.db");

        return con;
    }

    // Creation de la table produit
    public static void creerTable(Connection con)
            throws SQLException {

        Statement stmt = con.createStatement();

        String requete = "CREATE TABLE IF NOT EXISTS produit (" +
                "id INTEGER PRIMARY KEY, " +
                "nom TEXT, " +
                "prix REAL, " +
                "description TEXT)";

        try {
            stmt.executeUpdate(requete);
        } finally {
            stmt.close();
        }
    }

    // Enregistrement des produits
    public static void persisterProduits(Connection con,
            List<Produit> produits) throws SQLException {

        String requete = "INSERT INTO produit " +
                "(id, nom, prix, description) VALUES (?, ?, ?, ?)";

        con.setAutoCommit(false);

        try {
            PreparedStatement stmt = con.prepareStatement(requete);

            try {
                for (Produit p : produits) {

                    stmt.setInt(1, p.getId());
                    stmt.setString(2, p.getNom());
                    stmt.setDouble(3, p.getPrix());
                    stmt.setString(4, p.getDescription());

                    stmt.executeUpdate();
                }
            } finally {
                stmt.close();
            }

            con.commit();

        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(true);
        }
    }

    public static void afficherProduits(Connection con)
            throws SQLException {

        Statement stmt = con.createStatement();

        String requete = "SELECT * FROM produit";

        try {
            ResultSet rs = stmt.executeQuery(requete);

            try {
                while (rs.next()) {
                    System.out.println(rs.getInt("id"));
                    System.out.println(rs.getString("nom"));
                    System.out.println(rs.getDouble("prix"));
                    System.out.println(rs.getString("description"));
                }
            } finally {
                rs.close();
            }

        } finally {
            stmt.close();
        }
    }

    public static void deplacerFichier(File fichier, String dossierDestination)
            throws IOException {

        File destination = new File(dossierDestination, fichier.getName());

        Files.move(fichier.toPath(), destination.toPath());
    }

    // Conversion du JSON en liste de produits
    public static List<Produit> parserJSON(String contenu) {

        Gson gson = new GsonBuilder()
                .setStrictness(Strictness.STRICT)
                .create();

        TypeToken<List<Produit>> type = new TypeToken<List<Produit>>() {
        };

        try {
            List<Produit> produits = gson.fromJson(contenu, type);

            if (produits == null) {
                throw new MalformedFileException(
                        "Liste de produits absente");
            }

            for (Produit p : produits) {
                if (p == null) {
                    throw new MalformedFileException(
                            "Produit null");
                }
            }

            return produits;

        } catch (JsonSyntaxException e) {
            throw new MalformedFileException(
                    "Fichier JSON mal forme");
        }
    }

    // Lecture du contenu du fichier
    public static String lireFichier(File fichier)
            throws IOException {

        String ligne;
        String contenu = "";

        BufferedReader in = new BufferedReader(
                new FileReader(fichier));

        try {
            while ((ligne = in.readLine()) != null) {
                contenu = contenu + ligne + "\n";
            }
        } finally {
            in.close();
        }

        return contenu;
    }

    // Programme principal
    public static void main(String[] args) {

        System.out.println("Programme demarre");

        try {
            Connection con = connecter();

            System.out.println("Connexion reussie");

            try {
                creerTable(con);

                System.out.println("Table produit creee");

                File dossier = new File("input");
                File[] fichiers = dossier.listFiles();

                if (fichiers != null) {

                    for (File fichier : fichiers) {

                        if (fichier.isFile() &&
                                fichier.getName().endsWith(".json")) {

                            try {
                                String contenu = lireFichier(fichier);

                                List<Produit> produits = parserJSON(contenu);

                                persisterProduits(con, produits);
                                deplacerFichier(fichier, "output");

                                for (Produit p : produits) {
                                    System.out.println(
                                            p.getNom() + " enregistre");
                                }

                            } catch (IOException e) {
                                System.out.println(e);

                            } catch (MalformedFileException e) {
                                System.out.println(fichier.getName()
                                        + " : " + e.getMessage());
                                try {
                                    deplacerFichier(fichier, "errors");
                                } catch (IOException ex) {
                                    System.out.println(ex);
                                }

                            } catch (SQLException e) {
                                System.out.println(fichier.getName()
                                        + " : " + e.getMessage());
                            }
                        }
                    }
                }
                System.out.println("Produits dans la base :");
                afficherProduits(con);

            } finally {
                con.close();
            }

        } catch (ClassNotFoundException e) {
            System.out.println(e);

        } catch (SQLException e) {
            System.out.println(e);
        }
    }
}