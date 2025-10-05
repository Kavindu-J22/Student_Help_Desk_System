package com.helpdesk.repository;

import com.helpdesk.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    List<Category> findByActiveTrue();
    
    Optional<Category> findByName(String name);
    
    boolean existsByName(String name);
    
    Page<Category> findByActiveTrue(Pageable pageable);
    
    @Query("SELECT c FROM Category c WHERE c.active = true AND " +
           "(LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Category> findByActiveTrueAndSearchTerm(@Param("search") String search, Pageable pageable);
    
    @Query("SELECT c, COUNT(t) as ticketCount FROM Category c " +
           "LEFT JOIN c.tickets t " +
           "WHERE c.active = true " +
           "GROUP BY c " +
           "ORDER BY ticketCount DESC")
    List<Object[]> findCategoriesWithTicketCount();
}
