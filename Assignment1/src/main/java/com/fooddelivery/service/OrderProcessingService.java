package com.fooddelivery.service;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderStatus;
import com.fooddelivery.queue.OrderQueueService;
import com.fooddelivery.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class OrderProcessingService {
    
    @Autowired
    private OrderQueueService orderQueueService;
    
    @Autowired
    private OrderRepository orderRepository;
    
    /**
     * Process orders from the queue every 5 seconds
     */
    @Scheduled(fixedDelay = 5000)
    public void processOrdersFromQueue() {
        if (orderQueueService.isProcessing()) {
            return; // Already processing
        }
        
        orderQueueService.setProcessing(true);
        
        try {
            while (!orderQueueService.isQueueEmpty()) {
                Long orderId = orderQueueService.dequeueOrderNonBlocking();
                if (orderId != null) {
                    processOrderAsync(orderId);
                }
            }
        } finally {
            orderQueueService.setProcessing(false);
        }
    }
    
    /**
     * Process a single order asynchronously
     */
    @Async
    @Transactional
    public void processOrderAsync(Long orderId) {
        try {
            System.out.println("Processing order: " + orderId);
            
            // Simulate processing time (2-5 seconds)
            Thread.sleep(2000 + (long) (Math.random() * 3000));
            
            // Update order status to PROCESSED
            Optional<Order> orderOpt = orderRepository.findById(orderId);
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();
                if (order.getStatus() == OrderStatus.PENDING) {
                    order.setStatus(OrderStatus.PROCESSED);
                    orderRepository.save(order);
                    System.out.println("Order " + orderId + " processed successfully");
                } else {
                    System.out.println("Order " + orderId + " is not in PENDING status, skipping");
                }
            } else {
                System.err.println("Order " + orderId + " not found");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Order processing interrupted for order: " + orderId);
        } catch (Exception e) {
            System.err.println("Error processing order " + orderId + ": " + e.getMessage());
        }
    }
    
    /**
     * Manual trigger to process all pending orders
     */
    public void processAllPendingOrders() {
        System.out.println("Manually triggering processing of all pending orders");
        processOrdersFromQueue();
    }
    
    /**
     * Get queue status for monitoring
     */
    public QueueStatus getQueueStatus() {
        return new QueueStatus(
            orderQueueService.getQueueSize(),
            orderQueueService.isProcessing(),
            orderQueueService.isQueueEmpty()
        );
    }
    
    /**
     * Inner class for queue status
     */
    public static class QueueStatus {
        private final int queueSize;
        private final boolean isProcessing;
        private final boolean isEmpty;
        
        public QueueStatus(int queueSize, boolean isProcessing, boolean isEmpty) {
            this.queueSize = queueSize;
            this.isProcessing = isProcessing;
            this.isEmpty = isEmpty;
        }
        
        // Getters
        public int getQueueSize() { return queueSize; }
        public boolean isProcessing() { return isProcessing; }
        public boolean isEmpty() { return isEmpty; }
    }
}
