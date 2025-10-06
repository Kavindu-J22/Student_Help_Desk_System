package com.helpdesk.service;

import com.helpdesk.entity.Reply;
import com.helpdesk.entity.Ticket;
import com.helpdesk.entity.User;
import com.helpdesk.repository.ReplyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReplyService {

    @Autowired
    private ReplyRepository replyRepository;

    @Autowired
    private UserService userService;

    public Reply createReply(Reply reply, Ticket ticket) {
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                throw new RuntimeException("No current user found");
            }

            if (ticket == null) {
                throw new RuntimeException("Ticket cannot be null");
            }

            if (reply.getContent() == null || reply.getContent().trim().isEmpty()) {
                throw new RuntimeException("Reply content cannot be empty");
            }

            System.out
                    .println("Creating reply - User: " + currentUser.getUsername() + ", Ticket ID: " + ticket.getId());

            reply.setUser(currentUser);
            reply.setTicket(ticket);

            // Determine if this is a staff reply
            boolean isStaffReply = currentUser.getRole() == User.Role.STAFF ||
                    currentUser.getRole() == User.Role.ADMIN;
            reply.setStaffReply(isStaffReply);

            System.out.println("Saving reply to database...");
            Reply savedReply = replyRepository.save(reply);
            System.out.println("Reply saved with ID: " + savedReply.getId());

            return savedReply;
        } catch (Exception e) {
            System.err.println("Error in createReply: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to create reply: " + e.getMessage(), e);
        }
    }

    public Optional<Reply> findById(Long id) {
        return replyRepository.findById(id);
    }

    public List<Reply> findRepliesByTicket(Ticket ticket) {
        return replyRepository.findByTicketOrderByCreatedAtAsc(ticket);
    }

    public Page<Reply> findRepliesByTicket(Ticket ticket, Pageable pageable) {
        return replyRepository.findByTicketOrderByCreatedAtAsc(ticket, pageable);
    }

    public List<Reply> findRepliesByUser(User user) {
        return replyRepository.findByUser(user);
    }

    public Page<Reply> findRepliesByUser(User user, Pageable pageable) {
        return replyRepository.findByUser(user, pageable);
    }

    public List<Reply> findStaffReplies() {
        return replyRepository.findByIsStaffReplyTrue();
    }

    public Reply updateReply(Reply reply) {
        return replyRepository.save(reply);
    }

    public void deleteReply(Long id) {
        replyRepository.deleteById(id);
    }

    public boolean canUserEditReply(Reply reply, User user) {
        // User can edit only their own replies
        return reply.getUser().getId().equals(user.getId());
    }

    public boolean canUserDeleteReply(Reply reply, User user) {
        // Admin can delete any reply, users can delete their own replies
        if (user.getRole() == User.Role.ADMIN) {
            return true;
        }
        return reply.getUser().getId().equals(user.getId());
    }

    public long countRepliesByTicket(Ticket ticket) {
        return replyRepository.countRepliesByTicket(ticket);
    }

    public long countStaffRepliesByTicket(Ticket ticket) {
        return replyRepository.countStaffRepliesByTicket(ticket);
    }
}
