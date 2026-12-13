package com.projet.textile.dto.response;

public class OrderLineResponse {
    private Long id;
    private String produitNom;
    private String produitReference;
    private Integer quantite;
    private String taille;
    private String couleur;
    private Double prixUnitaire;
    private Integer quantiteProduite;

    public OrderLineResponse() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProduitNom() { return produitNom; }
    public void setProduitNom(String produitNom) { this.produitNom = produitNom; }
    public String getProduitReference() { return produitReference; }
    public void setProduitReference(String produitReference) { this.produitReference = produitReference; }
    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
    public String getTaille() { return taille; }
    public void setTaille(String taille) { this.taille = taille; }
    public String getCouleur() { return couleur; }
    public void setCouleur(String couleur) { this.couleur = couleur; }
    public Double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(Double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public Integer getQuantiteProduite() { return quantiteProduite; }
    public void setQuantiteProduite(Integer quantiteProduite) { this.quantiteProduite = quantiteProduite; }
}
