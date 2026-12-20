package com.koda.kodadesk.category.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodadesk.category.models.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByCode(String code);

    boolean existsByCode(String code);

    @EntityGraph(attributePaths = { "supportTeam" })
    List<Category> findAllByIsActiveTrue();

    @EntityGraph(attributePaths = { "supportTeam" })
    Optional<Category> findWithSupportTeamById(Long id);

    // List<Category> findAll();

    // Category create(String name, String description);

    // boolean insertIfAbsent(Category category);

    // Optional<Category> update(Category category);

    // boolean deleteById(long id);
}
