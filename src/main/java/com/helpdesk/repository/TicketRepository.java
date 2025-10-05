package com.helpdesk.repository;

import com.helpdesk.entity.Ticket;
import com.helpdesk.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    Page<Ticket> findByUser(User user, Pageable pageable);
    
    Page<Ticket> findByAssignedTo(User assignedTo, Pageable pageable);
    
    Page<Ticket> findByStatus(Ticket.Status status, Pageable pageable);
    
    Page<Ticket> findByPriority(Ticket.Priority priority, Pageable pageable);
    
    Page<Ticket> findByCategoryId(Long categoryId, Pageable pageable);
    
    @Query("SELECT t FROM Ticket t WHERE " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.user.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.user.lastName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Ticket> findBySearchTerm(@Param("search") String search, Pageable pageable);
    
    @Query("SELECT t FROM Ticket t WHERE t.user = :user AND " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Ticket> findByUserAndSearchTerm(@Param("user") User user, 
                                         @Param("search") String search, 
                                         Pageable pageable);
    
    @Query("SELECT t FROM Ticket t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:categoryId IS NULL OR t.category.id = :categoryId) AND " +
           "(:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Ticket> findByFilters(@Param("status") Ticket.Status status,
                               @Param("priority") Ticket.Priority priority,
                               @Param("categoryId") Long categoryId,
                               @Param("search") String search,
                               Pageable pageable);
    
    @Query("SELECT t FROM Ticket t WHERE t.user = :user AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:categoryId IS NULL OR t.category.id = :categoryId) AND " +
           "(:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Ticket> findByUserAndFilters(@Param("user") User user,
                                      @Param("status") Ticket.Status status,
                                      @Param("priority") Ticket.Priority priority,
                                      @Param("categoryId") Long categoryId,
                                      @Param("search") String search,
                                      Pageable pageable);
    
    // Statistics queries
    long countByStatus(Ticket.Status status);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.createdAt >= :startDate")
    long countTicketsCreatedAfter(@Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT t.category.name, COUNT(t) FROM Ticket t GROUP BY t.category.name ORDER BY COUNT(t) DESC")
    List<Object[]> countTicketsByCategory();
    
    @Query("SELECT t.status, COUNT(t) FROM Ticket t GROUP BY t.status")
    List<Object[]> countTicketsByStatus();
    
    @Query("SELECT t.priority, COUNT(t) FROM Ticket t GROUP BY t.priority ORDER BY COUNT(t) DESC")
    List<Object[]> countTicketsByPriority();
}
