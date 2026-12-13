package com.projet.textile.util;

import com.projet.textile.entity.Order;
import com.projet.textile.entity.OrderPriority;
import com.projet.textile.entity.OrderStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

/**
 * Criteres de recherche/filtrage combinables pour GET /api/orders
 * (?status=...&priority=...&clientId=...&numero=...).
 */
public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<Order> withStatus(OrderStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("statut"), status);
    }

    public static Specification<Order> withPriority(OrderPriority priority) {
        return (root, query, cb) -> priority == null ? null : cb.equal(root.get("priorite"), priority);
    }

    public static Specification<Order> withClientId(Long clientId) {
        return (root, query, cb) -> clientId == null ? null : cb.equal(root.get("client").get("id"), clientId);
    }

    public static Specification<Order> withNumeroContaining(String numero) {
        return (root, query, cb) -> (numero == null || numero.isBlank())
                ? null
                : cb.like(cb.lower(root.get("numeroCommande")), "%" + numero.toLowerCase() + "%");
    }

    /** Livraison prevue a partir de cette date (incluse). */
    public static Specification<Order> withDeliveryFrom(LocalDate from) {
        return (root, query, cb) -> from == null ? null : cb.greaterThanOrEqualTo(root.get("datePrevueLivraison"), from);
    }

    /** Livraison prevue jusqu'a cette date (incluse). */
    public static Specification<Order> withDeliveryTo(LocalDate to) {
        return (root, query, cb) -> to == null ? null : cb.lessThanOrEqualTo(root.get("datePrevueLivraison"), to);
    }
}
