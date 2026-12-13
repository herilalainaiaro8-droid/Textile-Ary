package com.projet.textile.dto.request;

import com.projet.textile.entity.QualityStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class QualityControlRequest {

    @NotNull(message = "Le statut du contrôle qualité est obligatoire")
    private QualityStatus status;

    @Size(max = 500, message = "Les remarques ne peuvent pas depasser 500 caracteres")
    private String remarques; // Champ optionnel

    public QualityControlRequest() {}
    public QualityStatus getStatus() { return status; }
    public void setStatus(QualityStatus status) { this.status = status; }
    public String getRemarques() { return remarques; }
    public void setRemarques(String remarques) { this.remarques = remarques; }
}