package com.koda.kodadesk.category.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.koda.kodadesk.category.dtos.CreateCategoryRequest;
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

    public Category create(CreateCategoryRequest request) {
        String normalizedName = normalizedString(request.name());
        String normalizedDesc = normalizedString(request.description());

        return repository.create(normalizedName, normalizedDesc);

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
