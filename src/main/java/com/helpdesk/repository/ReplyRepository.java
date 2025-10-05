package com.helpdesk.repository;

import com.helpdesk.entity.Reply;
import com.helpdesk.entity.Ticket;
import com.helpdesk.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReplyRepository extends JpaRepository<Reply, Long> {
    
    List<Reply> findByTicketOrderByCreatedAtAsc(Ticket ticket);
    
    Page<Reply> findByTicketOrderByCreatedAtAsc(Ticket ticket, Pageable pageable);
    
    List<Reply> findByUser(User user);
    
    Page<Reply> findByUser(User user, Pageable pageable);
    
    List<Reply> findByIsStaffReplyTrue();
    
    @Query("SELECT r FROM Reply r WHERE r.ticket = :ticket ORDER BY r.createdAt ASC")
    List<Reply> findRepliesByTicket(@Param("ticket") Ticket ticket);
    
    @Query("SELECT COUNT(r) FROM Reply r WHERE r.ticket = :ticket")
    long countRepliesByTicket(@Param("ticket") Ticket ticket);
    
    @Query("SELECT COUNT(r) FROM Reply r WHERE r.ticket = :ticket AND r.isStaffReply = true")
    long countStaffRepliesByTicket(@Param("ticket") Ticket ticket);
}
