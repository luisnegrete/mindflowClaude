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
 * - findByEmail: se usa en el proceso de login para obtener el usuario por su
 * email.
 * - existsByEmail y existsByUsername: se usan en el proceso de registro para
 * verificar
 * que no existan usuarios con el mismo email o username, evitando duplicados.
 * Al extender JpaRepository, esta interfaz hereda métodos CRUD básicos como
 * save, findById, findAll, deleteById, etc., lo que facilita la gestión de los
 * usuarios en la base de datos sin necesidad de escribir implementaciones
 * manuales.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    // Usado en login: buscar por email (credencial principal)
    Optional<User> findByEmail(String email);

    // Validaciones en registro: evitar duplicados
    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}