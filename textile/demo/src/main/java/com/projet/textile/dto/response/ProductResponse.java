package com.projet.textile.dto.response;

public class ProductResponse {
    private Long id;
    private String reference;
    private String nom;
    private String typeTissu;
    private Double prixUnitaire;

    public ProductResponse() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getTypeTissu() { return typeTissu; }
    public void setTypeTissu(String typeTissu) { this.typeTissu = typeTissu; }
    public Double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(Double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
}
