package com.negrete.mindflow.repository;

import com.negrete.mindflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad User.
 *
 * Spring Data genera automáticamente las queries a partir
 * de los nombres de los métodos (derived queries).
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    // Usado en login: buscar por email (credencial principal)
    Optional<User> findByEmail(String email);

    // Validaciones en registro: evitar duplicados
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}