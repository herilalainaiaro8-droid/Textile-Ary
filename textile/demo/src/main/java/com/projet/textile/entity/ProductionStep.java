package com.projet.textile.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "production_steps")
public class ProductionStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Enumerated(EnumType.STRING)
    private StepType stepType;

    @Enumerated(EnumType.STRING)
    private StepStatus stepStatus;

    private String responsable;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFinPrevue;
    private LocalDateTime dateFinReelle;
    private Integer quantiteTraitee;
    private String commentaire;

    public ProductionStep() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public StepType getStepType() { return stepType; }
    public void setStepType(StepType stepType) { this.stepType = stepType; }
    public StepStatus getStepStatus() { return stepStatus; }
    public void setStepStatus(StepStatus stepStatus) { this.stepStatus = stepStatus; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFinPrevue() { return dateFinPrevue; }
    public void setDateFinPrevue(LocalDateTime dateFinPrevue) { this.dateFinPrevue = dateFinPrevue; }
    public LocalDateTime getDateFinReelle() { return dateFinReelle; }
    public void setDateFinReelle(LocalDateTime dateFinReelle) { this.dateFinReelle = dateFinReelle; }
    public Integer getQuantiteTraitee() { return quantiteTraitee; }
    public void setQuantiteTraitee(Integer quantiteTraitee) { this.quantiteTraitee = quantiteTraitee; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}