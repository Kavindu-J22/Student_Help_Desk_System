package com.helpdesk.controller;

import com.helpdesk.entity.Reply;
import com.helpdesk.entity.Ticket;
import com.helpdesk.entity.User;
import com.helpdesk.service.ReplyService;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/tickets")
@PreAuthorize("hasAnyRole('STUDENT', 'STAFF', 'ADMIN')")
public class TicketController {

    @Autowired
    private UserService userService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private ReplyService replyService;

    @GetMapping("/{id}")
    public String viewTicket(@PathVariable Long id, Model model) {
        Optional<Ticket> ticketOpt = ticketService.findById(id);
        User currentUser = userService.getCurrentUser();

        if (ticketOpt.isEmpty() || currentUser == null) {
            return "redirect:/dashboard";
        }

        Ticket ticket = ticketOpt.get();

        // Check access permissions
        boolean canAccess = false;
        if (currentUser.getRole() == User.Role.ADMIN || currentUser.getRole() == User.Role.STAFF) {
            canAccess = true;
        } else if (currentUser.getRole() == User.Role.STUDENT &&
                ticket.getUser().getId().equals(currentUser.getId())) {
            canAccess = true;
        }

        if (!canAccess) {
            return "redirect:/dashboard";
        }

        List<Reply> replies = replyService.findRepliesByTicket(ticket);

        boolean canReply = false;
        boolean canEdit = false;
        boolean canDelete = false;

        if (currentUser.getRole() == User.Role.STUDENT) {
            // Students can reply to their own tickets and edit if status is OPEN
            canReply = ticket.getUser().getId().equals(currentUser.getId());
            canEdit = ticketService.canUserEditTicket(ticket, currentUser);
            canDelete = ticketService.canUserDeleteTicket(ticket, currentUser);
        } else {
            // Staff and Admin can always reply
            canReply = true;
            canEdit = false; // Staff/Admin don't edit tickets directly, they change status
            canDelete = currentUser.getRole() == User.Role.ADMIN;
        }

        model.addAttribute("ticket", ticket);
        model.addAttribute("replies", replies);
        model.addAttribute("newReply", new Reply());
        model.addAttribute("canReply", canReply);
        model.addAttribute("canEdit", canEdit);
        model.addAttribute("canDelete", canDelete);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("statuses", Ticket.Status.values());

        return "tickets/view";
    }

    @PostMapping("/{id}/reply")
    public String addReply(@PathVariable Long id,
            @Valid @ModelAttribute("newReply") Reply reply,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Ticket> ticketOpt = ticketService.findById(id);
        User currentUser = userService.getCurrentUser();

        if (ticketOpt.isEmpty() || currentUser == null) {
            return "redirect:/dashboard";
        }

        Ticket ticket = ticketOpt.get();

        // Check if user can reply
        boolean canReply = false;
        if (currentUser.getRole() == User.Role.ADMIN || currentUser.getRole() == User.Role.STAFF) {
            canReply = true;
        } else if (currentUser.getRole() == User.Role.STUDENT &&
                ticket.getUser().getId().equals(currentUser.getId())) {
            canReply = true;
        }

        if (!canReply) {
            redirectAttributes.addFlashAttribute("error", "You don't have permission to reply to this ticket.");
            return "redirect:/tickets/" + id;
        }

        if (result.hasErrors()) {
            List<Reply> replies = replyService.findRepliesByTicket(ticket);
            model.addAttribute("ticket", ticket);
            model.addAttribute("replies", replies);
            model.addAttribute("canReply", canReply);
            model.addAttribute("canEdit", ticketService.canUserEditTicket(ticket, currentUser));
            model.addAttribute("canDelete", ticketService.canUserDeleteTicket(ticket, currentUser));
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("statuses", Ticket.Status.values());
            System.out.println("Reply validation errors: " + result.getAllErrors());
            return "tickets/view";
        }

        try {
            System.out.println("Attempting to save reply for ticket ID: " + id);
            System.out.println("Reply content: " + reply.getContent());
            System.out.println("Current user: " + currentUser.getUsername());

            Reply savedReply = replyService.createReply(reply, ticket);

            System.out.println("Reply saved successfully with ID: " + savedReply.getId());
            redirectAttributes.addFlashAttribute("success", "Reply added successfully!");
        } catch (Exception e) {
            System.err.println("Error saving reply: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error adding reply: " + e.getMessage());
        }

        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/status")
    public String updateTicketStatus(@PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();

        if (currentUser == null) {
            return "redirect:/login";
        }

        // Only staff and admin can update status
        if (currentUser.getRole() != User.Role.STAFF && currentUser.getRole() != User.Role.ADMIN) {
            redirectAttributes.addFlashAttribute("error", "You don't have permission to update ticket status.");
            return "redirect:/tickets/" + id;
        }

        try {
            Ticket.Status statusEnum = Ticket.Status.valueOf(status);
            ticketService.updateTicketStatus(id, statusEnum);
            redirectAttributes.addFlashAttribute("success", "Ticket status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating ticket status: " + e.getMessage());
        }

        return "redirect:/tickets/" + id;
    }
}
