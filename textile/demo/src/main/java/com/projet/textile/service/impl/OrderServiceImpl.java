package com.projet.textile.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.projet.textile.dto.request.CompleteStepRequest;
import com.projet.textile.dto.request.CreateOrderRequest;
import com.projet.textile.dto.request.OrderLineRequest;
import com.projet.textile.dto.request.QualityControlRequest;
import com.projet.textile.dto.request.UpdateOrderRequest;
import com.projet.textile.dto.response.OrderResponse;
import com.projet.textile.dto.response.OrderStatisticsResponse;
import com.projet.textile.dto.response.ProductionStepResponse;
import com.projet.textile.entity.Client;
import com.projet.textile.entity.Order;
import com.projet.textile.entity.OrderLine;
import com.projet.textile.entity.OrderPriority;
import com.projet.textile.entity.OrderStatus;
import com.projet.textile.entity.Product;
import com.projet.textile.entity.ProductionStep;
import com.projet.textile.entity.QualityStatus;
import com.projet.textile.entity.StepStatus;
import com.projet.textile.entity.StepType;
import com.projet.textile.exception.BusinessException;
import com.projet.textile.exception.InvalidOperationException;
import com.projet.textile.exception.ResourceNotFoundException;
import com.projet.textile.mapper.OrderMapper;
import com.projet.textile.repository.ClientRepository;
import com.projet.textile.repository.OrderRepository;
import com.projet.textile.repository.ProductRepository;
import com.projet.textile.service.OrderService;
import com.projet.textile.util.OrderNumberGenerator;
import com.projet.textile.util.OrderSpecifications;
import com.projet.textile.util.StepDurationPolicy;

/**
 * Couche metier des commandes. Chaque operation d'ecriture est transactionnelle :
 * si une regle metier echoue (exception), rien n'est enregistre.
 * Les deux controleurs (REST et Thymeleaf) utilisent exactement ce service.
 */
