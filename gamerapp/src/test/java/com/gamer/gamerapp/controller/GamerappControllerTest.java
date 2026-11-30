package com.gamer.gamerapp.controller;

import com.gamer.gamerapp.model.User;
import com.gamer.gamerapp.service.EventoService;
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
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.Collections;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class GamerappControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @Mock
    private EventoService eventoService;

    @InjectMocks
    private GamerappController gamerappController;

    private Authentication authMock;

        @BeforeEach
            void setUp() {
                InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
                viewResolver.setPrefix("/templates/");
                viewResolver.setSuffix(".html");
        
                mockMvc = MockMvcBuilders.standaloneSetup(gamerappController)
                        .setViewResolvers(viewResolver)
                        .build();
                authMock = new UsernamePasswordAuthenticationToken("gamer1", null);
            }

    @Test
    @DisplayName("GET / y /home deben cargar la vista index")
    void index_Vistas() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
        mockMvc.perform(get("/home")).andExpect(status().isOk()).andExpect(view().name("index"));
    }

    @Test
    @DisplayName("GET /login debe cargar atributos error, logout y registrado según parámetros")
    void login_Parametros() throws Exception {
        mockMvc.perform(get("/login").param("error", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeExists("error"));

        mockMvc.perform(get("/login").param("logout", ""))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("msg"));

        mockMvc.perform(get("/login").param("registrado", ""))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("msg"));
    }

    @Test
    @DisplayName("GET y POST /registro deben mostrar formulario, redirigir en éxito y manejar errores")
    void registro_FlujoCompleto() throws Exception {
        mockMvc.perform(get("/registro"))
                .andExpect(status().isOk())
                .andExpect(view().name("registro"))
                .andExpect(model().attributeExists("user"));


        mockMvc.perform(post("/registro")
                        .param("username", "nuevoGamer")
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registrado"));


        doThrow(new IllegalArgumentException("Usuario duplicado")).when(userService).registrarUsuario(any(User.class));
        mockMvc.perform(post("/registro").param("username", "nuevoGamer"))
                .andExpect(status().isOk())
                .andExpect(view().name("registro"))
                .andExpect(model().attribute("error", "Usuario duplicado"));


        doThrow(new RuntimeException("Fallo BD")).when(userService).registrarUsuario(any(User.class));
        mockMvc.perform(post("/registro").param("username", "nuevoGamer"))
                .andExpect(status().isOk())
                .andExpect(view().name("registro"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    @DisplayName("GET /buscar, /eventos y /perfil deben retornar sus respectivas vistas Thymeleaf")
    void vistasEventosYPerfil() throws Exception {
        when(eventoService.listarTodos()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/buscar"))
                .andExpect(status().isOk())
                .andExpect(view().name("buscar"))
                .andExpect(model().attributeExists("eventos"));

        mockMvc.perform(get("/eventos"))
                .andExpect(status().isOk())
                .andExpect(view().name("eventos"))
                .andExpect(model().attributeExists("eventos"));

        mockMvc.perform(get("/perfil"))
                .andExpect(status().isOk())
                .andExpect(view().name("perfil"));
    }

    @Test
    @DisplayName("POST /eventos/{id}/media, comentarios y compartir deben redirigir a /eventos con flash attributes")
    void interaccionesWeb_ExitoYError() throws Exception {

        mockMvc.perform(post("/eventos/1/media")
                        .principal(authMock)
                        .param("url", "https://foto.com/1.jpg")
                        .param("tipo", "FOTO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/eventos"))
                .andExpect(flash().attributeExists("mensajeExito"));

        doThrow(new IllegalArgumentException("Error media")).when(eventoService)
                .agregarMedia(1L, "bad", "FOTO", null, "gamer1");
        mockMvc.perform(post("/eventos/1/media")
                        .principal(authMock)
                        .param("url", "bad")
                        .param("tipo", "FOTO"))
                .andExpect(flash().attribute("mensajeError", "Error media"));


        mockMvc.perform(post("/eventos/1/comentarios")
                        .principal(authMock)
                        .param("contenido", "Muy bueno")
                        .param("valoracion", "5"))
                .andExpect(redirectedUrl("/eventos"))
                .andExpect(flash().attributeExists("mensajeExito"));


        when(eventoService.compartirEvento(1L, "WEB", null, "gamer1"))
                .thenReturn(Map.of("plataforma", "WEB", "enlaceCompartir", "https://localhost:8443/eventos"));
        mockMvc.perform(post("/eventos/1/compartir")
                        .principal(authMock)
                        .param("plataforma", "WEB"))
                .andExpect(redirectedUrl("/eventos"))
                .andExpect(flash().attributeExists("mensajeExito"));
    }

    @Test
    @DisplayName("GET y POST /admin/usuarios deben cargar vista y procesar cambios de rol y eliminación")
    void adminUsuariosWeb_FlujoCompleto() throws Exception {
        when(userService.listarTodos()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/admin/usuarios").principal(authMock))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-usuarios"))
                .andExpect(model().attributeExists("usuarios", "usuarioActual"));

        User u = new User();
        u.setUsername("gamer2");
        u.setRoles(java.util.Set.of("USER", "ADMIN"));
        when(userService.alternarRolAdmin(2L, "gamer1")).thenReturn(u);

        mockMvc.perform(post("/admin/usuarios/2/rol").principal(authMock))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/usuarios"))
                .andExpect(flash().attributeExists("mensajeExito"));

        mockMvc.perform(post("/admin/usuarios/2/eliminar").principal(authMock))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/usuarios"))
                .andExpect(flash().attributeExists("mensajeExito"));
    }
}