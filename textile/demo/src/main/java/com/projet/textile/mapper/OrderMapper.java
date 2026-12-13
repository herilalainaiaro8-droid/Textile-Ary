package com.projet.textile.mapper;

import com.projet.textile.dto.response.OrderLineResponse;
import com.projet.textile.dto.response.OrderResponse;
import com.projet.textile.dto.response.ProductionStepResponse;
import com.projet.textile.entity.Order;
import com.projet.textile.entity.OrderLine;
import com.projet.textile.entity.OrderStatus;
import com.projet.textile.entity.ProductionStep;
import com.projet.textile.entity.QualityStatus;
import com.projet.textile.entity.StepStatus;
import com.projet.textile.entity.StepType;
import com.projet.textile.util.DeliveryForecast;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        return toResponse(order, LocalDate.now());
    }

    /** Variante avec date de reference explicite (utile pour les tests des calculs de delai). */
    public OrderResponse toResponse(Order order, LocalDate today) {
        if (order == null) return null;

        OrderResponse dto = new OrderResponse();
        dto.setId(order.getId());
        dto.setNumeroCommande(order.getNumeroCommande());
        dto.setClientNom(order.getClient() != null ? order.getClient().getNom() : null);
        dto.setDateCommande(order.getDateCommande());
        dto.setDatePrevueLivraison(order.getDatePrevueLivraison());
        dto.setDateLivraisonReelle(order.getDateLivraisonReelle());
        dto.setPriorite(order.getPriorite());
        dto.setStatut(order.getStatut());
        dto.setStatusQualite(order.getStatusQualite());
        dto.setRemarquesQualite(order.getRemarquesQualite());

        int commandee = 0;
        int produite = 0;
        double montant = 0;
        if (order.getOrderLines() != null) {
            List<OrderLineResponse> lignes = new ArrayList<>();
            for (OrderLine line : order.getOrderLines()) {
                OrderLineResponse l = toLineResponse(line);
                lignes.add(l);
                commandee += line.getQuantite() == null ? 0 : line.getQuantite();
                produite += l.getQuantiteProduite() == null ? 0 : l.getQuantiteProduite();
                if (l.getPrixUnitaire() != null && line.getQuantite() != null) {
                    montant += l.getPrixUnitaire() * line.getQuantite();
                }
            }
            dto.setLignes(lignes);
        }
        dto.setQuantiteTotaleCommandee(commandee);
        dto.setQuantiteProduite(produite);
        dto.setMontantTotal(montant);

        if (order.getSteps() != null) {
            List<ProductionStepResponse> steps = new ArrayList<>();
            Integer reference = commandee; // quantite de reference pour mesurer la perte de la 1re etape
            for (ProductionStep step : order.getSteps()) {
                steps.add(toStepResponse(step, reference, today));
                if (step.getStepStatus() == StepStatus.TERMINEE && step.getQuantiteTraitee() != null) {
                    reference = step.getQuantiteTraitee();
                }
            }
            dto.setSteps(steps);
        }

        boolean finale = order.getStatut() == OrderStatus.LIVREE || order.getStatut() == OrderStatus.ANNULEE;
        LocalDate prevue = order.getDatePrevueLivraison();

        // --- Retard constate ---
        boolean isLate = !finale && prevue != null && today.isAfter(prevue);
        dto.setEnRetard(isLate);
        long retard;
        if (isLate) {
            retard = ChronoUnit.DAYS.between(prevue, today);
        } else if (order.getStatut() == OrderStatus.LIVREE && prevue != null && order.getDateLivraisonReelle() != null
                && order.getDateLivraisonReelle().isAfter(prevue)) {
            retard = ChronoUnit.DAYS.between(prevue, order.getDateLivraisonReelle()); // livree avec retard
        } else {
            retard = 0L;
        }
        dto.setRetardJours(retard);

        // --- Durees : prevue (commande -> livraison prevue) et reelle (commande -> livraison ou aujourd'hui) ---
        if (order.getDateCommande() != null && prevue != null) {
            dto.setDureePrevueJours(ChronoUnit.DAYS.between(order.getDateCommande(), prevue));
        }
        if (order.getDateCommande() != null && order.getStatut() != OrderStatus.ANNULEE) {
            LocalDate fin = order.getStatut() == OrderStatus.LIVREE && order.getDateLivraisonReelle() != null
                    ? order.getDateLivraisonReelle() : today;
            dto.setDureeReelleJours(ChronoUnit.DAYS.between(order.getDateCommande(), fin));
        }

        // --- Date previsionnelle et risque de retard ---
        LocalDate forecast = DeliveryForecast.estimate(order, today);
        dto.setDateLivraisonPrevisionnelle(forecast);
        long retardPrev = (forecast != null && prevue != null && forecast.isAfter(prevue))
                ? ChronoUnit.DAYS.between(prevue, forecast) : 0L;
        dto.setRetardPrevisionnelJours(retardPrev);

        boolean stepOverdue = order.getSteps() != null && order.getSteps().stream().anyMatch(step ->
                step.getStepStatus() == StepStatus.EN_COURS
                        && step.getDateFinPrevue() != null
                        && LocalDateTime.now().isAfter(step.getDateFinPrevue()));
        dto.setRisqueRetard(!finale && !isLate && (retardPrev > 0 || stepOverdue));

        dto.setAlertes(buildAlerts(order, commandee));
        return dto;
    }

    /** Incoherences de quantite et alertes qualite, remontees a l'utilisateur. */
    private List<String> buildAlerts(Order order, int commandee) {
        List<String> alertes = new ArrayList<>();
        if (order.getSteps() == null) return alertes;

        Integer previous = commandee;
        String previousName = "commande";
        for (ProductionStep step : order.getSteps()) {
            if (step.getStepType() == StepType.CONTROLE_QUALITE) break; // le controle ne "produit" pas
            if (step.getStepStatus() != StepStatus.TERMINEE || step.getQuantiteTraitee() == null) break;
            int perte = previous - step.getQuantiteTraitee();
            if (perte > 0) {
                alertes.add("Perte de " + perte + " piece(s) a l'etape " + step.getStepType()
                        + " (" + step.getQuantiteTraitee() + " sur " + previous + " attendues, base : " + previousName + ").");
            }
            previous = step.getQuantiteTraitee();
            previousName = step.getStepType().name();
        }

        ProductionStep finition = order.getSteps().stream()
                .filter(s -> s.getStepType() == StepType.FINITION).findFirst().orElse(null);
        if (finition != null && finition.getStepStatus() == StepStatus.TERMINEE && finition.getQuantiteTraitee() != null
                && finition.getQuantiteTraitee() < commandee) {
            alertes.add("Quantite finie (" + finition.getQuantiteTraitee() + ") inferieure a la quantite commandee ("
                    + commandee + ") : il manque " + (commandee - finition.getQuantiteTraitee()) + " piece(s).");
        }
        if (order.getStatusQualite() == QualityStatus.NON_CONFORME) {
            alertes.add("Controle qualite NON CONFORME : livraison bloquee, reprise de production necessaire."
                    + (order.getRemarquesQualite() != null && !order.getRemarquesQualite().isBlank()
                    ? " Remarques : " + order.getRemarquesQualite() : ""));
        }
        return alertes;
    }

    public ProductionStepResponse toStepResponse(ProductionStep step) {
        return toStepResponse(step, null, LocalDate.now());
    }

    public ProductionStepResponse toStepResponse(ProductionStep step, Integer quantiteReference, LocalDate today) {
        if (step == null) return null;

        ProductionStepResponse dto = new ProductionStepResponse();
        dto.setId(step.getId());
        dto.setStepType(step.getStepType());
        dto.setStepStatus(step.getStepStatus());
        dto.setResponsable(step.getResponsable());
        dto.setDateDebut(step.getDateDebut());
        dto.setDateFinPrevue(step.getDateFinPrevue());
        dto.setDateFinReelle(step.getDateFinReelle());
        dto.setQuantiteTraitee(step.getQuantiteTraitee());
        dto.setCommentaire(step.getCommentaire());

        if (step.getDateDebut() != null && step.getDateFinPrevue() != null) {
            dto.setDureePrevueJours(ChronoUnit.DAYS.between(step.getDateDebut(), step.getDateFinPrevue()));
        }
        if (step.getDateDebut() != null && step.getDateFinReelle() != null) {
            dto.setDureeReelleJours(ChronoUnit.DAYS.between(step.getDateDebut(), step.getDateFinReelle()));
        }
        if (step.getStepStatus() == StepStatus.TERMINEE && quantiteReference != null && step.getQuantiteTraitee() != null
                && step.getStepType() != StepType.CONTROLE_QUALITE) {
            dto.setEcartQuantite(Math.max(0, quantiteReference - step.getQuantiteTraitee()));
        }

        boolean enRetard = step.getStepStatus() != StepStatus.TERMINEE
                && step.getStepStatus() != StepStatus.BLOQUEE
                && step.getDateFinPrevue() != null
                && LocalDateTime.now().isAfter(step.getDateFinPrevue());
        dto.setEnRetard(enRetard);

        return dto;
    }

    public OrderLineResponse toLineResponse(OrderLine line) {
        if (line == null) return null;
        OrderLineResponse dto = new OrderLineResponse();
        dto.setId(line.getId());
        dto.setProduitNom(line.getProduct() != null ? line.getProduct().getNom() : null);
        dto.setProduitReference(line.getProduct() != null ? line.getProduct().getReference() : null);
        dto.setQuantite(line.getQuantite());
        dto.setTaille(line.getTaille());
        dto.setCouleur(line.getCouleur());
        // Prix fige a la commande ; repli sur le catalogue pour les anciennes lignes sans prix enregistre.
        Double prix = line.getPrixUnitaire() != null ? line.getPrixUnitaire()
                : (line.getProduct() != null ? line.getProduct().getPrixUnitaire() : null);
        dto.setPrixUnitaire(prix);
        dto.setQuantiteProduite(line.getQuantiteProduite() == null ? 0 : line.getQuantiteProduite());
        return dto;
    }
}