@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderRepository orderRepository,
                            ClientRepository clientRepository,
                            ProductRepository productRepository,
                            OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
        this.orderMapper = orderMapper;
    }

    // ------------------------------------------------------------------ creation / modification

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {
        Client client = this.clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouve avec l'id : " + request.getClientId()));

        Order order = new Order();
        order.setClient(client);
        order.setDateCommande(LocalDate.now());
        order.setDatePrevueLivraison(request.getDatePrevueLivraison());
        order.setPriorite(request.getPriorite());
        order.setStatut(OrderStatus.CREEE);
        order.setStatusQualite(QualityStatus.EN_ATTENTE);

        List<OrderLine> lines = new ArrayList<>();
        for (OrderLineRequest lineReq : request.getLines()) {
            Product product = this.productRepository.findById(lineReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produit non trouve avec l'id : " + lineReq.getProductId()));

            OrderLine line = new OrderLine();
            line.setOrder(order);
            line.setProduct(product);
            line.setQuantite(lineReq.getQuantite());
            line.setTaille(lineReq.getTaille());
            line.setCouleur(lineReq.getCouleur());
            line.setPrixUnitaire(product.getPrixUnitaire()); // prix fige a la commande
            line.setQuantiteProduite(0);
            lines.add(line);
        }
        order.setOrderLines(lines);

        // Toutes les etapes sont creees des le depart ; seule la coupe est "libre", les autres sont BLOQUEES
        // tant que l'etape precedente n'est pas terminee (COUPE_TERMINEE -> COUTURE_AUTORISEE -> ...).
        List<ProductionStep> steps = new ArrayList<>();
        for (StepType st : StepType.values()) {
            ProductionStep step = new ProductionStep();
            step.setOrder(order);
            step.setStepType(st);
            step.setStepStatus(st == StepType.COUPE ? StepStatus.NON_COMMENCEE : StepStatus.BLOQUEE);
            step.setQuantiteTraitee(0);
            steps.add(step);
        }
        order.setSteps(steps);

        Order savedOrder = this.orderRepository.save(order);
        savedOrder.setNumeroCommande(OrderNumberGenerator.fromId(savedOrder.getId()));
        return this.orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderResponse updateOrder(Long orderId, UpdateOrderRequest request) {
        Order order = this.findEntity(orderId);
        this.ensureNotFinalized(order); // interdit de modifier une commande livree (ou annulee)

        if (order.getDateCommande() != null && request.getDatePrevueLivraison().isBefore(order.getDateCommande())) {
            throw new BusinessException("La date de livraison prevue ne peut pas preceder la date de commande.");
        }
        order.setDatePrevueLivraison(request.getDatePrevueLivraison());
        order.setPriorite(request.getPriorite());
        return this.orderMapper.toResponse(this.orderRepository.save(order));
    }

    @Override
    public OrderResponse cancelOrder(Long orderId) {
        Order order = this.findEntity(orderId);
        if (order.getStatut() == OrderStatus.LIVREE) {
            throw new InvalidOperationException("Impossible d'annuler une commande deja livree.");
        }
        if (order.getStatut() == OrderStatus.ANNULEE) {
            throw new InvalidOperationException("La commande est deja annulee.");
        }
        order.setStatut(OrderStatus.ANNULEE);
        return this.orderMapper.toResponse(this.orderRepository.save(order));
    }

    // ------------------------------------------------------------------ consultation

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> search(OrderStatus status, OrderPriority priority, Long clientId, String numero,
                                      LocalDate livraisonDu, LocalDate livraisonAu, Pageable pageable) {
        Specification<Order> spec = Specification.allOf(
                OrderSpecifications.withStatus(status),
                OrderSpecifications.withPriority(priority),
                OrderSpecifications.withClientId(clientId),
                OrderSpecifications.withNumeroContaining(numero),
                OrderSpecifications.withDeliveryFrom(livraisonDu),
                OrderSpecifications.withDeliveryTo(livraisonAu)
        );
        return this.orderRepository.findAll(spec, pageable).map(this.orderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        return this.orderMapper.toResponse(this.findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductionStepResponse> getProduction(Long orderId) {
        return this.orderMapper.toResponse(this.findEntity(orderId)).getSteps();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getDelayedOrders() {
        return this.orderRepository.findDelayedOrders(LocalDate.now()).stream()
                .map(this.orderMapper::toResponse)
                .sorted(Comparator.comparing(OrderResponse::getRetardJours, Comparator.nullsFirst(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAtRiskOrders() {
        return this.orderRepository.findActiveOrders().stream()
                .map(this.orderMapper::toResponse)
                .filter(o -> Boolean.TRUE.equals(o.getRisqueRetard()))
                .sorted(Comparator.comparing(OrderResponse::getRetardPrevisionnelJours, Comparator.nullsFirst(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getDashboardOrders() {
        Comparator<Order> byBusinessPriority = Comparator
                .comparingInt((Order o) -> priorityWeight(o.getPriorite()))
                .thenComparing(Order::getDatePrevueLivraison, Comparator.nullsLast(Comparator.naturalOrder()));

        return this.orderRepository.findActiveOrders().stream()
                .sorted(byBusinessPriority)
                .map(this.orderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getQualityQueue() {
        return this.sortedByPriority(this.orderRepository.findByStatut(OrderStatus.CONTROLE_QUALITE));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getDeliveryQueue() {
        return this.sortedByPriority(this.orderRepository.findByStatut(OrderStatus.PRETE_A_LIVRER));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getDeliveredOrders() {
        return this.orderRepository.findByStatut(OrderStatus.LIVREE).stream()
                .map(this.orderMapper::toResponse)
                .sorted(Comparator.comparing(OrderResponse::getDateLivraisonReelle, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(50)
                .toList();
    }

    private List<OrderResponse> sortedByPriority(List<Order> orders) {
        Comparator<Order> byBusinessPriority = Comparator
                .comparingInt((Order o) -> priorityWeight(o.getPriorite()))
                .thenComparing(Order::getDatePrevueLivraison, Comparator.nullsLast(Comparator.naturalOrder()));
        return orders.stream().sorted(byBusinessPriority).map(this.orderMapper::toResponse).toList();
    }

    private int priorityWeight(OrderPriority priority) {
        if (priority == null) return 3;
        return switch (priority) {
            case TRES_URGENTE -> 0;
            case URGENTE -> 1;
            case NORMALE -> 2;
        };
    }

    @Override
    @Transactional(readOnly = true)
    public OrderStatisticsResponse getStatistics() {
        List<Order> allOrders = this.orderRepository.findAll();
        List<OrderResponse> responses = allOrders.stream().map(this.orderMapper::toResponse).toList();

        OrderStatisticsResponse stats = new OrderStatisticsResponse();
        stats.setTotal(allOrders.size());

        Map<OrderStatus, Long> countByStatus = new EnumMap<>(OrderStatus.class);
        for (OrderStatus s : OrderStatus.values()) {
            countByStatus.put(s, this.orderRepository.countByStatut(s));
        }

        Map<String, Long> parStatut = new LinkedHashMap<>();
        countByStatus.forEach((k, v) -> parStatut.put(k.name(), v));
        stats.setParStatut(parStatut);

        stats.setEnProduction(countByStatus.getOrDefault(OrderStatus.EN_PRODUCTION, 0L)
                + countByStatus.getOrDefault(OrderStatus.CONTROLE_QUALITE, 0L));
        stats.setLivrees(countByStatus.getOrDefault(OrderStatus.LIVREE, 0L));
        stats.setEnRetard(this.orderRepository.findDelayedOrders(LocalDate.now()).size());
        stats.setEnRisque(responses.stream().filter(o -> Boolean.TRUE.equals(o.getRisqueRetard())).count());

        // Repartition des commandes actives par priorite
        Map<String, Long> parPriorite = new LinkedHashMap<>();
        for (OrderPriority p : OrderPriority.values()) {
            parPriorite.put(p.name(), allOrders.stream()
                    .filter(o -> o.getPriorite() == p
                            && o.getStatut() != OrderStatus.LIVREE && o.getStatut() != OrderStatus.ANNULEE)
                    .count());
        }
        stats.setParPriorite(parPriorite);

        // Charge de l'atelier : nombre de commandes dont l'etape est en cours
        Map<String, Long> charge = new LinkedHashMap<>();
        for (StepType t : StepType.values()) {
            charge.put(t.name(), allOrders.stream()
                    .filter(o -> o.getSteps().stream()
                            .anyMatch(s -> s.getStepType() == t && s.getStepStatus() == StepStatus.EN_COURS))
                    .count());
        }
        stats.setChargeParEtape(charge);

        long controlees = allOrders.stream()
                .filter(o -> o.getStatusQualite() != null && o.getStatusQualite() != QualityStatus.EN_ATTENTE)
                .count();
        long conformes = allOrders.stream()
                .filter(o -> o.getStatusQualite() == QualityStatus.CONFORME)
                .count();
        stats.setTauxConformite(controlees == 0 ? 0.0 : round1((conformes * 100.0) / controlees));

        // Quantites (commandes non annulees)
        stats.setQuantiteCommandee(responses.stream()
                .filter(o -> o.getStatut() != OrderStatus.ANNULEE)
                .mapToLong(o -> o.getQuantiteTotaleCommandee() == null ? 0 : o.getQuantiteTotaleCommandee()).sum());
        stats.setQuantiteProduite(responses.stream()
                .filter(o -> o.getStatut() != OrderStatus.ANNULEE)
                .mapToLong(o -> o.getQuantiteProduite() == null ? 0 : o.getQuantiteProduite()).sum());

        // Respect des delais sur les commandes livrees
        List<OrderResponse> livrees = responses.stream().filter(o -> o.getStatut() == OrderStatus.LIVREE).toList();
        if (!livrees.isEmpty()) {
            long aTemps = livrees.stream().filter(o -> o.getRetardJours() == null || o.getRetardJours() == 0).count();
            stats.setTauxLivraisonATemps(round1(aTemps * 100.0 / livrees.size()));
            double moyenneRetard = livrees.stream()
                    .filter(o -> o.getRetardJours() != null && o.getRetardJours() > 0)
                    .mapToLong(OrderResponse::getRetardJours).average().orElse(0.0);
            stats.setRetardMoyenLivraisonsJours(round1(moyenneRetard));
            stats.setChiffreAffairesLivre(livrees.stream()
                    .mapToDouble(o -> o.getMontantTotal() == null ? 0 : o.getMontantTotal()).sum());
        }
        return stats;
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    // ------------------------------------------------------------------ workflow de production

    @Override
    public OrderResponse startProduction(Long orderId) {
        Order order = this.findEntity(orderId);
        this.ensureNotFinalized(order);

        if (order.getStatut() != OrderStatus.CREEE) {
            throw new InvalidOperationException("La production a deja ete demarree pour cette commande.");
        }

        order.setStatut(OrderStatus.EN_PRODUCTION);

        ProductionStep firstStep = this.stepOf(order, StepType.COUPE);
        LocalDateTime now = LocalDateTime.now();
        firstStep.setStepStatus(StepStatus.EN_COURS);
        firstStep.setDateDebut(now);
        firstStep.setDateFinPrevue(now.plusDays(StepDurationPolicy.dureePrevueJours(StepType.COUPE)));

        return this.orderMapper.toResponse(this.orderRepository.save(order));
    }

    @Override
    public OrderResponse completeStep(Long orderId, StepType stepType, CompleteStepRequest request) {
        Order order = this.findEntity(orderId);
        this.ensureNotFinalized(order);

        List<ProductionStep> steps = order.getSteps();
        int index = -1;
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).getStepType() == stepType) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            throw new ResourceNotFoundException("Etape de production non trouvee : " + stepType);
        }

        ProductionStep currentStep = steps.get(index);
        ProductionStep previousStep = index > 0 ? steps.get(index - 1) : null;

        if (currentStep.getStepStatus() == StepStatus.TERMINEE) {
            throw new BusinessException("L'etape " + stepType + " est deja terminee.");
        }
        if (previousStep == null && order.getStatut() != OrderStatus.EN_PRODUCTION) {
            throw new InvalidOperationException("Demarrez la production avant de commencer une etape.");
        }
        if (previousStep != null && previousStep.getStepStatus() != StepStatus.TERMINEE) {
            throw new BusinessException("Impossible de commencer cette etape. L'etape precedente ("
                    + previousStep.getStepType() + ") n'est pas terminee.");
        }

        if (request.getQuantiteTraitee() == null || request.getQuantiteTraitee() < 0) {
            throw new BusinessException("La quantite traitee doit etre un nombre positif ou nul.");
        }

        int maxQuantiteAutorisee;
        if (previousStep == null) {
            maxQuantiteAutorisee = order.getOrderLines().stream().mapToInt(OrderLine::getQuantite).sum();
        } else {
            maxQuantiteAutorisee = previousStep.getQuantiteTraitee();
        }

        if (request.getQuantiteTraitee() > maxQuantiteAutorisee) {
            throw new BusinessException("Quantite incoherente. Vous ne pouvez pas traiter "
                    + request.getQuantiteTraitee() + " unites alors que la quantite maximale issue de l'etape precedente est de "
                    + maxQuantiteAutorisee + ".");
        }

        LocalDateTime now = LocalDateTime.now();
        if (currentStep.getDateDebut() == null) {
            currentStep.setDateDebut(now);
        }
        currentStep.setStepStatus(StepStatus.TERMINEE);
        currentStep.setQuantiteTraitee(request.getQuantiteTraitee());
        currentStep.setResponsable(request.getResponsable());
        currentStep.setCommentaire(request.getCommentaire());
        currentStep.setDateFinReelle(now);

        if (stepType == StepType.FINITION) {
            this.allocateProducedQuantity(order, request.getQuantiteTraitee());
        }

        if (index + 1 < steps.size()) {
            ProductionStep nextStep = steps.get(index + 1);
            nextStep.setStepStatus(StepStatus.EN_COURS);
            nextStep.setDateDebut(now);
            nextStep.setDateFinPrevue(now.plusDays(StepDurationPolicy.dureePrevueJours(nextStep.getStepType())));
        } else {
            order.setStatut(OrderStatus.CONTROLE_QUALITE);
        }

        Order updated = this.orderRepository.save(order);
        return this.orderMapper.toResponse(updated);
    }

    @Override
    public OrderResponse applyQualityControl(Long orderId, QualityControlRequest request) {
        Order order = this.findEntity(orderId);
        this.ensureNotFinalized(order);

        ProductionStep qcStep = this.stepOf(order, StepType.CONTROLE_QUALITE);
        if (qcStep.getStepStatus() != StepStatus.TERMINEE) {
            throw new BusinessException("Le controle qualite ne peut etre renseigne qu'apres la fin de toutes les etapes de production.");
        }
        if (request.getStatus() == null || request.getStatus() == QualityStatus.EN_ATTENTE) {
            throw new BusinessException("Le resultat du controle qualite doit etre CONFORME ou NON_CONFORME.");
        }
        if (order.getStatut() == OrderStatus.PRETE_A_LIVRER) {
            throw new InvalidOperationException("Le controle qualite de cette commande est deja valide : elle est prete a etre livree.");
        }
        if (order.getStatusQualite() == QualityStatus.NON_CONFORME) {
            throw new BusinessException("Cette commande a ete declaree non conforme : lancez d'abord une reprise de production.");
        }

        order.setStatusQualite(request.getStatus());
        order.setRemarquesQualite(request.getRemarques());

        if (request.getStatus() == QualityStatus.CONFORME) {
            order.setStatut(OrderStatus.PRETE_A_LIVRER);
        } else {
            // Non conforme : la commande reste bloquee au stade controle qualite, elle ne peut pas etre livree.
            order.setStatut(OrderStatus.CONTROLE_QUALITE);
        }

        Order updated = this.orderRepository.save(order);
        return this.orderMapper.toResponse(updated);
    }

    @Override
    public OrderResponse reworkAfterNonConformity(Long orderId) {
        Order order = this.findEntity(orderId);
        this.ensureNotFinalized(order);

        if (order.getStatusQualite() != QualityStatus.NON_CONFORME) {
            throw new InvalidOperationException("Une reprise de production n'est possible que pour une commande declaree non conforme.");
        }

        LocalDateTime now = LocalDateTime.now();

        ProductionStep finition = this.stepOf(order, StepType.FINITION);
        finition.setStepStatus(StepStatus.EN_COURS);
        finition.setDateDebut(now);
        finition.setDateFinPrevue(now.plusDays(StepDurationPolicy.dureePrevueJours(StepType.FINITION)));
        finition.setDateFinReelle(null);
        finition.setQuantiteTraitee(0);
        finition.setCommentaire("Reprise apres controle qualite non conforme.");

        ProductionStep qc = this.stepOf(order, StepType.CONTROLE_QUALITE);
        qc.setStepStatus(StepStatus.BLOQUEE);
        qc.setDateDebut(null);
        qc.setDateFinPrevue(null);
        qc.setDateFinReelle(null);
        qc.setQuantiteTraitee(0);
        qc.setResponsable(null);
        qc.setCommentaire(null);

        this.allocateProducedQuantity(order, 0);
        order.setStatusQualite(QualityStatus.EN_ATTENTE);
        order.setStatut(OrderStatus.EN_PRODUCTION);

        return this.orderMapper.toResponse(this.orderRepository.save(order));
    }

    @Override
    public OrderResponse deliverOrder(Long orderId) {
        Order order = this.findEntity(orderId);

        if (order.getStatut() == OrderStatus.LIVREE) {
            throw new InvalidOperationException("La commande est deja livree.");
        }
        if (order.getStatut() == OrderStatus.ANNULEE) {
            throw new InvalidOperationException("Une commande annulee ne peut pas etre livree.");
        }

        for (ProductionStep step : order.getSteps()) {
            if (step.getStepStatus() != StepStatus.TERMINEE) {
                throw new BusinessException("Impossible de livrer la commande : l'etape "
                        + step.getStepType() + " n'est pas terminee.");
            }
        }

        if (order.getStatusQualite() != QualityStatus.CONFORME) {
            throw new BusinessException("Impossible de livrer une commande non conforme ou en attente de controle qualite.");
        }
        if (order.getStatut() != OrderStatus.PRETE_A_LIVRER) {
            throw new BusinessException("La commande n'est pas prete a etre livree (statut : " + order.getStatut() + ").");
        }

        order.setStatut(OrderStatus.LIVREE);
        order.setDateLivraisonReelle(LocalDate.now());

        Order updated = this.orderRepository.save(order);
        return this.orderMapper.toResponse(updated);
    }

    // ------------------------------------------------------------------ utilitaires

    /** Repartit {@code quantite} pieces finies sur les lignes, dans l'ordre, sans depasser la quantite de chaque ligne. */
    private void allocateProducedQuantity(Order order, int quantite) {
        int reste = quantite;
        for (OrderLine line : order.getOrderLines()) {
            int attribue = Math.min(reste, line.getQuantite());
            line.setQuantiteProduite(attribue);
            reste -= attribue;
        }
    }

    private Order findEntity(Long id) {
        return this.orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvee avec l'id : " + id));
    }

    private void ensureNotFinalized(Order order) {
        if (order.getStatut() == OrderStatus.LIVREE) {
            throw new InvalidOperationException("Impossible de modifier une commande deja livree.");
        }
        if (order.getStatut() == OrderStatus.ANNULEE) {
            throw new InvalidOperationException("Impossible de modifier une commande annulee.");
        }
    }

    private ProductionStep stepOf(Order order, StepType type) {
        return order.getSteps().stream()
                .filter(s -> s.getStepType() == type)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Etape de production non trouvee : " + type));
    }
}
