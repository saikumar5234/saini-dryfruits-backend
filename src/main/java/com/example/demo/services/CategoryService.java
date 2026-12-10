package com.example.demo.services;

import com.example.demo.model.Category;
import com.example.demo.model.Product;
import com.example.demo.Repository.CategoryRepository;
import com.example.demo.Repository.ProductRepository;
import com.sainidryfruits.exception.CategoryAlreadyExistsException;
import com.sainidryfruits.exception.CategoryNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    public Category createCategory(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }
        String trimmedName = name.trim();
        if (categoryRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new CategoryAlreadyExistsException(
                "Category with name '" + trimmedName + "' already exists");
        }
        Category category = new Category();
        category.setName(trimmedName);
        return categoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new CategoryNotFoundException(
                "Category with ID " + id + " not found"));
    }

    public Category updateCategory(Long id, String name) {
        Category category = getCategoryById(id);
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }
        String trimmedName = name.trim();
        Optional<Category> existing = categoryRepository.findByNameIgnoreCase(trimmedName);
        if (existing.isPresent() && !existing.get().getId().equals(id)) {
            throw new CategoryAlreadyExistsException(
                "Category with name '" + trimmedName + "' already exists");
        }
        category.setName(trimmedName);
        return categoryRepository.save(category);
    }

    /**
     * Resolve the new categoryIds format or the legacy single category string.
     * Missing/empty IDs are accepted only when a nonblank legacy category is supplied.
     */
    @Transactional(readOnly = true)
    public List<Category> resolveProductCategories(List<Long> categoryIds, String legacyCategory) {
        if (categoryIds != null) {
            if (categoryIds.isEmpty()) {
                throw new IllegalArgumentException("categoryIds must not be empty");
            }
            if (categoryIds.stream().anyMatch(Objects::isNull)) {
                throw new IllegalArgumentException("categoryIds contains an invalid id");
            }
            List<Long> distinctIds = categoryIds.stream().distinct().collect(Collectors.toList());
            List<Category> found = categoryRepository.findAllById(distinctIds);
            if (found.size() != distinctIds.size()) {
                throw new IllegalArgumentException("One or more categoryIds do not exist");
            }
            Map<Long, Category> byId = found.stream()
                .collect(Collectors.toMap(Category::getId, c -> c));
            return distinctIds.stream().map(byId::get).collect(Collectors.toList());
        }

        if (legacyCategory == null || legacyCategory.trim().isEmpty()) {
            throw new IllegalArgumentException("categoryIds is required");
        }
        Category category = categoryRepository.findByNameIgnoreCase(legacyCategory.trim())
            .orElseThrow(() -> new IllegalArgumentException(
                "Category does not exist: " + legacyCategory));
        return List.of(category);
    }

    /**
     * Delete only the category links. Products remain. Keep the legacy category
     * column synchronized to the first remaining category, or null.
     */
    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);

        List<Product> products = productRepository.findAll();
        for (Product product : products) {
            List<Category> current = product.getCategories();
            if (current != null && current.removeIf(c -> c.getId().equals(id))) {
                current.sort(Comparator.comparing(Category::getId));
                product.setCategories(current);
                product.setCategory(current.isEmpty() ? null : current.get(0).getName());
                productRepository.save(product);
            } else if (Objects.equals(product.getCategory(), category.getName())) {
                // Covers older products whose join-table migration was incomplete.
                List<Category> remaining = current == null ? new ArrayList<>() : new ArrayList<>(current);
                remaining.sort(Comparator.comparing(Category::getId));
                product.setCategory(remaining.isEmpty() ? null : remaining.get(0).getName());
                productRepository.save(product);
            }
        }

        categoryRepository.delete(category);
    }

    @Transactional(readOnly = true)
    public boolean categoryExists(String name) {
        return name != null && !name.trim().isEmpty()
            && categoryRepository.existsByNameIgnoreCase(name.trim());
    }
}
