package com.projet.textile.dto.response;

import com.projet.textile.entity.StepStatus;
import com.projet.textile.entity.StepType;

import java.time.LocalDateTime;

public class ProductionStepResponse {
    private Long id;
    private StepType stepType;
    private StepStatus stepStatus;
    private String responsable;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFinPrevue;
    private LocalDateTime dateFinReelle;
    private Integer quantiteTraitee;
    private String commentaire;
    private Long dureePrevueJours;
    private Long dureeReelleJours;
    private Boolean enRetard;
    /** Pieces perdues par rapport a l'etape precedente (ou a la quantite commandee pour la coupe). */
    private Integer ecartQuantite;

    public ProductionStepResponse() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public Long getDureePrevueJours() { return dureePrevueJours; }
    public void setDureePrevueJours(Long dureePrevueJours) { this.dureePrevueJours = dureePrevueJours; }
    public Long getDureeReelleJours() { return dureeReelleJours; }
    public void setDureeReelleJours(Long dureeReelleJours) { this.dureeReelleJours = dureeReelleJours; }
    public Boolean getEnRetard() { return enRetard; }
    public void setEnRetard(Boolean enRetard) { this.enRetard = enRetard; }
    public Integer getEcartQuantite() { return ecartQuantite; }
    public void setEcartQuantite(Integer ecartQuantite) { this.ecartQuantite = ecartQuantite; }
}
