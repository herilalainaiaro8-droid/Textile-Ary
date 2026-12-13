package com.projet.textile.service;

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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface OrderService {
    OrderResponse createOrder(CreateOrderRequest request);
    OrderResponse updateOrder(Long orderId, UpdateOrderRequest request);
    OrderResponse cancelOrder(Long orderId);
    OrderResponse startProduction(Long orderId);
    OrderResponse completeStep(Long orderId, StepType stepType, CompleteStepRequest request);
    OrderResponse applyQualityControl(Long orderId, QualityControlRequest request);
    OrderResponse reworkAfterNonConformity(Long orderId);
    OrderResponse deliverOrder(Long orderId);
    OrderResponse getOrderById(Long orderId);
    List<ProductionStepResponse> getProduction(Long orderId);
    Page<OrderResponse> search(OrderStatus status, OrderPriority priority, Long clientId, String numero,
                               LocalDate livraisonDu, LocalDate livraisonAu, Pageable pageable);
    List<OrderResponse> getDelayedOrders();
    List<OrderResponse> getAtRiskOrders();
    List<OrderResponse> getDashboardOrders();
    List<OrderResponse> getQualityQueue();
    List<OrderResponse> getDeliveryQueue();
    List<OrderResponse> getDeliveredOrders();
    OrderStatisticsResponse getStatistics();
}
