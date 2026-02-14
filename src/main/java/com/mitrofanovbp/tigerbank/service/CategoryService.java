package com.mitrofanovbp.tigerbank.service;

import com.mitrofanovbp.tigerbank.model.Category;
import com.mitrofanovbp.tigerbank.model.TransactionType;
import com.mitrofanovbp.tigerbank.repo.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public final class CategoryService {
    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    public Category create(TransactionType type, String name) {
        Category c = Category.create(type, name);
        return categories.save(c);
    }

    public Category rename(UUID id, String newName) {
        Category c = categories.findById(id).orElseThrow(() -> new IllegalArgumentException("Category not found: " + id));
        c.setName(newName);
        return categories.save(c);
    }

    public List<Category> list() {
        return categories.findAll();
    }

    public List<Category> listByType(TransactionType type) {
        return categories.findByType(type);
    }

    public Category get(UUID id) {
        return categories.findById(id).orElseThrow(() -> new IllegalArgumentException("Category not found: " + id));
    }

    public void delete(UUID id) {
        categories.deleteById(id);
    }
}
