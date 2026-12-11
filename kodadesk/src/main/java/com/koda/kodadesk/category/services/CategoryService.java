package com.koda.kodadesk.category.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.koda.kodadesk.category.dtos.CategoryRequest;
import com.koda.kodadesk.category.exceptions.CategoryNotFoundException;
import com.koda.kodadesk.category.exceptions.DuplicateCategoryException;
import com.koda.kodadesk.category.models.Category;
import com.koda.kodadesk.category.repositories.CategoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository repository;

    public List<Category> findAll() {
        return repository.findAll();
    }

    public Optional<Category> findById(long id) {
        validateId(id);
        return repository.findById(id);
    }

    public Category create(CategoryRequest request) {
        String normalizedName = normalizedString(request.name());
        String normalizedDesc = normalizedString(request.description());

        return repository.create(normalizedName, normalizedDesc);

    }

    public Optional<Category> update(
            long id,
            CategoryRequest request) {
        validateId(id);

        Category existing = repository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("category not found with ID" + id));

        if (request.name() == existing.name()) {
            throw new DuplicateCategoryException("category with name '" + request.name() + "' was existing");
        }

        Category replacement = new Category(id, request.name(), request.description(), existing.CreatedAt());

        return repository.update(replacement);
    }

    public boolean deletedById(long id) {
        validateId(id);

        return repository.deleteById(id);
    }

    // *Helper
    public void validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID cannot under zero");
        }
    }

    public String normalizedString(String string) {
        return string == null ? null : string.strip();
    }

}
