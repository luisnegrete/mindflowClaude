package com.negrete.mindflow.dto.category;

import com.negrete.mindflow.entity.Category;

public record CategoryResponse(
        Integer categoryId,
        String name,
        String colorCode) {

    public static CategoryResponse from(Category c) {
        return new CategoryResponse(c.getCategoryId(), c.getName(), c.getColorCode());
    }
}