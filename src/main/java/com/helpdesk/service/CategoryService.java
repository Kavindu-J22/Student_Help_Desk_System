package com.helpdesk.service;

import com.helpdesk.entity.Category;
import com.helpdesk.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public Category createCategory(Category category) {
        if (categoryRepository.existsByName(category.getName())) {
            throw new RuntimeException("Category name already exists");
        }
        return categoryRepository.save(category);
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    public Optional<Category> findByName(String name) {
        return categoryRepository.findByName(name);
    }

    public List<Category> findAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Category> findActiveCategories() {
        return categoryRepository.findByActiveTrue();
    }

    public Page<Category> findActiveCategories(Pageable pageable) {
        return categoryRepository.findByActiveTrue(pageable);
    }

    public Page<Category> searchActiveCategories(String search, Pageable pageable) {
        if (search == null || search.trim().isEmpty()) {
            return categoryRepository.findByActiveTrue(pageable);
        }
        return categoryRepository.findByActiveTrueAndSearchTerm(search.trim(), pageable);
    }

    public Category updateCategory(Category category) {
        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    public void toggleCategoryStatus(Long id) {
        Optional<Category> categoryOpt = categoryRepository.findById(id);
        if (categoryOpt.isPresent()) {
            Category category = categoryOpt.get();
            category.setActive(!category.isActive());
            categoryRepository.save(category);
        }
    }

    public List<Object[]> getCategoriesWithTicketCount() {
        return categoryRepository.findCategoriesWithTicketCount();
    }
}
