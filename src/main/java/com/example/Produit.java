package com.example;
import java.util.*;

public class Produit {

    private int id;
    private String nom;
    private double prix;
    private String description;

    public Produit(int id, String nom, double prix, String description) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public double getPrix() {
        return prix;
    }

    public String getDescription() {
        return description;
    }
}