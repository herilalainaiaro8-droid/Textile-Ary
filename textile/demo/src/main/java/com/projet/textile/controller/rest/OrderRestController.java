package com.projet.textile.controller.rest;

import com.projet.textile.dto.request.CompleteStepRequest;
import com.projet.textile.dto.request.CreateOrderRequest;
import com.projet.textile.dto.request.QualityControlRequest;
import com.projet.textile.dto.request.UpdateOrderRequest;
import com.projet.textile.dto.response.OrderResponse;
import com.projet.textile.dto.response.OrderStatisticsResponse;
import com.projet.textile.dto.response.ProductionStepResponse;
import com.projet.textile.entity.OrderPriority;
import com.projet.textile.entity.OrderStatus;
import com.projet.textile.entity.StepType;
import com.projet.textile.service.OrderService;
import com.projet.textile.util.Responsables;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderRestController {

    private final OrderService orderService;

    public OrderRestController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return new ResponseEntity<>(this.orderService.createOrder(request), HttpStatus.CREATED);
    }

    /**
     * Liste paginee, triable et filtrable.
     * Exemple : GET /api/orders?page=0&size=10&sort=datePrevueLivraison,desc&status=EN_PRODUCTION&priority=URGENTE
     * Filtres disponibles : status, priority, clientId, numero (recherche partielle),
     * livraisonDu / livraisonAu (date de livraison prevue, format yyyy-MM-dd).
     */
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) OrderPriority priority,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) String numero,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate livraisonDu,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate livraisonAu,
            Pageable pageable) {
        return ResponseEntity.ok(this.orderService.search(status, priority, clientId, numero, livraisonDu, livraisonAu, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(this.orderService.getOrderById(id));
    }

    @GetMapping("/delayed")
    public ResponseEntity<List<OrderResponse>> getDelayedOrders() {
        return ResponseEntity.ok(this.orderService.getDelayedOrders());
    }

    @GetMapping("/at-risk")
    public ResponseEntity<List<OrderResponse>> getAtRiskOrders() {
        return ResponseEntity.ok(this.orderService.getAtRiskOrders());
    }

    /** Commandes en cours triees par priorite (TRES_URGENTE d'abord) : meme liste que le dashboard. */
    @GetMapping("/dashboard")
    public ResponseEntity<List<OrderResponse>> getDashboard() {
        return ResponseEntity.ok(this.orderService.getDashboardOrders());
    }

    /** Commandes dont la production est terminee et qui attendent un verdict qualite (ou non conformes). */
    @GetMapping("/quality-queue")
    public ResponseEntity<List<OrderResponse>> getQualityQueue() {
        return ResponseEntity.ok(this.orderService.getQualityQueue());
    }

    /** Commandes pretes a livrer. */
    @GetMapping("/delivery-queue")
    public ResponseEntity<List<OrderResponse>> getDeliveryQueue() {
        return ResponseEntity.ok(this.orderService.getDeliveryQueue());
    }

    /** Dernieres commandes livrees. */
    @GetMapping("/delivered")
    public ResponseEntity<List<OrderResponse>> getDeliveredOrders() {
        return ResponseEntity.ok(this.orderService.getDeliveredOrders());
    }

    /** Responsables d'atelier proposes lors de la validation d'une etape. */
    @GetMapping("/responsables")
    public ResponseEntity<List<String>> getResponsables() {
        return ResponseEntity.ok(Responsables.NOMS);
    }

    @GetMapping("/statistics")
    public ResponseEntity<OrderStatisticsResponse> getStatistics() {
        return ResponseEntity.ok(this.orderService.getStatistics());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<OrderResponse> updateOrder(@PathVariable Long id, @Valid @RequestBody UpdateOrderRequest request) {
        return ResponseEntity.ok(this.orderService.updateOrder(id, request));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(this.orderService.cancelOrder(id));
    }

    @GetMapping("/{id}/production")
    public ResponseEntity<List<ProductionStepResponse>> getProduction(@PathVariable Long id) {
        return ResponseEntity.ok(this.orderService.getProduction(id));
    }

    @PostMapping("/{id}/production/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    public ResponseEntity<OrderResponse> startProduction(@PathVariable Long id) {
        return ResponseEntity.ok(this.orderService.startProduction(id));
    }

    @PostMapping("/{id}/production/steps/{step}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<OrderResponse> completeStep(
            @PathVariable Long id,
            @PathVariable StepType step,
            @Valid @RequestBody CompleteStepRequest request) {
        return ResponseEntity.ok(this.orderService.completeStep(id, step, request));
    }

    @PostMapping("/{id}/quality-control")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<OrderResponse> applyQualityControl(
            @PathVariable Long id,
            @Valid @RequestBody QualityControlRequest request) {
        return ResponseEntity.ok(this.orderService.applyQualityControl(id, request));
    }

    /** Relance la finition (puis le controle qualite) d'une commande declaree NON_CONFORME. */
    @PostMapping("/{id}/production/rework")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<OrderResponse> rework(@PathVariable Long id) {
        return ResponseEntity.ok(this.orderService.reworkAfterNonConformity(id));
    }

    @PostMapping("/{id}/delivery")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<OrderResponse> deliverOrder(@PathVariable Long id) {
        return ResponseEntity.ok(this.orderService.deliverOrder(id));
    }
}
