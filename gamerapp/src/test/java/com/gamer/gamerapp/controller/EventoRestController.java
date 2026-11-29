package com.gamer.gamerapp.controller;

import com.gamer.gamerapp.model.Evento;
import com.gamer.gamerapp.model.EventoComentario;
import com.gamer.gamerapp.model.EventoMedia;
import com.gamer.gamerapp.service.EventoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EventoRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private EventoService eventoService;

    @InjectMocks
    private EventoRestController eventoRestController;

    private Authentication authMock;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(eventoRestController).build();
        authMock = new UsernamePasswordAuthenticationToken("gamer1", null);
    }

    @Test
    @DisplayName("GET /api/eventos debe devolver lista de eventos")
    void listarEventos_Exito() throws Exception {
        Evento e = new Evento();
        e.setId(1L);
        e.setTitulo("Torneo LoL");
        when(eventoService.listarTodos()).thenReturn(List.of(e));

        mockMvc.perform(get("/api/eventos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Torneo LoL"));
    }

    @Test
    @DisplayName("GET /api/eventos/{id} debe devolver 200 o 404 si no existe")
    void obtenerEvento_ExitoYNotFound() throws Exception {
        Evento e = new Evento();
        e.setId(1L);
        when(eventoService.obtenerPorId(1L)).thenReturn(e);
        when(eventoService.obtenerPorId(99L)).thenThrow(new IllegalArgumentException("No encontrado"));

        mockMvc.perform(get("/api/eventos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(get("/api/eventos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No encontrado"));
    }

    @Test
    @DisplayName("POST /api/eventos/{id}/media debe crear media (201), validar cuerpo nulo (400) y errores de negocio (400)")
    void agregarMedia_TodosLosCasos() throws Exception {
        EventoMedia media = new EventoMedia();
        media.setUrl("https://img.com/1.jpg");
        media.setTipo("FOTO");

        when(eventoService.agregarMedia(1L, "https://img.com/1.jpg", "FOTO", "desc", "gamer1"))
                .thenReturn(media);

        mockMvc.perform(post("/api/eventos/1/media")
                        .principal(authMock)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://img.com/1.jpg\",\"tipo\":\"FOTO\",\"descripcion\":\"desc\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("FOTO"));

        // Sin cuerpo JSON
        mockMvc.perform(post("/api/eventos/1/media")
                        .principal(authMock)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        // Error de validación del servicio
        when(eventoService.agregarMedia(1L, "invalida", "FOTO", null, "gamer1"))
                .thenThrow(new IllegalArgumentException("URL inválida"));

        mockMvc.perform(post("/api/eventos/1/media")
                        .principal(authMock)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"invalida\",\"tipo\":\"FOTO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validación fallida"));
    }

    @Test
    @DisplayName("POST /api/eventos/{id}/comentarios debe crear comentario (201) y manejar errores (400)")
    void agregarComentario_TodosLosCasos() throws Exception {
        EventoComentario comentario = new EventoComentario();
        comentario.setContenido("Genial");
        comentario.setValoracion(5);

        when(eventoService.agregarComentario(1L, "Genial", 5, "gamer1")).thenReturn(comentario);

        mockMvc.perform(post("/api/eventos/1/comentarios")
                        .principal(authMock)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contenido\":\"Genial\",\"valoracion\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valoracion").value(5));

        mockMvc.perform(post("/api/eventos/1/comentarios")
                        .principal(authMock)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/eventos/{id}/compartir debe retornar 201 con enlace y manejar errores (400)")
    void compartirEvento_TodosLosCasos() throws Exception {
        when(eventoService.compartirEvento(1L, "TWITTER", "Hola", "gamer1"))
                .thenReturn(Map.of("plataforma", "TWITTER", "enlaceCompartir", "https://twitter.com/..."));

        mockMvc.perform(post("/api/eventos/1/compartir")
                        .principal(authMock)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"plataforma\":\"TWITTER\",\"mensaje\":\"Hola\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plataforma").value("TWITTER"));

        mockMvc.perform(post("/api/eventos/1/compartir")
                        .principal(authMock)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}