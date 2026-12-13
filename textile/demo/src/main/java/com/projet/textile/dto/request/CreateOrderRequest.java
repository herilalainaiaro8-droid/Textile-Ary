package com.projet.textile.dto.request;

import com.projet.textile.entity.OrderPriority;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

public class CreateOrderRequest {

    @NotNull(message = "L'ID du client est obligatoire")
    private Long clientId;

    @NotNull(message = "La date de livraison prévue est obligatoire")
    @FutureOrPresent(message = "La date de livraison prévue ne peut pas être dans le passé")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) // le <input type="date"> envoie toujours yyyy-MM-dd
    private LocalDate datePrevueLivraison;

    @NotNull(message = "La priorité est obligatoire")
    private OrderPriority priorite;

    @NotEmpty(message = "La commande doit contenir au moins une ligne")
    // @Valid sur l'argument de type : declenche la validation de chaque OrderLineRequest de la liste
    private List<@Valid OrderLineRequest> lines;

    public CreateOrderRequest() {}
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public LocalDate getDatePrevueLivraison() { return datePrevueLivraison; }
    public void setDatePrevueLivraison(LocalDate datePrevueLivraison) { this.datePrevueLivraison = datePrevueLivraison; }
    public OrderPriority getPriorite() { return priorite; }
    public void setPriorite(OrderPriority priorite) { this.priorite = priorite; }
    public List<OrderLineRequest> getLines() { return lines; }
    public void setLines(List<OrderLineRequest> lines) { this.lines = lines; }
}