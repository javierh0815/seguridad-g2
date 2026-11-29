package com.gamer.gamerapp.service;

import com.gamer.gamerapp.model.User;
import com.gamer.gamerapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User usuarioValido;

    @BeforeEach
    void setUp() {
        usuarioValido = new User();
        usuarioValido.setUsername("  gamerPro  ");
        usuarioValido.setPassword("claveSegura123");
        usuarioValido.setEmail("  gamer@correo.cl  ");
    }

    @Test
    @DisplayName("Debe registrar un usuario válido, codificar su contraseña y asignar rol USER por defecto")
    void registrarUsuario_ExitoConRolPorDefecto() {
        when(userRepository.existsByUsername("gamerPro")).thenReturn(false);
        when(userRepository.existsByEmail("gamer@correo.cl")).thenReturn(false);
        when(passwordEncoder.encode("claveSegura123")).thenReturn("$2a$10$hashSimulado");

        userService.registrarUsuario(usuarioValido);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User guardado = userCaptor.getValue();
        assertEquals("gamerPro", guardado.getUsername());
        assertEquals("$2a$10$hashSimulado", guardado.getPassword());
        assertEquals(Set.of("USER"), guardado.getRoles());
    }

    @Test
    @DisplayName("Debe conservar los roles si el usuario ya trae roles asignados y permitir email null o vacío")
    void registrarUsuario_ConRolesPersonalizadosYSinEmail() {
        usuarioValido.setRoles(Set.of("ADMIN"));
        usuarioValido.setEmail(null);

        when(userRepository.existsByUsername("gamerPro")).thenReturn(false);
        when(passwordEncoder.encode("claveSegura123")).thenReturn("$2a$10$hashAdmin");

        userService.registrarUsuario(usuarioValido);

        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository).save(usuarioValido);
        assertEquals(Set.of("ADMIN"), usuarioValido.getRoles());
    }

    @Test
    @DisplayName("Debe omitir validación de email si viene en blanco")
    void registrarUsuario_EmailEnBlanco() {
        usuarioValido.setEmail("   ");
        when(userRepository.existsByUsername("gamerPro")).thenReturn(false);
        when(passwordEncoder.encode("claveSegura123")).thenReturn("$2a$10$hash");

        userService.registrarUsuario(usuarioValido);

        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository).save(usuarioValido);
    }

    @Test
    @DisplayName("Debe lanzar excepción si el objeto usuario, username o password son nulos o vacíos")
    void registrarUsuario_DatosObligatoriosFaltantes() {
        assertThrows(IllegalArgumentException.class, () -> userService.registrarUsuario(null));

        User sinUsername = new User();
        sinUsername.setPassword("1234");
        assertThrows(IllegalArgumentException.class, () -> userService.registrarUsuario(sinUsername));

        User usernameVacio = new User();
        usernameVacio.setUsername("   ");
        usernameVacio.setPassword("1234");
        assertThrows(IllegalArgumentException.class, () -> userService.registrarUsuario(usernameVacio));

        User sinPassword = new User();
        sinPassword.setUsername("gamer1");
        assertThrows(IllegalArgumentException.class, () -> userService.registrarUsuario(sinPassword));

        User passwordVacio = new User();
        passwordVacio.setUsername("gamer1");
        passwordVacio.setPassword("   ");
        assertThrows(IllegalArgumentException.class, () -> userService.registrarUsuario(passwordVacio));

        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("Debe lanzar excepción si el username ya existe")
    void registrarUsuario_UsernameDuplicado() {
        when(userRepository.existsByUsername("gamerPro")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.registrarUsuario(usuarioValido));

        assertTrue(ex.getMessage().contains("ya está registrado"));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar excepción si el email ya se encuentra registrado")
    void registrarUsuario_EmailDuplicado() {
        when(userRepository.existsByUsername("gamerPro")).thenReturn(false);
        when(userRepository.existsByEmail("gamer@correo.cl")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.registrarUsuario(usuarioValido));

        assertTrue(ex.getMessage().contains("correo electrónico ya se encuentra registrado"));
        verify(userRepository, never()).save(any());
    }
}