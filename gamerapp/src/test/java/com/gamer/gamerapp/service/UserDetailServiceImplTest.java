package com.gamer.gamerapp.service;

import com.gamer.gamerapp.model.User;
import com.gamer.gamerapp.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    @DisplayName("Debe cargar UserDetails y normalizar roles agregando ROLE_ solo cuando falta")
    void loadUserByUsername_ExitoConRolesMixtos() {
        User user = new User();
        user.setUsername("gamer1");
        user.setPassword("$2a$10$passwordHasheado");
        user.setRoles(Set.of("USER", "ROLE_ADMIN"));

        when(userRepository.findByUsername("gamer1")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("gamer1");

        assertEquals("gamer1", details.getUsername());
        assertEquals("$2a$10$passwordHasheado", details.getPassword());
        assertEquals(2, details.getAuthorities().size());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    @DisplayName("Debe devolver lista vacía de authorities cuando roles es null")
    void loadUserByUsername_RolesNull() {
        User user = new User();
        user.setUsername("sinRoles");
        user.setPassword("pass");
        user.setRoles(null);

        when(userRepository.findByUsername("sinRoles")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("sinRoles");

        assertTrue(details.getAuthorities().isEmpty());
    }

    @Test
    @DisplayName("Debe lanzar UsernameNotFoundException si el usuario no existe")
    void loadUserByUsername_NoEncontrado() {
        when(userRepository.findByUsername("inexistente")).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("inexistente"));

        assertTrue(ex.getMessage().contains("Usuario no encontrado: inexistente"));
    }
}