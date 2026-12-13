package com.projet.textile.dto.request;

import com.projet.textile.entity.OrderPriority;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Modification d'une commande non livree : nouvelle date de livraison prevue et/ou priorite. */
public class UpdateOrderRequest {

    @NotNull(message = "La date de livraison prévue est obligatoire")
    @FutureOrPresent(message = "La date de livraison prévue ne peut pas être dans le passé")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate datePrevueLivraison;

    @NotNull(message = "La priorité est obligatoire")
    private OrderPriority priorite;

    public UpdateOrderRequest() {}
    public LocalDate getDatePrevueLivraison() { return datePrevueLivraison; }
    public void setDatePrevueLivraison(LocalDate datePrevueLivraison) { this.datePrevueLivraison = datePrevueLivraison; }
    public OrderPriority getPriorite() { return priorite; }
    public void setPriorite(OrderPriority priorite) { this.priorite = priorite; }
}
