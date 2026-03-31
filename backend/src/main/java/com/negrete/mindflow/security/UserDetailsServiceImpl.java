package com.negrete.mindflow.security;

import com.negrete.mindflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de UserDetailsService requerida por Spring Security.
 *
 * Spring Security llama a loadUserByUsername() para obtener el usuario
 * antes de validar credenciales. En MindFlow el "username" que usamos
 * internamente es el email (es el campo único que se usa para login).
 *
 * Devuelve un UserDetails de Spring
 * (org.springframework.security.core.userdetails.User)
 * construido a partir de nuestra entidad User de JPA, sin acoplar ambas.
 * El password se devuelve como el hash almacenado en la base de datos, y Spring
 * se encarga de verificarlo usando BCryptPasswordEncoder.
 * 
 * Nota: Si en el futuro se agregan roles o permisos, aquí es donde se deberían
 * mapear
 * a los authorities de Spring Security.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        com.negrete.mindflow.entity.User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con email: " + email));

        // Spring Security User builder:
        // - username → email (es el subject del JWT)
        // - password → password_hash (BCrypt, Spring lo verifica internamente)
        // - roles → por ahora todos son ROLE_USER (sin RBAC en S3)
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles("USER")
                .build();
    }
}