package com.koda.kodadesk.category.repositories;

import java.util.List;
import java.util.Optional;

import com.koda.kodadesk.category.models.Category;

public interface CategoryRepository {
    List<Category> findAll();

    Optional<Category> findById(long id);

    Category create(String name, String description);

    boolean insertIfAbsent(Category category);

    Optional<Category> update(Category category);

    boolean deleteById(long id);
}
