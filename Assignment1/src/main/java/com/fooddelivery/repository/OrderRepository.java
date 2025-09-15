package com.fooddelivery.repository;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Find orders by customer name with pagination
    Page<Order> findByCustomerNameContainingIgnoreCase(String customerName, Pageable pageable);
    
    // Find orders by status with pagination
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    
    // Find orders by date range with pagination
    Page<Order> findByOrderTimeBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    // Find orders by customer name and status
    Page<Order> findByCustomerNameContainingIgnoreCaseAndStatus(String customerName, OrderStatus status, Pageable pageable);
    
    // Custom query to find orders with total amount greater than specified value
    @Query("SELECT o FROM Order o WHERE o.totalAmount > :minAmount ORDER BY o.totalAmount DESC")
    Page<Order> findOrdersWithAmountGreaterThan(@Param("minAmount") Double minAmount, Pageable pageable);
    
    // Custom query to find recent orders (last 24 hours)
    @Query("SELECT o FROM Order o WHERE o.orderTime >= :since ORDER BY o.orderTime DESC")
    Page<Order> findRecentOrders(@Param("since") LocalDateTime since, Pageable pageable);
    
    // Find orders by multiple statuses
    @Query("SELECT o FROM Order o WHERE o.status IN :statuses ORDER BY o.createdAt DESC")
    Page<Order> findByStatusIn(@Param("statuses") List<OrderStatus> statuses, Pageable pageable);
    
    // Count orders by status
    long countByStatus(OrderStatus status);
    
    // Find orders for processing (PENDING status)
    @Query("SELECT o FROM Order o WHERE o.status = 'PENDING' ORDER BY o.createdAt ASC")
    List<Order> findPendingOrdersForProcessing();
    
    // Update order status by ID
    @Query("UPDATE Order o SET o.status = :status, o.updatedAt = CURRENT_TIMESTAMP WHERE o.id = :id")
    int updateOrderStatus(@Param("id") Long id, @Param("status") OrderStatus status);
}
