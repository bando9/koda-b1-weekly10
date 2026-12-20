package com.koda.kodadesk.category.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodadesk.category.dtos.CategoryRequest;
import com.koda.kodadesk.category.dtos.CategoryResponse;
import com.koda.kodadesk.category.exceptions.CategoryNotFoundException;
import com.koda.kodadesk.category.models.Category;
import com.koda.kodadesk.category.services.CategoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@Validated
@RequestMapping("/api/categories")
@Tag(name = "Category", description = "Category management API")
@SecurityRequirement(name = "bearerAuth")
public class CategoryController {
    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    // get all
    @GetMapping
    @Operation(summary = "Get all categories")
    public ResponseEntity<List<CategoryResponse>> findAll() {
        var categories = service.findAll();
        var response = categories.stream().map(CategoryResponse::from).toList();
        return ResponseEntity.ok(response);
    }

    // get by id
    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<CategoryResponse> findById(
            @PathVariable long id) {
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.of(
                service.findById(id).map(CategoryResponse::from));

    }

    // create
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new category (ADMIN only)")
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        var category = service.create(request);

        URI location = UriComponentsBuilder
                .fromPath("/api/categories/{id}")
                .buildAndExpand(category.getId())
                .toUri();

        return ResponseEntity.created(location).body(CategoryResponse.from(category));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update category with ID (ADMIN only)")
    public ResponseEntity<CategoryResponse> update(
            @PathVariable("id") @Positive long id,
            @Valid @RequestBody CategoryRequest request) {
        Category updated = service.update(id, request);

        return ResponseEntity.ok(CategoryResponse.from(updated));
    }

    // delete
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete by id")
    public ResponseEntity<Void> delete(
            @PathVariable("id") @Positive long id) {
        boolean deleted = service.deletedById(id);

        if (!deleted) {
            throw new CategoryNotFoundException("category with id" + id + " not found");
        }

        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

}
