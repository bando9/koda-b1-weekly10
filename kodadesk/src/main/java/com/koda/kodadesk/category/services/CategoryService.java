package com.koda.kodadesk.category.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.category.dtos.CategoryRequest;
import com.koda.kodadesk.category.exceptions.CategoryNotFoundException;
import com.koda.kodadesk.category.models.Category;
import com.koda.kodadesk.category.repositories.CategoryRepository;
import com.koda.kodadesk.common.aspect.TrackExecutionTime;
import com.koda.kodadesk.supportTeam.models.SupportTeam;
import com.koda.kodadesk.supportTeam.repositories.SupportTeamRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final SupportTeamRepository supportTeamRepository;

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Optional<Category> findById(long id) {
        validateId(id);
        return categoryRepository.findById(id);
    }

    @Transactional
    public Category create(CategoryRequest request) {
        String normalizedCode = normalizedString(request.code()).toUpperCase();
        String normalizedName = normalizedString(request.name());
        String normalizedDesc = normalizedString(request.description());

        if (categoryRepository.existsByCode(normalizedCode)) {
            throw new IllegalArgumentException("Category code already exists: " + normalizedCode);
        }

        SupportTeam supportTeam = supportTeamRepository.findById(request.supportTeamId())
                .orElseThrow(() -> new CategoryNotFoundException(
                        "Support team not found with id: " + request.supportTeamId()));

        if (!supportTeam.isActive()) {
            throw new IllegalStateException("Cannot assign category to an inactive support team");
        }

        Category category = new Category(
                supportTeam,
                normalizedCode,
                normalizedName,
                normalizedDesc);

        return categoryRepository.save(category);
    }

    @Transactional
    public Category update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findWithSupportTeamById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + id));

        SupportTeam supportTeam = supportTeamRepository.findById(request.supportTeamId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Support team not found with id: " + request.supportTeamId()));

        if (!supportTeam.isActive()) {
            throw new IllegalStateException("Cannot assign category to an inactive support team");
        }

        // Dirty Checking otomatis meng-update ke DB saat transaksi commit
        category.updateDetails(
                supportTeam,
                normalizedString(request.name()),
                normalizedString(request.description()));

        return category;
    }

    @TrackExecutionTime
    @Transactional
    public boolean deletedById(long id) {
        validateId(id);

        return categoryRepository.findById(id)
                .map(category -> {
                    categoryRepository.delete(category);
                    return true;
                }).orElse(false);

        // return categoryRepository.deleteById(id);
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
