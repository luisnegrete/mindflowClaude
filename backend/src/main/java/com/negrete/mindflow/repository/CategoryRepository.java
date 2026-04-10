package com.negrete.mindflow.repository;

import com.negrete.mindflow.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    /** Devuelve las categorías del sistema (user_id IS NULL). */
    List<Category> findByUserIdIsNull();
}