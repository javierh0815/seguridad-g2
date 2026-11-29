package com.gamer.gamerapp.repository;

import com.gamer.gamerapp.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class GamerappRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private EventoMediaRepository mediaRepository;

    @Autowired
    private EventoComentarioRepository comentarioRepository;

    @Autowired
    private EventoCompartidoRepository compartidoRepository;

    private User userGuardado;
    private Evento eventoGuardado;

    @BeforeEach
    void setUp() {
        User u = new User();
        u.setUsername("oracleGamer");
        u.setPassword("hashedPass");
        u.setEmail("oracle@gamerapp.cl");
        u.setRoles(Set.of("USER"));
        userGuardado = userRepository.save(u);

        Evento e = new Evento();
        e.setTitulo("Torneo Oracle Sim");
        e.setModalidad("Online");
        e.setDescripcion("Desc");
        e.setVideojuego("Valorant");
        e.setFechaHora("2026-12-01");
        e.setUbicacionOEnlace("https://twitch.tv/test");
        e.setOrganizador("Org");
        e.setRequisitos("Req");
        e.setInscripcion("Gratis");
        e.setImagenPortada("https://img.com/cover.jpg");
        eventoGuardado = eventoRepository.save(e);
    }

    @Test
    @DisplayName("UserRepository: debe buscar por username y validar existencia de username/email")
    void userRepository_Consultas() {
        Optional<User> encontrado = userRepository.findByUsername("oracleGamer");
        assertTrue(encontrado.isPresent());
        assertEquals("oracle@gamerapp.cl", encontrado.get().getEmail());

        assertTrue(userRepository.existsByUsername("oracleGamer"));
        assertFalse(userRepository.existsByUsername("inexistente"));
        assertTrue(userRepository.existsByEmail("oracle@gamerapp.cl"));
        assertFalse(userRepository.existsByEmail("otro@gamerapp.cl"));
    }

    @Test
    @DisplayName("Media, Comentario y Compartido Repositories: deben filtrar correctamente por eventoId")
    void eventoRelaciones_FindByEventoId() {
        EventoMedia media = new EventoMedia();
        media.setUrl("https://img.com/1.jpg");
        media.setTipo("FOTO");
        media.setEvento(eventoGuardado);
        media.setUsuario(userGuardado);
        mediaRepository.save(media);

        EventoComentario comentario = new EventoComentario();
        comentario.setContenido("Excelente");
        comentario.setValoracion(5);
        comentario.setEvento(eventoGuardado);
        comentario.setUsuario(userGuardado);
        comentarioRepository.save(comentario);

        EventoCompartido compartido = new EventoCompartido();
        compartido.setPlataforma("DISCORD");
        compartido.setMensaje("Vamos!");
        compartido.setEvento(eventoGuardado);
        compartido.setUsuario(userGuardado);
        compartidoRepository.save(compartido);

        List<EventoMedia> medias = mediaRepository.findByEventoId(eventoGuardado.getId());
        List<EventoComentario> comentarios = comentarioRepository.findByEventoId(eventoGuardado.getId());
        List<EventoCompartido> compartidos = compartidoRepository.findByEventoId(eventoGuardado.getId());

        assertEquals(1, medias.size());
        assertEquals("FOTO", medias.get(0).getTipo());
        assertEquals(1, comentarios.size());
        assertEquals(5, comentarios.get(0).getValoracion());
        assertEquals(1, compartidos.size());
        assertEquals("DISCORD", compartidos.get(0).getPlataforma());
    }
}