package com.projet.textile.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** DTO de creation / mise a jour d'un produit textile. */
public class ProductRequest {

    @NotBlank(message = "La reference est obligatoire")
    private String reference;

    @NotBlank(message = "Le nom du produit est obligatoire")
    private String nom;

    @NotBlank(message = "Le type de tissu est obligatoire")
    private String typeTissu;

    @NotNull(message = "Le prix unitaire est obligatoire")
    @Positive(message = "Le prix unitaire doit etre strictement positif")
    private Double prixUnitaire;

    public ProductRequest() {}
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getTypeTissu() { return typeTissu; }
    public void setTypeTissu(String typeTissu) { this.typeTissu = typeTissu; }
    public Double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(Double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
}
