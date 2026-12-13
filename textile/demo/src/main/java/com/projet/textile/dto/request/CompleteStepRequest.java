package com.projet.textile.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CompleteStepRequest {

    @NotNull(message = "La quantité traitée est obligatoire")
    @Min(value = 0, message = "La quantité traitée ne peut pas être négative")
    private Integer quantiteTraitee;

    @NotBlank(message = "Le nom du responsable est obligatoire")
    private String responsable;

    private String commentaire; // Champ optionnel

    public CompleteStepRequest() {}
    public Integer getQuantiteTraitee() { return quantiteTraitee; }
    public void setQuantiteTraitee(Integer quantiteTraitee) { this.quantiteTraitee = quantiteTraitee; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}