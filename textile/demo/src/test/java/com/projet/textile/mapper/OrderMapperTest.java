package com.projet.textile.mapper;

import com.projet.textile.dto.response.OrderResponse;
import com.projet.textile.entity.Order;
import com.projet.textile.entity.OrderLine;
import com.projet.textile.entity.OrderStatus;
import com.projet.textile.entity.Product;
import com.projet.textile.entity.ProductionStep;
import com.projet.textile.entity.QualityStatus;
import com.projet.textile.entity.StepStatus;
import com.projet.textile.entity.StepType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Calculs de delais : duree prevue, duree reelle, retard, date previsionnelle, risque de retard. */
class OrderMapperTest {

    private final OrderMapper mapper = new OrderMapper();
    private static final LocalDate TODAY = LocalDate.of(2026, 9, 22);

    private Order order(LocalDate commande, LocalDate prevue, OrderStatus statut) {
        Order o = new Order();
        o.setId(1L);
        o.setDateCommande(commande);
        o.setDatePrevueLivraison(prevue);
        o.setStatut(statut);
        o.setStatusQualite(QualityStatus.EN_ATTENTE);
        OrderLine l = new OrderLine();
        l.setProduct(new Product(1L, "CH", "Chemise", "Coton", 10000.0));
        l.setPrixUnitaire(10000.0);
        l.setQuantite(500);
        l.setQuantiteProduite(0);
        o.setOrderLines(new ArrayList<>(List.of(l)));
        List<ProductionStep> steps = new ArrayList<>();
        for (StepType t : StepType.values()) {
            ProductionStep s = new ProductionStep();
            s.setOrder(o);
            s.setStepType(t);
            s.setStepStatus(StepStatus.BLOQUEE);
            s.setQuantiteTraitee(0);
            steps.add(s);
        }
        o.setSteps(steps);
        return o;
    }

    @Test
    void exempleDuCahierDesCharges_prevue20Septembre_actuelle22Septembre_retard2Jours() {
        Order o = order(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 20), OrderStatus.EN_PRODUCTION);
        OrderResponse r = this.mapper.toResponse(o, TODAY);
        assertTrue(r.getEnRetard());
        assertEquals(2L, r.getRetardJours());
        assertEquals(19L, r.getDureePrevueJours());
        assertEquals(21L, r.getDureeReelleJours());
        assertFalse(r.getRisqueRetard()); // deja en retard : ce n'est plus un "risque"
    }

    @Test
    void pasDeRetardLeJourDeLEcheance() {
        Order o = order(LocalDate.of(2026, 9, 1), TODAY, OrderStatus.EN_PRODUCTION);
        OrderResponse r = this.mapper.toResponse(o, TODAY);
        assertFalse(r.getEnRetard());
        assertEquals(0L, r.getRetardJours());
    }

    @Test
    void laDatePrevisionnelleAjouteLesDureesStandardDesEtapesRestantes() {
        // commande tout juste creee : coupe 2 + couture 4 + finition 2 + controle 1 = 9 jours
        Order o = order(TODAY, TODAY.plusDays(20), OrderStatus.CREEE);
        o.getSteps().get(0).setStepStatus(StepStatus.NON_COMMENCEE);
        OrderResponse r = this.mapper.toResponse(o, TODAY);
        assertEquals(TODAY.plusDays(9), r.getDateLivraisonPrevisionnelle());
        assertFalse(r.getRisqueRetard());
    }

    @Test
    void commandeSusceptibleDEtreLivreeEnRetardEstDetecteeAvantLEcheance() {
        Order o = order(TODAY, TODAY.plusDays(3), OrderStatus.CREEE); // il faut 9 jours, il en reste 3
        o.getSteps().get(0).setStepStatus(StepStatus.NON_COMMENCEE);
        OrderResponse r = this.mapper.toResponse(o, TODAY);
        assertFalse(r.getEnRetard());
        assertTrue(r.getRisqueRetard());
        assertEquals(6L, r.getRetardPrevisionnelJours());
    }

    @Test
    void etapeEnCoursPriseEnCompteAvecSaDateDeFinPrevue() {
        Order o = order(TODAY.minusDays(1), TODAY.plusDays(30), OrderStatus.EN_PRODUCTION);
        ProductionStep coupe = o.getSteps().get(0);
        coupe.setStepStatus(StepStatus.EN_COURS);
        coupe.setDateDebut(TODAY.atStartOfDay());
        coupe.setDateFinPrevue(TODAY.plusDays(2).atStartOfDay());
        // coupe finit J+2, puis couture 4 + finition 2 + controle 1 => J+9
        assertEquals(TODAY.plusDays(9), this.mapper.toResponse(o, TODAY).getDateLivraisonPrevisionnelle());
    }

    @Test
    void etapesTermineesNeComptentPlusDansLaPrevision() {
        Order o = order(TODAY.minusDays(5), TODAY.plusDays(30), OrderStatus.EN_PRODUCTION);
        o.getSteps().get(0).setStepStatus(StepStatus.TERMINEE);
        o.getSteps().get(1).setStepStatus(StepStatus.TERMINEE);
        o.getSteps().get(2).setStepStatus(StepStatus.EN_COURS);
        o.getSteps().get(2).setDateFinPrevue(LocalDateTime.of(2026, 9, 22, 0, 0).plusDays(1));
        // finition en cours jusqu'a J+1, puis controle 1 jour => J+2
        assertEquals(TODAY.plusDays(2), this.mapper.toResponse(o, TODAY).getDateLivraisonPrevisionnelle());
    }

    @Test
    void commandeLivreeEnRetardConserveLeRetardConstate() {
        Order o = order(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 20), OrderStatus.LIVREE);
        o.setDateLivraisonReelle(LocalDate.of(2026, 9, 23));
        OrderResponse r = this.mapper.toResponse(o, TODAY.plusDays(30));
        assertFalse(r.getEnRetard());
        assertEquals(3L, r.getRetardJours());
        assertEquals(22L, r.getDureeReelleJours());
        assertEquals(LocalDate.of(2026, 9, 23), r.getDateLivraisonPrevisionnelle());
    }

    @Test
    void nonConformiteGenereUneAlerteEtUnePrevisionDeReprise() {
        Order o = order(TODAY.minusDays(8), TODAY.plusDays(10), OrderStatus.CONTROLE_QUALITE);
        o.getSteps().forEach(s -> s.setStepStatus(StepStatus.TERMINEE));
        o.setStatusQualite(QualityStatus.NON_CONFORME);
        o.setRemarquesQualite("Taches");
        OrderResponse r = this.mapper.toResponse(o, TODAY);
        assertTrue(r.getAlertes().stream().anyMatch(a -> a.contains("NON CONFORME") && a.contains("Taches")));
        assertEquals(TODAY.plusDays(3), r.getDateLivraisonPrevisionnelle()); // finition 2 + controle 1
    }

    @Test
    void lePrixFigeALaCommandeEstUtiliseMemeSiLeCatalogueChange() {
        Order o = order(TODAY, TODAY.plusDays(10), OrderStatus.CREEE);
        o.getOrderLines().get(0).getProduct().setPrixUnitaire(99999.0);
        OrderResponse r = this.mapper.toResponse(o, TODAY);
        assertEquals(10000.0, r.getLignes().get(0).getPrixUnitaire());
        assertEquals(5_000_000.0, r.getMontantTotal());
    }
}
