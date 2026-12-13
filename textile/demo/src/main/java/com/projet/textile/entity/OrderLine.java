package com.projet.textile.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "order_lines")
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantite;
    private String taille;
    private String couleur;

    /** Prix fige a la creation de la commande (ne change pas si le prix catalogue evolue). */
    private Double prixUnitaire;

    /** Quantite finie et attribuee a cette ligne (renseignee a la fin de la finition). */
    private Integer quantiteProduite = 0;

    public OrderLine() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
    public String getTaille() { return taille; }
    public void setTaille(String taille) { this.taille = taille; }
    public Double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(Double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public Integer getQuantiteProduite() { return quantiteProduite; }
    public void setQuantiteProduite(Integer quantiteProduite) { this.quantiteProduite = quantiteProduite; }
    public String getCouleur() { return couleur; }
    public void setCouleur(String couleur) { this.couleur = couleur; }
}