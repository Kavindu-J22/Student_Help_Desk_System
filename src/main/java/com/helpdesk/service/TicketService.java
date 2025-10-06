package com.helpdesk.service;

import com.helpdesk.entity.Ticket;
import com.helpdesk.entity.User;
import com.helpdesk.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserService userService;

    public Ticket createTicket(Ticket ticket) {
        System.out.println("=== TicketService.createTicket ===");

        // Get current user and set it
        User currentUser = userService.getCurrentUser();
        if (currentUser != null) {
            ticket.setUser(currentUser);
            System.out.println("User set: " + currentUser.getUsername());
        } else {
            System.out.println("WARNING: No current user found!");
        }

        // Set default status
        ticket.setStatus(Ticket.Status.OPEN);

        // Log ticket details before saving
        System.out.println("Saving ticket with details:");
        System.out.println("  Title: " + ticket.getTitle());
        System.out.println("  Description: " + ticket.getDescription());
        System.out.println("  Priority: " + ticket.getPriority());
        System.out.println("  Status: " + ticket.getStatus());
        System.out.println("  Category: " + (ticket.getCategory() != null ? ticket.getCategory().getName() : "NULL"));
        System.out.println("  User: " + (ticket.getUser() != null ? ticket.getUser().getUsername() : "NULL"));
        System.out.println("  Contact Email: " + ticket.getContactEmail());
        System.out.println("  Contact Phone: " + ticket.getContactPhone());
        System.out.println("  Urgency Level: " + ticket.getUrgencyLevel());

        // Save the ticket
        Ticket savedTicket = ticketRepository.save(ticket);
        System.out.println("Ticket saved successfully with ID: " + savedTicket.getId());

        return savedTicket;
    }

    public Optional<Ticket> findById(Long id) {
        return ticketRepository.findById(id);
    }

    public List<Ticket> findAllTickets() {
        return ticketRepository.findAll();
    }

    public Page<Ticket> findAllTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable);
    }

    public Page<Ticket> findTicketsByUser(User user, Pageable pageable) {
        return ticketRepository.findByUser(user, pageable);
    }

    public Page<Ticket> findTicketsByAssignedTo(User assignedTo, Pageable pageable) {
        return ticketRepository.findByAssignedTo(assignedTo, pageable);
    }

    public Page<Ticket> findTicketsByStatus(Ticket.Status status, Pageable pageable) {
        return ticketRepository.findByStatus(status, pageable);
    }

    public Page<Ticket> findTicketsByPriority(Ticket.Priority priority, Pageable pageable) {
        return ticketRepository.findByPriority(priority, pageable);
    }

    public Page<Ticket> findTicketsByCategory(Long categoryId, Pageable pageable) {
        return ticketRepository.findByCategoryId(categoryId, pageable);
    }

    public Page<Ticket> searchTickets(String search, Pageable pageable) {
        if (search == null || search.trim().isEmpty()) {
            return ticketRepository.findAll(pageable);
        }
        return ticketRepository.findBySearchTerm(search.trim(), pageable);
    }

    public Page<Ticket> searchUserTickets(User user, String search, Pageable pageable) {
        if (search == null || search.trim().isEmpty()) {
            return ticketRepository.findByUser(user, pageable);
        }
        return ticketRepository.findByUserAndSearchTerm(user, search.trim(), pageable);
    }

    public Page<Ticket> findTicketsWithFilters(Ticket.Status status, Ticket.Priority priority,
            Long categoryId, String search, Pageable pageable) {
        return ticketRepository.findByFilters(status, priority, categoryId, search, pageable);
    }

    public Page<Ticket> findUserTicketsWithFilters(User user, Ticket.Status status,
            Ticket.Priority priority, Long categoryId,
            String search, Pageable pageable) {
        return ticketRepository.findByUserAndFilters(user, status, priority, categoryId, search, pageable);
    }

    public Ticket updateTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }

    public Ticket updateTicketStatus(Long ticketId, Ticket.Status status) {
        Optional<Ticket> ticketOpt = ticketRepository.findById(ticketId);
        if (ticketOpt.isPresent()) {
            Ticket ticket = ticketOpt.get();
            ticket.setStatus(status);

            if (status == Ticket.Status.RESOLVED || status == Ticket.Status.CLOSED) {
                ticket.setResolvedAt(LocalDateTime.now());
            }

            return ticketRepository.save(ticket);
        }
        throw new RuntimeException("Ticket not found");
    }

    public Ticket assignTicket(Long ticketId, Long staffId) {
        Optional<Ticket> ticketOpt = ticketRepository.findById(ticketId);
        Optional<User> staffOpt = userService.findById(staffId);

        if (ticketOpt.isPresent() && staffOpt.isPresent()) {
            Ticket ticket = ticketOpt.get();
            User staff = staffOpt.get();

            if (staff.getRole() == User.Role.STAFF || staff.getRole() == User.Role.ADMIN) {
                ticket.setAssignedTo(staff);
                ticket.setStatus(Ticket.Status.IN_PROGRESS);
                return ticketRepository.save(ticket);
            }
        }
        throw new RuntimeException("Cannot assign ticket");
    }

    public void deleteTicket(Long id) {
        ticketRepository.deleteById(id);
    }

    public boolean canUserEditTicket(Ticket ticket, User user) {
        // Admin can edit any ticket
        if (user.getRole() == User.Role.ADMIN) {
            return true;
        }
        // User can edit only their own tickets and only if status is OPEN
        return ticket.getUser().getId().equals(user.getId()) && ticket.canBeEditedByUser();
    }

    public boolean canUserDeleteTicket(Ticket ticket, User user) {
        // Only admin can delete tickets, or user can delete their own OPEN tickets
        if (user.getRole() == User.Role.ADMIN) {
            return true;
        }
        return ticket.getUser().getId().equals(user.getId()) && ticket.getStatus() == Ticket.Status.OPEN;
    }

    // Statistics methods
    public long getTotalTicketsCount() {
        return ticketRepository.count();
    }

    public long getOpenTicketsCount() {
        return ticketRepository.countByStatus(Ticket.Status.OPEN);
    }

    public long getInProgressTicketsCount() {
        return ticketRepository.countByStatus(Ticket.Status.IN_PROGRESS);
    }

    public long getResolvedTicketsCount() {
        return ticketRepository.countByStatus(Ticket.Status.RESOLVED);
    }

    public long getClosedTicketsCount() {
        return ticketRepository.countByStatus(Ticket.Status.CLOSED);
    }

    public long getTicketsCreatedToday() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return ticketRepository.countTicketsCreatedAfter(startOfDay);
    }

    public long getTicketsCreatedThisWeek() {
        LocalDateTime startOfWeek = LocalDateTime.now().minusDays(7);
        return ticketRepository.countTicketsCreatedAfter(startOfWeek);
    }

    public List<Object[]> getTicketsByCategory() {
        return ticketRepository.countTicketsByCategory();
    }

    public List<Object[]> getTicketsByStatus() {
        return ticketRepository.countTicketsByStatus();
    }

    public List<Object[]> getTicketsByPriority() {
        return ticketRepository.countTicketsByPriority();
    }
}
