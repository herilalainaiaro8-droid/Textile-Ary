package com.projet.textile.repository;

import com.projet.textile.entity.Order;
import com.projet.textile.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    @Query("SELECT o FROM Order o WHERE o.statut NOT IN (com.projet.textile.entity.OrderStatus.LIVREE, com.projet.textile.entity.OrderStatus.ANNULEE) "
            + "AND o.datePrevueLivraison < :today")
    List<Order> findDelayedOrders(@Param("today") LocalDate today);

    /**
     * Commandes actives (ni livrees, ni annulees). Le tri par priorite metier
     * (TRES_URGENTE > URGENTE > NORMALE) est fait cote Java dans OrderServiceImpl
     * plutot qu'en JPQL : un "ORDER BY priorite DESC" trierait alphabetiquement
     * la valeur STRING de l'enum (mauvais resultat), et un CASE WHEN sur enum en
     * JPQL est source d'erreurs selon les versions d'Hibernate.
     */
    @Query("SELECT o FROM Order o WHERE o.statut NOT IN (com.projet.textile.entity.OrderStatus.LIVREE, com.projet.textile.entity.OrderStatus.ANNULEE)")
    List<Order> findActiveOrders();

    long countByStatut(OrderStatus statut);

    List<Order> findByStatut(OrderStatus statut);
}
