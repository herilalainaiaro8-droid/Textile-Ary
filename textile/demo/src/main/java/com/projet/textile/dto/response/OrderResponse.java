package com.projet.textile.dto.response;

import com.projet.textile.entity.OrderPriority;
import com.projet.textile.entity.OrderStatus;
import com.projet.textile.entity.QualityStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderResponse {
    private Long id;
    private String numeroCommande;
    private String clientNom;
    private LocalDate dateCommande;
    private LocalDate datePrevueLivraison;
    private OrderPriority priorite;
    private OrderStatus statut;
    private QualityStatus statusQualite;
    private List<ProductionStepResponse> steps;
    private List<OrderLineResponse> lignes;
    private Boolean enRetard;
    private Long retardJours;
    private Boolean risqueRetard;
    private Integer quantiteTotaleCommandee;
    private Integer quantiteProduite;
    private Double montantTotal;
    private LocalDate dateLivraisonReelle;
    private LocalDate dateLivraisonPrevisionnelle;
    private Long retardPrevisionnelJours;
    private Long dureePrevueJours;
    private Long dureeReelleJours;
    private String remarquesQualite;
    private List<String> alertes = new ArrayList<>();

    public OrderResponse() {}
    public List<OrderLineResponse> getLignes() { return lignes; }
    public void setLignes(List<OrderLineResponse> lignes) { this.lignes = lignes; }
    public Boolean getRisqueRetard() { return risqueRetard; }
    public void setRisqueRetard(Boolean risqueRetard) { this.risqueRetard = risqueRetard; }
    public Integer getQuantiteTotaleCommandee() { return quantiteTotaleCommandee; }
    public void setQuantiteTotaleCommandee(Integer quantiteTotaleCommandee) { this.quantiteTotaleCommandee = quantiteTotaleCommandee; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumeroCommande() { return numeroCommande; }
    public void setNumeroCommande(String numeroCommande) { this.numeroCommande = numeroCommande; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }
    public LocalDate getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDate dateCommande) { this.dateCommande = dateCommande; }
    public LocalDate getDatePrevueLivraison() { return datePrevueLivraison; }
    public void setDatePrevueLivraison(LocalDate datePrevueLivraison) { this.datePrevueLivraison = datePrevueLivraison; }
    public OrderPriority getPriorite() { return priorite; }
    public void setPriorite(OrderPriority priorite) { this.priorite = priorite; }
    public OrderStatus getStatut() { return statut; }
    public void setStatut(OrderStatus statut) { this.statut = statut; }
    public QualityStatus getStatusQualite() { return statusQualite; }
    public void setStatusQualite(QualityStatus statusQualite) { this.statusQualite = statusQualite; }
    public List<ProductionStepResponse> getSteps() { return steps; }
    public void setSteps(List<ProductionStepResponse> steps) { this.steps = steps; }
    public Boolean getEnRetard() { return enRetard; }
    public void setEnRetard(Boolean enRetard) { this.enRetard = enRetard; }
    public Long getRetardJours() { return retardJours; }
    public void setRetardJours(Long retardJours) { this.retardJours = retardJours; }
    public Integer getQuantiteProduite() { return quantiteProduite; }
    public void setQuantiteProduite(Integer quantiteProduite) { this.quantiteProduite = quantiteProduite; }
    public Double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(Double montantTotal) { this.montantTotal = montantTotal; }
    public LocalDate getDateLivraisonReelle() { return dateLivraisonReelle; }
    public void setDateLivraisonReelle(LocalDate dateLivraisonReelle) { this.dateLivraisonReelle = dateLivraisonReelle; }
    public LocalDate getDateLivraisonPrevisionnelle() { return dateLivraisonPrevisionnelle; }
    public void setDateLivraisonPrevisionnelle(LocalDate dateLivraisonPrevisionnelle) { this.dateLivraisonPrevisionnelle = dateLivraisonPrevisionnelle; }
    public Long getRetardPrevisionnelJours() { return retardPrevisionnelJours; }
    public void setRetardPrevisionnelJours(Long retardPrevisionnelJours) { this.retardPrevisionnelJours = retardPrevisionnelJours; }
    public Long getDureePrevueJours() { return dureePrevueJours; }
    public void setDureePrevueJours(Long dureePrevueJours) { this.dureePrevueJours = dureePrevueJours; }
    public Long getDureeReelleJours() { return dureeReelleJours; }
    public void setDureeReelleJours(Long dureeReelleJours) { this.dureeReelleJours = dureeReelleJours; }
    public String getRemarquesQualite() { return remarquesQualite; }
    public void setRemarquesQualite(String remarquesQualite) { this.remarquesQualite = remarquesQualite; }
    public List<String> getAlertes() { return alertes; }
    public void setAlertes(List<String> alertes) { this.alertes = alertes; }
}
