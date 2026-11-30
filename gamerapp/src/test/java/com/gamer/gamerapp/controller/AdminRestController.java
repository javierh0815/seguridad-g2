package com.gamer.gamerapp.controller;

import com.gamer.gamerapp.model.User;
import com.gamer.gamerapp.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private AdminRestController adminRestController;

    private Authentication adminAuth;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminRestController).build();
        adminAuth = new UsernamePasswordAuthenticationToken("admin", null);
    }

    @Test
    @DisplayName("GET /api/admin/usuarios debe listar usuarios sin exponer contraseñas")
    void listarUsuarios_Exito() throws Exception {
        User u = new User();
        u.setId(1L);
        u.setUsername("gamer1");
        u.setPassword("secretHash");
        u.setEmail("gamer1@gamerapp.cl");
        u.setRoles(Set.of("USER"));

        when(userService.listarTodos()).thenReturn(List.of(u));

        mockMvc.perform(get("/api/admin/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("gamer1"))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    @DisplayName("PATCH /api/admin/usuarios/{id}/rol debe alternar rol o retornar 400 si es el mismo admin")
    void alternarRolAdmin_ExitoYError() throws Exception {
        User actualizado = new User();
        actualizado.setId(2L);
        actualizado.setUsername("gamer2");
        actualizado.setRoles(Set.of("USER", "ADMIN"));

        when(userService.alternarRolAdmin(2L, "admin")).thenReturn(actualizado);
        when(userService.alternarRolAdmin(1L, "admin"))
                .thenThrow(new IllegalArgumentException("No puedes modificar tus propios permisos"));

        mockMvc.perform(patch("/api/admin/usuarios/2/rol").principal(adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("gamer2"));

        mockMvc.perform(patch("/api/admin/usuarios/1/rol").principal(adminAuth))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Operación no permitida"));
    }

    @Test
    @DisplayName("DELETE /api/admin/usuarios/{id} debe eliminar usuario o retornar 400")
    void eliminarUsuario_ExitoYError() throws Exception {
        doNothing().when(userService).eliminarUsuario(2L, "admin");
        doThrow(new IllegalArgumentException("No puedes eliminar tu propia cuenta"))
                .when(userService).eliminarUsuario(1L, "admin");

        mockMvc.perform(delete("/api/admin/usuarios/2").principal(adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Usuario eliminado correctamente."));

        mockMvc.perform(delete("/api/admin/usuarios/1").principal(adminAuth))
                .andExpect(status().isBadRequest());
    }
}