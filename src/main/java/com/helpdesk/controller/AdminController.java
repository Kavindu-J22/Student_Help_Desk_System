package com.helpdesk.controller;

import com.helpdesk.entity.Category;
import com.helpdesk.entity.Ticket;
import com.helpdesk.entity.User;
import com.helpdesk.service.CategoryService;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Get statistics
        long totalTickets = ticketService.getTotalTicketsCount();
        long openTickets = ticketService.getOpenTicketsCount();
        long inProgressTickets = ticketService.getInProgressTicketsCount();
        long resolvedTickets = ticketService.getResolvedTicketsCount();
        long closedTickets = ticketService.getClosedTicketsCount();
        long todayTickets = ticketService.getTicketsCreatedToday();
        long weekTickets = ticketService.getTicketsCreatedThisWeek();

        // Get tickets by category
        List<Object[]> ticketsByCategory = ticketService.getTicketsByCategory();

        // Get tickets by priority
        List<Object[]> ticketsByPriority = ticketService.getTicketsByPriority();

        // Get top 5 students by ticket count
        List<Object[]> topStudents = userService.getTop5StudentsByTicketCount();

        // Get recent tickets
        Pageable recentTicketsPageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        Page<Ticket> recentTickets = ticketService.findAllTickets(recentTicketsPageable);

        model.addAttribute("user", currentUser);
        model.addAttribute("totalTickets", totalTickets);
        model.addAttribute("openTickets", openTickets);
        model.addAttribute("inProgressTickets", inProgressTickets);
        model.addAttribute("resolvedTickets", resolvedTickets);
        model.addAttribute("closedTickets", closedTickets);
        model.addAttribute("todayTickets", todayTickets);
        model.addAttribute("weekTickets", weekTickets);
        model.addAttribute("ticketsByCategory", ticketsByCategory);
        model.addAttribute("ticketsByPriority", ticketsByPriority);
        model.addAttribute("topStudents", topStudents);
        model.addAttribute("recentTickets", recentTickets);

        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            Model model) {

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        User.Role roleEnum = null;
        if (role != null && !role.isEmpty()) {
            try {
                roleEnum = User.Role.valueOf(role);
            } catch (IllegalArgumentException e) {
                // Invalid role, ignore
            }
        }

        Page<User> users;
        if (roleEnum != null) {
            users = userService.searchUsersByRole(roleEnum, search, pageable);
        } else {
            users = userService.searchUsers(search, pageable);
        }

        model.addAttribute("user", currentUser);
        model.addAttribute("users", users);
        model.addAttribute("currentPage", page);
        model.addAttribute("search", search);
        model.addAttribute("role", role);
        model.addAttribute("roles", User.Role.values());

        return "admin/users";
    }

    @GetMapping("/users/new-staff")
    public String showCreateStaffForm(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("user", new User());
        return "admin/create-staff";
    }

    @PostMapping("/users/new-staff")
    public String createStaff(@Valid @ModelAttribute("user") User user,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "admin/create-staff";
        }

        try {
            userService.createStaffUser(user);
            redirectAttributes.addFlashAttribute("success", "Staff user created successfully!");
            return "redirect:/admin/users";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "admin/create-staff";
        }
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id);
            redirectAttributes.addFlashAttribute("success", "User status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating user status: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/categories")
    public String listCategories(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        Page<Category> categories = categoryService.searchActiveCategories(search, pageable);

        model.addAttribute("user", currentUser);
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", page);
        model.addAttribute("search", search);

        return "admin/categories";
    }

    @GetMapping("/categories/new")
    public String showCreateCategoryForm(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("category", new Category());
        return "admin/create-category";
    }

    @PostMapping("/categories/new")
    public String createCategory(@Valid @ModelAttribute("category") Category category,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "admin/create-category";
        }

        try {
            categoryService.createCategory(category);
            redirectAttributes.addFlashAttribute("success", "Category created successfully!");
            return "redirect:/admin/categories";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "admin/create-category";
        }
    }

    @GetMapping("/categories/{id}/edit")
    public String showEditCategoryForm(@PathVariable Long id, Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        Optional<Category> categoryOpt = categoryService.findById(id);
        if (categoryOpt.isEmpty()) {
            return "redirect:/admin/categories";
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("category", categoryOpt.get());
        return "admin/edit-category";
    }

    @PostMapping("/categories/{id}/edit")
    public String updateCategory(@PathVariable Long id,
            @Valid @ModelAttribute("category") Category category,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "admin/edit-category";
        }

        try {
            category.setId(id);
            categoryService.updateCategory(category);
            redirectAttributes.addFlashAttribute("success", "Category updated successfully!");
            return "redirect:/admin/categories";
        } catch (Exception e) {
            model.addAttribute("error", "Error updating category: " + e.getMessage());
            return "admin/edit-category";
        }
    }

    @PostMapping("/categories/{id}/toggle-status")
    public String toggleCategoryStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.toggleCategoryStatus(id);
            redirectAttributes.addFlashAttribute("success", "Category status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating category status: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/tickets")
    public String listAllTickets(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long categoryId,
            Model model) {

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Ticket.Status statusEnum = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = Ticket.Status.valueOf(status);
            } catch (IllegalArgumentException e) {
                // Invalid status, ignore
            }
        }

        Ticket.Priority priorityEnum = null;
        if (priority != null && !priority.isEmpty()) {
            try {
                priorityEnum = Ticket.Priority.valueOf(priority);
            } catch (IllegalArgumentException e) {
                // Invalid priority, ignore
            }
        }

        Page<Ticket> tickets = ticketService.findTicketsWithFilters(
                statusEnum, priorityEnum, categoryId, search, pageable);

        model.addAttribute("user", currentUser);
        model.addAttribute("tickets", tickets);
        model.addAttribute("categories", categoryService.findActiveCategories());
        model.addAttribute("staffUsers", userService.findActiveUsersByRole(User.Role.STAFF));
        model.addAttribute("currentPage", page);
        model.addAttribute("search", search);
        model.addAttribute("status", status);
        model.addAttribute("priority", priority);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("statuses", Ticket.Status.values());
        model.addAttribute("priorities", Ticket.Priority.values());

        return "admin/tickets";
    }

    @PostMapping("/tickets/{id}/assign")
    public String assignTicket(@PathVariable Long id,
            @RequestParam Long staffId,
            RedirectAttributes redirectAttributes) {
        try {
            ticketService.assignTicket(id, staffId);
            redirectAttributes.addFlashAttribute("success", "Ticket assigned successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error assigning ticket: " + e.getMessage());
        }
        return "redirect:/admin/tickets";
    }

    @PostMapping("/tickets/{id}/status")
    public String updateTicketStatus(@PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {
        try {
            Ticket.Status statusEnum = Ticket.Status.valueOf(status);
            ticketService.updateTicketStatus(id, statusEnum);
            redirectAttributes.addFlashAttribute("success", "Ticket status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating ticket status: " + e.getMessage());
        }
        return "redirect:/admin/tickets";
    }

    @PostMapping("/tickets/{id}/delete")
    public String deleteTicket(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ticketService.deleteTicket(id);
            redirectAttributes.addFlashAttribute("success", "Ticket deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting ticket: " + e.getMessage());
        }
        return "redirect:/admin/tickets";
    }

    @GetMapping("/tickets/{id}/edit")
    public String showEditTicketForm(@PathVariable Long id, Model model) {
        Optional<Ticket> ticketOpt = ticketService.findById(id);
        User currentUser = userService.getCurrentUser();

        if (ticketOpt.isEmpty() || currentUser == null) {
            return "redirect:/admin/tickets";
        }

        Ticket ticket = ticketOpt.get();

        // Check if user can edit this ticket
        if (!ticketService.canUserEditTicket(ticket, currentUser)) {
            return "redirect:/tickets/" + id;
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("ticket", ticket);
        model.addAttribute("categories", categoryService.findActiveCategories());
        model.addAttribute("priorities", Ticket.Priority.values());
        model.addAttribute("statuses", Ticket.Status.values());

        return "admin/edit-ticket";
    }

    @PostMapping("/tickets/{id}/edit")
    public String updateTicket(@PathVariable Long id,
            @RequestParam Long categoryId,
            @ModelAttribute("ticket") Ticket ticket,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        User currentUser = userService.getCurrentUser();
        Optional<Ticket> existingTicketOpt = ticketService.findById(id);

        if (existingTicketOpt.isEmpty() || currentUser == null) {
            return "redirect:/admin/tickets";
        }

        Ticket existingTicket = existingTicketOpt.get();

        if (!ticketService.canUserEditTicket(existingTicket, currentUser)) {
            redirectAttributes.addFlashAttribute("error", "You cannot edit this ticket.");
            return "redirect:/tickets/" + id;
        }

        // Get and set category
        Optional<Category> categoryOpt = categoryService.findById(categoryId);
        if (categoryOpt.isEmpty()) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("ticket", existingTicket);
            model.addAttribute("error", "Invalid category selected.");
            model.addAttribute("categories", categoryService.findActiveCategories());
            model.addAttribute("priorities", Ticket.Priority.values());
            model.addAttribute("statuses", Ticket.Status.values());
            return "admin/edit-ticket";
        }

        // Manual validation for required fields
        if (ticket.getTitle() == null || ticket.getTitle().trim().length() < 5
                || ticket.getTitle().trim().length() > 200) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("ticket", existingTicket);
            model.addAttribute("error", "Title must be between 5 and 200 characters.");
            model.addAttribute("categories", categoryService.findActiveCategories());
            model.addAttribute("priorities", Ticket.Priority.values());
            model.addAttribute("statuses", Ticket.Status.values());
            return "admin/edit-ticket";
        }

        if (ticket.getDescription() == null || ticket.getDescription().trim().length() < 10
                || ticket.getDescription().trim().length() > 2000) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("ticket", existingTicket);
            model.addAttribute("error", "Description must be between 10 and 2000 characters.");
            model.addAttribute("categories", categoryService.findActiveCategories());
            model.addAttribute("priorities", Ticket.Priority.values());
            model.addAttribute("statuses", Ticket.Status.values());
            return "admin/edit-ticket";
        }

        if (ticket.getPriority() == null) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("ticket", existingTicket);
            model.addAttribute("error", "Priority is required.");
            model.addAttribute("categories", categoryService.findActiveCategories());
            model.addAttribute("priorities", Ticket.Priority.values());
            model.addAttribute("statuses", Ticket.Status.values());
            return "admin/edit-ticket";
        }

        if (ticket.getStatus() == null) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("ticket", existingTicket);
            model.addAttribute("error", "Status is required.");
            model.addAttribute("categories", categoryService.findActiveCategories());
            model.addAttribute("priorities", Ticket.Priority.values());
            model.addAttribute("statuses", Ticket.Status.values());
            return "admin/edit-ticket";
        }

        try {
            // Update allowed fields
            existingTicket.setTitle(ticket.getTitle().trim());
            existingTicket.setDescription(ticket.getDescription().trim());
            existingTicket.setPriority(ticket.getPriority());
            existingTicket.setCategory(categoryOpt.get());
            existingTicket.setContactEmail(ticket.getContactEmail());
            existingTicket.setContactPhone(ticket.getContactPhone());
            existingTicket.setUrgencyLevel(ticket.getUrgencyLevel());
            existingTicket.setStatus(ticket.getStatus());

            ticketService.updateTicket(existingTicket);
            redirectAttributes.addFlashAttribute("success", "Ticket updated successfully!");
            return "redirect:/tickets/" + id;
        } catch (Exception e) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("ticket", existingTicket);
            model.addAttribute("error", "Error updating ticket: " + e.getMessage());
            model.addAttribute("categories", categoryService.findActiveCategories());
            model.addAttribute("priorities", Ticket.Priority.values());
            model.addAttribute("statuses", Ticket.Status.values());
            return "admin/edit-ticket";
        }
    }
}
