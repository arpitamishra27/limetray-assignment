package com.fooddelivery.service;

import com.fooddelivery.dto.OrderRequest;
import com.fooddelivery.dto.OrderResponse;
import com.fooddelivery.dto.OrderStatusUpdateRequest;
import com.fooddelivery.dto.PagedResponse;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.exception.OrderNotFoundException;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.queue.OrderQueueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderQueueService orderQueueService;
    
    /**
     * Create a new order
     */
    public OrderResponse createOrder(OrderRequest orderRequest) {
        Order order = new Order();
        order.setCustomerName(orderRequest.getCustomerName());
        order.setItems(orderRequest.getItems());
        order.setTotalAmount(orderRequest.getTotalAmount());
        order.setStatus(OrderStatus.PENDING);
        
        Order savedOrder = orderRepository.save(order);
        
        // Add order to queue for asynchronous processing
        orderQueueService.enqueueOrder(savedOrder.getId());
        
        return convertToResponse(savedOrder);
    }
    
    /**
     * Get all orders with pagination
     */
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getAllOrders(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Order> orderPage = orderRepository.findAll(pageable);
        
        return convertToPagedResponse(orderPage);
    }
    
    /**
     * Get order by ID
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        
        return convertToResponse(order);
    }
    
    /**
     * Get orders by customer name with pagination
     */
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getOrdersByCustomerName(String customerName, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orderPage = orderRepository.findByCustomerNameContainingIgnoreCase(customerName, pageable);
        
        return convertToPagedResponse(orderPage);
    }
    
    /**
     * Get orders by status with pagination
     */
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getOrdersByStatus(OrderStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orderPage = orderRepository.findByStatus(status, pageable);
        
        return convertToPagedResponse(orderPage);
    }
    
    /**
     * Update order status
     */
    public OrderResponse updateOrderStatus(Long id, OrderStatusUpdateRequest request) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        
        order.setStatus(request.getStatus());
        Order updatedOrder = orderRepository.save(order);
        
        return convertToResponse(updatedOrder);
    }
    
    /**
     * Get orders for processing (used by background consumer)
     */
    @Transactional(readOnly = true)
    public List<Order> getPendingOrdersForProcessing() {
        return orderRepository.findPendingOrdersForProcessing();
    }
    
    /**
     * Process order (update status to PROCESSED)
     */
    public void processOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        
        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.PROCESSED);
            orderRepository.save(order);
        }
    }
    
    /**
     * Get order statistics
     */
    @Transactional(readOnly = true)
    public OrderStatistics getOrderStatistics() {
        long totalOrders = orderRepository.count();
        long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);
        long processedOrders = orderRepository.countByStatus(OrderStatus.PROCESSED);
        long cancelledOrders = orderRepository.countByStatus(OrderStatus.CANCELLED);
        long deliveredOrders = orderRepository.countByStatus(OrderStatus.DELIVERED);
        
        return new OrderStatistics(totalOrders, pendingOrders, processedOrders, cancelledOrders, deliveredOrders);
    }
    
    /**
     * Convert Order entity to OrderResponse DTO
     */
    private OrderResponse convertToResponse(Order order) {
        return new OrderResponse(
            order.getId(),
            order.getCustomerName(),
            order.getItems(),
            order.getTotalAmount(),
            order.getOrderTime(),
            order.getStatus(),
            order.getCreatedAt(),
            order.getUpdatedAt()
        );
    }
    
    /**
     * Convert Page<Order> to PagedResponse<OrderResponse>
     */
    private PagedResponse<OrderResponse> convertToPagedResponse(Page<Order> orderPage) {
        List<OrderResponse> orderResponses = orderPage.getContent()
            .stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
        
        return new PagedResponse<>(
            orderResponses,
            orderPage.getNumber(),
            orderPage.getSize(),
            orderPage.getTotalElements(),
            orderPage.getTotalPages(),
            orderPage.isFirst(),
            orderPage.isLast()
        );
    }
    
    /**
     * Inner class for order statistics
     */
    public static class OrderStatistics {
        private final long totalOrders;
        private final long pendingOrders;
        private final long processedOrders;
        private final long cancelledOrders;
        private final long deliveredOrders;
        
        public OrderStatistics(long totalOrders, long pendingOrders, long processedOrders, 
                              long cancelledOrders, long deliveredOrders) {
            this.totalOrders = totalOrders;
            this.pendingOrders = pendingOrders;
            this.processedOrders = processedOrders;
            this.cancelledOrders = cancelledOrders;
            this.deliveredOrders = deliveredOrders;
        }
        
        // Getters
        public long getTotalOrders() { return totalOrders; }
        public long getPendingOrders() { return pendingOrders; }
        public long getProcessedOrders() { return processedOrders; }
        public long getCancelledOrders() { return cancelledOrders; }
        public long getDeliveredOrders() { return deliveredOrders; }
    }
}
