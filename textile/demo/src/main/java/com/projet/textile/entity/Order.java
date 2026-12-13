package com.projet.textile.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroCommande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    private LocalDate dateCommande;
    private LocalDate datePrevueLivraison;
    private LocalDate dateLivraisonReelle;

    @Enumerated(EnumType.STRING)
    private OrderPriority priorite;

    @Enumerated(EnumType.STRING)
    private OrderStatus statut;

    @Enumerated(EnumType.STRING)
    private QualityStatus statusQualite;

    @Column(length = 500)
    private String remarquesQualite;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> orderLines = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionStep> steps = new ArrayList<>();

    public Order() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumeroCommande() { return numeroCommande; }
    public void setNumeroCommande(String numeroCommande) { this.numeroCommande = numeroCommande; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public LocalDate getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDate dateCommande) { this.dateCommande = dateCommande; }
    public LocalDate getDatePrevueLivraison() { return datePrevueLivraison; }
    public void setDatePrevueLivraison(LocalDate datePrevueLivraison) { this.datePrevueLivraison = datePrevueLivraison; }
    public LocalDate getDateLivraisonReelle() { return dateLivraisonReelle; }
    public void setDateLivraisonReelle(LocalDate dateLivraisonReelle) { this.dateLivraisonReelle = dateLivraisonReelle; }
    public String getRemarquesQualite() { return remarquesQualite; }
    public void setRemarquesQualite(String remarquesQualite) { this.remarquesQualite = remarquesQualite; }
    public OrderPriority getPriorite() { return priorite; }
    public void setPriorite(OrderPriority priorite) { this.priorite = priorite; }
    public OrderStatus getStatut() { return statut; }
    public void setStatut(OrderStatus statut) { this.statut = statut; }
    public QualityStatus getStatusQualite() { return statusQualite; }
    public void setStatusQualite(QualityStatus statusQualite) { this.statusQualite = statusQualite; }
    public List<OrderLine> getOrderLines() { return orderLines; }
    public void setOrderLines(List<OrderLine> orderLines) { this.orderLines = orderLines; }
    public List<ProductionStep> getSteps() { return steps; }
    public void setSteps(List<ProductionStep> steps) { this.steps = steps; }
}