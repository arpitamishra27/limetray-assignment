package com.fooddelivery.repository;

import com.fooddelivery.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    // Find all items for a specific order
    List<OrderItem> findByOrderId(Long orderId);
    
    // Find items by order ID ordered by item name
    List<OrderItem> findByOrderIdOrderByItemAsc(Long orderId);
    
    // Count items for a specific order
    long countByOrderId(Long orderId);
    
    // Find items containing specific text
    @Query("SELECT oi FROM OrderItem oi WHERE oi.item LIKE %:itemName%")
    List<OrderItem> findByItemContaining(@Param("itemName") String itemName);
    
    // Delete all items for a specific order
    void deleteByOrderId(Long orderId);
}

