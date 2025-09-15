package com.fooddelivery.controller;

import com.fooddelivery.dto.OrderRequest;
import com.fooddelivery.dto.OrderResponse;
import com.fooddelivery.dto.OrderStatusUpdateRequest;
import com.fooddelivery.dto.PagedResponse;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.service.OrderService;
import com.fooddelivery.service.OrderProcessingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private OrderProcessingService orderProcessingService;
    
    //Create a new order
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest orderRequest) {
        OrderResponse orderResponse = orderService.createOrder(orderRequest);
        return new ResponseEntity<>(orderResponse, HttpStatus.CREATED);
    }
    
    /*
     * Get all orders with pagination
     * GET /api/orders?page=0&size=10&sortBy=createdAt&sortDir=desc
     */
    @GetMapping
    public ResponseEntity<PagedResponse<OrderResponse>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        PagedResponse<OrderResponse> response = orderService.getAllOrders(page, size, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }
    
    // Get order by ID
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        OrderResponse orderResponse = orderService.getOrderById(id);
        return ResponseEntity.ok(orderResponse);
    }
    
    // Get orders by customer name
    @GetMapping("/customer/{customerName}")
    public ResponseEntity<PagedResponse<OrderResponse>> getOrdersByCustomerName(
            @PathVariable String customerName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PagedResponse<OrderResponse> response = orderService.getOrdersByCustomerName(customerName, page, size);
        return ResponseEntity.ok(response);
    }
    
    /*
     * Get orders by status
     * GET /api/orders/status/{status}?page=0&size=10
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<PagedResponse<OrderResponse>> getOrdersByStatus(
            @PathVariable OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PagedResponse<OrderResponse> response = orderService.getOrdersByStatus(status, page, size);
        return ResponseEntity.ok(response);
    }
    
    /*
     * Update order status
     * PUT /api/orders/{id}/status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusUpdateRequest request) {
        
        OrderResponse orderResponse = orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(orderResponse);
    }
    
    // Get order statistics
    @GetMapping("/statistics")
    public ResponseEntity<OrderService.OrderStatistics> getOrderStatistics() {
        OrderService.OrderStatistics statistics = orderService.getOrderStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    // Get queue status
    @GetMapping("/queue/status")
    public ResponseEntity<OrderProcessingService.QueueStatus> getQueueStatus() {
        OrderProcessingService.QueueStatus queueStatus = orderProcessingService.getQueueStatus();
        return ResponseEntity.ok(queueStatus);
    }
    
    //Manually trigger processing of all pending orders
    @PostMapping("/queue/process")
    public ResponseEntity<String> processPendingOrders() {
        orderProcessingService.processAllPendingOrders();
        return ResponseEntity.ok("Processing triggered for all pending orders");
    }
}
