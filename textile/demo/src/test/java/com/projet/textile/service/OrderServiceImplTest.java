package com.projet.textile.service;

import com.projet.textile.dto.request.CompleteStepRequest;
import com.projet.textile.dto.request.CreateOrderRequest;
import com.projet.textile.dto.request.OrderLineRequest;
import com.projet.textile.dto.request.QualityControlRequest;
import com.projet.textile.dto.request.UpdateOrderRequest;
import com.projet.textile.dto.response.OrderResponse;
import com.projet.textile.entity.Client;
import com.projet.textile.entity.OrderPriority;
import com.projet.textile.entity.OrderStatus;
import com.projet.textile.entity.Product;
import com.projet.textile.entity.QualityStatus;
import com.projet.textile.entity.StepStatus;
import com.projet.textile.entity.StepType;
import com.projet.textile.exception.BusinessException;
import com.projet.textile.exception.InvalidOperationException;
import com.projet.textile.exception.ResourceNotFoundException;
import com.projet.textile.mapper.OrderMapper;
import com.projet.textile.repository.OrderRepository;
import com.projet.textile.service.impl.OrderServiceImpl;
import com.projet.textile.support.FakeRepositories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Regles metier du projet textile : workflow strict, quantites, qualite, livraison, modification. */
class OrderServiceImplTest {

