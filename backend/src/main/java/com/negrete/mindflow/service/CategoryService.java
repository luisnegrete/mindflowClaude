package com.negrete.mindflow.service;

import com.negrete.mindflow.dto.category.CategoryResponse;
import com.negrete.mindflow.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<CategoryResponse> getSystemCategories() {
        return categoryRepository.findByUserIdIsNull().stream()
                .map(CategoryResponse::from)
                .toList();
    }
}