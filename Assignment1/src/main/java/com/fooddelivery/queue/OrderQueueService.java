package com.fooddelivery.queue;

import org.springframework.stereotype.Service;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class OrderQueueService {
    
    private final BlockingQueue<Long> orderQueue = new LinkedBlockingQueue<>();
    private final AtomicBoolean processing = new AtomicBoolean(false);
    
    //Add an order ID to the processing queue
    public void enqueueOrder(Long orderId) {
        try {
            orderQueue.put(orderId);
            System.out.println("Order " + orderId + " added to processing queue");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Failed to enqueue order " + orderId + ": " + e.getMessage());
        }
    }
    
    //Remove and return the next order ID from the queue (blocking)
    public Long dequeueOrder() throws InterruptedException {
        return orderQueue.take();
    }
    
    //Remove and return the next order ID from the queue (non-blocking)
    public Long dequeueOrderNonBlocking() {
        return orderQueue.poll();
    }
    
    //Check if the queue is empty
    public boolean isQueueEmpty() {
        return orderQueue.isEmpty();
    }
    
    // Get the current queue size
    public int getQueueSize() {
        return orderQueue.size();
    }
    
    // Check if processing is currently active
    public boolean isProcessing() {
        return processing.get();
    }
    
    // Set the processing flag
    public void setProcessing(boolean processing) {
        this.processing.set(processing);
    }
    
    // Get all pending order IDs (for monitoring purposes)
    public Long[] getPendingOrderIds() {
        return orderQueue.toArray(new Long[0]);
    }
}