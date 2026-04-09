package com.negrete.mindflow.controller;

import com.negrete.mindflow.dto.category.CategoryResponse;
import com.negrete.mindflow.service.CategoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para categorías del sistema.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Categorías disponibles para clasificar tareas")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "Listar categorías del sistema")
    public ResponseEntity<List<CategoryResponse>> list(
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(categoryService.getSystemCategories());
    }
}