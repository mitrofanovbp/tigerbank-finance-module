package com.mitrofanovbp.tigerbank.repo;

import com.mitrofanovbp.tigerbank.model.Category;
import com.mitrofanovbp.tigerbank.model.TransactionType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {
    Category save(Category category);
    Optional<Category> findById(UUID id);
    List<Category> findAll();
    List<Category> findByType(TransactionType type);
    void deleteById(UUID id);
    void deleteAll();
}