    private OrderService service;
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        this.orderRepository = FakeRepositories.orders();
        this.service = new OrderServiceImpl(
                this.orderRepository,
                FakeRepositories.clients(new Client(null, "Client Test", "c@test.mg", "0341234567", "Tana")),
                FakeRepositories.products(new Product(null, "CH-001", "Chemise", "Coton", 18000.0)),
                new OrderMapper());
    }

    private OrderResponse newOrder(int quantite) {
        CreateOrderRequest r = new CreateOrderRequest();
        r.setClientId(1L);
        r.setDatePrevueLivraison(LocalDate.now().plusDays(20));
        r.setPriorite(OrderPriority.NORMALE);
        OrderLineRequest l = new OrderLineRequest();
        l.setProductId(1L);
        l.setQuantite(quantite);
        l.setTaille("M");
        l.setCouleur("Bleu");
        r.setLines(List.of(l));
        return this.service.createOrder(r);
    }

    private OrderResponse complete(Long id, StepType step, int quantite) {
        CompleteStepRequest r = new CompleteStepRequest();
        r.setQuantiteTraitee(quantite);
        r.setResponsable("Rakoto Jean");
        return this.service.completeStep(id, step, r);
    }

    private QualityControlRequest quality(QualityStatus status, String remarques) {
        QualityControlRequest q = new QualityControlRequest();
        q.setStatus(status);
        q.setRemarques(remarques);
        return q;
    }

    /** Amene une commande de 500 pieces jusqu'au controle qualite (500 -> 480 -> 450 -> 450). */
    private Long orderReadyForQuality() {
        Long id = newOrder(500).getId();
        this.service.startProduction(id);
        complete(id, StepType.COUPE, 500);
        complete(id, StepType.COUTURE, 480);
        complete(id, StepType.FINITION, 450);
        complete(id, StepType.CONTROLE_QUALITE, 450);
        return id;
    }

    @Test
    void creationInitialiseLeWorkflowEtFigeLePrix() {
        OrderResponse o = newOrder(500);
        assertEquals(OrderStatus.CREEE, o.getStatut());
        assertEquals(QualityStatus.EN_ATTENTE, o.getStatusQualite());
        assertNotNull(o.getNumeroCommande());
        assertEquals(List.of(StepStatus.NON_COMMENCEE, StepStatus.BLOQUEE, StepStatus.BLOQUEE, StepStatus.BLOQUEE),
                o.getSteps().stream().map(s -> s.getStepStatus()).toList());
        assertEquals(18000.0, o.getLignes().get(0).getPrixUnitaire());
        assertEquals(0, o.getLignes().get(0).getQuantiteProduite());
        assertEquals(9_000_000.0, o.getMontantTotal());
    }

    @Test
    void clientOuProduitInconnuLeveNotFound() {
        CreateOrderRequest r = new CreateOrderRequest();
        r.setClientId(99L);
        r.setDatePrevueLivraison(LocalDate.now().plusDays(5));
        r.setPriorite(OrderPriority.NORMALE);
        r.setLines(List.of());
        assertThrows(ResourceNotFoundException.class, () -> this.service.createOrder(r));
        assertThrows(ResourceNotFoundException.class, () -> this.service.getOrderById(42L));
    }

    @Test
    void impossibleDeCommencerLaCoutureSiLaCoupeNEstPasTerminee() {
        Long id = newOrder(500).getId();
        this.service.startProduction(id);
        BusinessException ex = assertThrows(BusinessException.class, () -> complete(id, StepType.COUTURE, 100));
        assertTrue(ex.getMessage().contains("COUPE"));
    }

    @Test
    void impossibleDAvancerUneEtapeAvantLeDemarrageDeLaProduction() {
        Long id = newOrder(500).getId();
        assertThrows(InvalidOperationException.class, () -> complete(id, StepType.COUPE, 100));
    }

    @Test
    void impossibleDeProduireDavantQueLaQuantiteCommandee() {
        Long id = newOrder(500).getId();
        this.service.startProduction(id);
        assertThrows(BusinessException.class, () -> complete(id, StepType.COUPE, 501));
    }

    @Test
    void impossibleDeDeclarer500FinisSiSeulement450ontEteTraitesALEtapePrecedente() {
        Long id = newOrder(500).getId();
        this.service.startProduction(id);
        complete(id, StepType.COUPE, 500);
        complete(id, StepType.COUTURE, 450);
        BusinessException ex = assertThrows(BusinessException.class, () -> complete(id, StepType.FINITION, 500));
        assertTrue(ex.getMessage().contains("incoherente"));
        // la transaction metier a echoue : l'etape n'a pas ete modifiee
        assertEquals(StepStatus.EN_COURS, this.service.getProduction(id).get(2).getStepStatus());
    }

    @Test
    void lesPertesEntreEtapesSontSignaleesEtLesLignesRenseignees() {
        Long id = orderReadyForQuality();
        OrderResponse o = this.service.getOrderById(id);
        assertEquals(OrderStatus.CONTROLE_QUALITE, o.getStatut());
        assertEquals(450, o.getQuantiteProduite());
        assertEquals(450, o.getLignes().get(0).getQuantiteProduite());
        assertEquals(20, o.getSteps().get(1).getEcartQuantite());
        assertEquals(30, o.getSteps().get(2).getEcartQuantite());
        assertTrue(o.getAlertes().stream().anyMatch(a -> a.contains("il manque 50")));
    }

    @Test
    void impossibleDeLivrerAvantLeControleQualite() {
        Long id = orderReadyForQuality();
        assertThrows(BusinessException.class, () -> this.service.deliverOrder(id));
    }

    @Test
    void uneCommandeNonConformeNePeutPasEtreLivreeNiRevalideeSansReprise() {
        Long id = orderReadyForQuality();
        OrderResponse o = this.service.applyQualityControl(id, quality(QualityStatus.NON_CONFORME, "Coutures"));
        assertEquals(QualityStatus.NON_CONFORME, o.getStatusQualite());
        assertEquals("Coutures", o.getRemarquesQualite());
        assertThrows(BusinessException.class, () -> this.service.deliverOrder(id));
        assertThrows(BusinessException.class, () -> this.service.applyQualityControl(id, quality(QualityStatus.CONFORME, null)));
    }

    @Test
    void repriseApresNonConformiteRouvreLaFinitionPuisPermetLaLivraison() {
        Long id = orderReadyForQuality();
        this.service.applyQualityControl(id, quality(QualityStatus.NON_CONFORME, "Coutures"));

        OrderResponse o = this.service.reworkAfterNonConformity(id);
        assertEquals(OrderStatus.EN_PRODUCTION, o.getStatut());
        assertEquals(QualityStatus.EN_ATTENTE, o.getStatusQualite());
        assertEquals(StepStatus.EN_COURS, o.getSteps().get(2).getStepStatus());
        assertEquals(StepStatus.BLOQUEE, o.getSteps().get(3).getStepStatus());
        assertEquals(0, o.getQuantiteProduite());

        complete(id, StepType.FINITION, 470);
        complete(id, StepType.CONTROLE_QUALITE, 470);
        this.service.applyQualityControl(id, quality(QualityStatus.CONFORME, null));
        OrderResponse livree = this.service.deliverOrder(id);
        assertEquals(OrderStatus.LIVREE, livree.getStatut());
        assertEquals(LocalDate.now(), livree.getDateLivraisonReelle());
    }

    @Test
    void repriseImpossibleSiLaCommandeNEstPasNonConforme() {
        Long id = orderReadyForQuality();
        assertThrows(InvalidOperationException.class, () -> this.service.reworkAfterNonConformity(id));
    }

    @Test
    void uneCommandeLivreeNePeutPlusEtreModifieeNiAnnuleeNiLivreeDeNouveau() {
        Long id = orderReadyForQuality();
        this.service.applyQualityControl(id, quality(QualityStatus.CONFORME, null));
        this.service.deliverOrder(id);

        UpdateOrderRequest u = new UpdateOrderRequest();
        u.setDatePrevueLivraison(LocalDate.now().plusDays(30));
        u.setPriorite(OrderPriority.URGENTE);
        assertThrows(InvalidOperationException.class, () -> this.service.updateOrder(id, u));
        assertThrows(InvalidOperationException.class, () -> this.service.cancelOrder(id));
        assertThrows(InvalidOperationException.class, () -> this.service.deliverOrder(id));
        assertThrows(InvalidOperationException.class, () -> complete(id, StepType.CONTROLE_QUALITE, 1));
    }

    @Test
    void modificationEtAnnulationAvantLivraison() {
        Long id = newOrder(100).getId();
        UpdateOrderRequest u = new UpdateOrderRequest();
        u.setDatePrevueLivraison(LocalDate.now().plusDays(40));
        u.setPriorite(OrderPriority.TRES_URGENTE);
        OrderResponse o = this.service.updateOrder(id, u);
        assertEquals(OrderPriority.TRES_URGENTE, o.getPriorite());
        assertEquals(LocalDate.now().plusDays(40), o.getDatePrevueLivraison());

        u.setDatePrevueLivraison(LocalDate.now().minusDays(1));
        assertThrows(BusinessException.class, () -> this.service.updateOrder(id, u));

        assertEquals(OrderStatus.ANNULEE, this.service.cancelOrder(id).getStatut());
        assertThrows(InvalidOperationException.class, () -> this.service.startProduction(id));
        assertThrows(InvalidOperationException.class, () -> this.service.cancelOrder(id));
    }

    @Test
    void ledashboardTriePrioriteMetierEtDetecteLesRetards() {
        Long normale = newOrder(10).getId();
        UpdateOrderRequest u = new UpdateOrderRequest();
        u.setDatePrevueLivraison(LocalDate.now().plusDays(30));
        u.setPriorite(OrderPriority.NORMALE);
        this.service.updateOrder(normale, u);
        Long tresUrgente = newOrder(10).getId();
        u.setPriorite(OrderPriority.TRES_URGENTE);
        this.service.updateOrder(tresUrgente, u);

        List<OrderResponse> dashboard = this.service.getDashboardOrders();
        assertEquals(tresUrgente, dashboard.get(0).getId());

        // on force un retard de 2 jours directement sur l'entite
        var order = this.orderRepository.findById(normale).orElseThrow();
        order.setDatePrevueLivraison(LocalDate.now().minusDays(2));
        this.orderRepository.save(order);
        List<OrderResponse> delayed = this.service.getDelayedOrders();
        assertEquals(1, delayed.size());
        assertEquals(2L, delayed.get(0).getRetardJours());
        assertTrue(delayed.get(0).getEnRetard());
        assertEquals(1L, this.service.getStatistics().getEnRetard());
    }

    @Test
    void statistiquesAgregentQuantitesEtLivraisons() {
        Long id = orderReadyForQuality();
        this.service.applyQualityControl(id, quality(QualityStatus.CONFORME, null));
        this.service.deliverOrder(id);
        var stats = this.service.getStatistics();
        assertEquals(1, stats.getLivrees());
        assertEquals(500, stats.getQuantiteCommandee());
        assertEquals(450, stats.getQuantiteProduite());
        assertEquals(100.0, stats.getTauxLivraisonATemps());
        assertEquals(100.0, stats.getTauxConformite());
        assertEquals(9_000_000.0, stats.getChiffreAffairesLivre());
    }
}
