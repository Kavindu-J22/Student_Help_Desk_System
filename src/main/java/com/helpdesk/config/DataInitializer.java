package com.helpdesk.config;

import com.helpdesk.entity.Category;
import com.helpdesk.entity.User;
import com.helpdesk.service.CategoryService;
import com.helpdesk.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeDefaultData();
    }

    private void initializeDefaultData() {
        // Create default admin user
        if (!userService.findByUsername("admin").isPresent()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@helpdesk.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("System");
            admin.setLastName("Administrator");
            admin.setRole(User.Role.ADMIN);
            admin.setEnabled(true);
            userService.updateUser(admin);
            System.out.println("Default admin user created: admin/admin123");
        }

        // Create default staff user
        if (!userService.findByUsername("staff").isPresent()) {
            User staff = new User();
            staff.setUsername("staff");
            staff.setEmail("staff@helpdesk.com");
            staff.setPassword(passwordEncoder.encode("staff123"));
            staff.setFirstName("Help Desk");
            staff.setLastName("Staff");
            staff.setRole(User.Role.STAFF);
            staff.setEnabled(true);
            userService.updateUser(staff);
            System.out.println("Default staff user created: staff/staff123");
        }

        // Create default student user
        if (!userService.findByUsername("student").isPresent()) {
            User student = new User();
            student.setUsername("student");
            student.setEmail("student@helpdesk.com");
            student.setPassword(passwordEncoder.encode("student123"));
            student.setFirstName("Test");
            student.setLastName("Student");
            student.setRole(User.Role.STUDENT);
            student.setEnabled(true);
            userService.updateUser(student);
            System.out.println("Default student user created: student/student123");
        }

        // Create default categories
        createDefaultCategories();
    }

    private void createDefaultCategories() {
        String[] categoryNames = {
            "Technical Support",
            "Account Issues",
            "Course Registration",
            "Payment Problems",
            "System Access",
            "General Inquiry"
        };

        String[] categoryDescriptions = {
            "Technical issues with software, hardware, or system functionality",
            "Problems related to user accounts, login, or profile management",
            "Issues with course enrollment, scheduling, or registration process",
            "Payment processing, billing, or financial transaction problems",
            "Access issues to systems, platforms, or restricted areas",
            "General questions and inquiries not covered by other categories"
        };

        for (int i = 0; i < categoryNames.length; i++) {
            if (!categoryService.findByName(categoryNames[i]).isPresent()) {
                Category category = new Category();
                category.setName(categoryNames[i]);
                category.setDescription(categoryDescriptions[i]);
                category.setActive(true);
                categoryService.createCategory(category);
                System.out.println("Created category: " + categoryNames[i]);
            }
        }
    }
}
