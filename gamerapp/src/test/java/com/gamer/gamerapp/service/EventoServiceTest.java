package com.gamer.gamerapp.service;

import com.gamer.gamerapp.model.*;
import com.gamer.gamerapp.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventoServiceTest {

    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private EventoMediaRepository mediaRepository;

    @Mock
    private EventoComentarioRepository comentarioRepository;

    @Mock
    private EventoCompartidoRepository compartidoRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EventoService eventoService;

    private Evento eventoMock;
    private User userMock;

    @BeforeEach
    void setUp() {
        eventoMock = new Evento();
        eventoMock.setId(1L);
        eventoMock.setTitulo("Torneo Valorant Santiago");

        userMock = new User();
        userMock.setId(10L);
        userMock.setUsername("gamer1");
    }


    @Test
    @DisplayName("Debe listar todos los eventos existentes")
    void listarTodos_Exito() {
        when(eventoRepository.findAll()).thenReturn(List.of(eventoMock));

        List<Evento> resultado = eventoService.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals("Torneo Valorant Santiago", resultado.get(0).getTitulo());
        verify(eventoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Debe obtener un evento cuando el ID existe")
    void obtenerPorId_Exito() {
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(eventoMock));

        Evento resultado = eventoService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el ID del evento no existe")
    void obtenerPorId_NoEncontrado() {
        when(eventoRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> eventoService.obtenerPorId(99L));

        assertTrue(ex.getMessage().contains("Evento no encontrado con ID: 99"));
    }



    @Test
    @DisplayName("Debe agregar media correctamente con datos válidos y normalizar tipo/espacios")
    void agregarMedia_Exito() {
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(eventoMock));
        when(userRepository.findByUsername("gamer1")).thenReturn(Optional.of(userMock));
        when(mediaRepository.save(any(EventoMedia.class))).thenAnswer(inv -> inv.getArgument(0));

        EventoMedia resultado = eventoService.agregarMedia(
                1L, "  https://ejemplo.com/foto.jpg  ", " foto ", "  Final del torneo  ", "gamer1");

        assertNotNull(resultado);
        assertEquals("https://ejemplo.com/foto.jpg", resultado.getUrl());
        assertEquals("FOTO", resultado.getTipo());
        assertEquals("Final del torneo", resultado.getDescripcion());
        assertEquals(eventoMock, resultado.getEvento());
        assertEquals(userMock, resultado.getUsuario());
        verify(mediaRepository).save(any(EventoMedia.class));
    }

    @Test
    @DisplayName("Debe asignar descripción vacía si se envía null en media")
    void agregarMedia_DescripcionNull() {
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(eventoMock));
        when(userRepository.findByUsername("gamer1")).thenReturn(Optional.of(userMock));
        when(mediaRepository.save(any(EventoMedia.class))).thenAnswer(inv -> inv.getArgument(0));

        EventoMedia resultado = eventoService.agregarMedia(
                1L, "http://ejemplo.com/video.mp4", "VIDEO", null, "gamer1");

        assertEquals("", resultado.getDescripcion());
        assertEquals("VIDEO", resultado.getTipo());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("Debe fallar si la URL es vacía o solo espacios")
    void agregarMedia_UrlVacia(String urlInvalida) {
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.agregarMedia(1L, urlInvalida, "FOTO", "desc", "gamer1"));
        verifyNoInteractions(mediaRepository);
    }

    @Test
    @DisplayName("Debe fallar si la URL es null")
    void agregarMedia_UrlNull() {
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.agregarMedia(1L, null, "FOTO", "desc", "gamer1"));
    }

    @Test
    @DisplayName("Debe fallar si la URL no empieza con http:// o https://")
    void agregarMedia_UrlSinProtocolo() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> eventoService.agregarMedia(1L, "ftp://servidor.com/archivo.jpg", "FOTO", "desc", "gamer1"));
        assertTrue(ex.getMessage().contains("http:// o https://"));
    }

    @Test
    @DisplayName("Debe fallar si el tipo de media no es FOTO ni VIDEO o es null")
    void agregarMedia_TipoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.agregarMedia(1L, "https://ejemplo.com/a.gif", "GIF", "desc", "gamer1"));
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.agregarMedia(1L, "https://ejemplo.com/a.gif", null, "desc", "gamer1"));
    }

    @Test
    @DisplayName("Debe fallar si el usuario no existe al agregar media")
    void agregarMedia_UsuarioNoEncontrado() {
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(eventoMock));
        when(userRepository.findByUsername("fantasma")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> eventoService.agregarMedia(1L, "https://ejemplo.com/a.jpg", "FOTO", "desc", "fantasma"));
        assertTrue(ex.getMessage().contains("Usuario no encontrado"));
    }



    @Test
    @DisplayName("Debe agregar comentario y valoración válidos")
    void agregarComentario_Exito() {
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(eventoMock));
        when(userRepository.findByUsername("gamer1")).thenReturn(Optional.of(userMock));
        when(comentarioRepository.save(any(EventoComentario.class))).thenAnswer(inv -> inv.getArgument(0));

        EventoComentario resultado = eventoService.agregarComentario(1L, "  Excelente organización  ", 5, "gamer1");

        assertNotNull(resultado);
        assertEquals("Excelente organización", resultado.getContenido());
        assertEquals(5, resultado.getValoracion());
        assertEquals(eventoMock, resultado.getEvento());
        assertEquals(userMock, resultado.getUsuario());
    }

    @Test
    @DisplayName("Debe fallar si el contenido del comentario es null o vacío")
    void agregarComentario_ContenidoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.agregarComentario(1L, null, 4, "gamer1"));
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.agregarComentario(1L, "   ", 4, "gamer1"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 6, 10})
    @DisplayName("Debe fallar si la valoración está fuera del rango 1..5")
    void agregarComentario_ValoracionFueraDeRango(int valoracionInvalida) {
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.agregarComentario(1L, "Buen evento", valoracionInvalida, "gamer1"));
    }

    @Test
    @DisplayName("Debe fallar si la valoración es null")
    void agregarComentario_ValoracionNull() {
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.agregarComentario(1L, "Buen evento", null, "gamer1"));
    }



    @ParameterizedTest
    @CsvSource({
            "WEB, https://localhost:8443/eventos",
            "TWITTER, https://twitter.com/intent/tweet",
            "FACEBOOK, https://www.facebook.com/sharer/sharer.php",
            "WHATSAPP, https://api.whatsapp.com/send",
            "DISCORD, https://discord.com/channels/@me"
    })
    @DisplayName("Debe generar el enlace correcto para cada plataforma soportada")
    void compartirEvento_TodasLasPlataformas(String plataforma, String prefijoEsperado) {
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(eventoMock));
        when(userRepository.findByUsername("gamer1")).thenReturn(Optional.of(userMock));
        when(compartidoRepository.save(any(EventoCompartido.class))).thenAnswer(inv -> {
            EventoCompartido c = inv.getArgument(0);
            c.setId(50L);
            return c;
        });

        Map<String, Object> respuesta = eventoService.compartirEvento(1L, plataforma, "Vamos todos!", "gamer1");

        assertEquals(50L, respuesta.get("idCompartido"));
        assertEquals("Torneo Valorant Santiago", respuesta.get("evento"));
        assertEquals(plataforma, respuesta.get("plataforma"));
        assertEquals("Vamos todos!", respuesta.get("mensaje"));
        assertEquals("gamer1", respuesta.get("usuario"));
        assertTrue(respuesta.get("enlaceCompartir").toString().startsWith(prefijoEsperado));
    }

    @Test
    @DisplayName("Debe usar mensaje por defecto cuando el mensaje enviado es null o vacío")
    void compartirEvento_MensajePorDefecto() {
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(eventoMock));
        when(userRepository.findByUsername("gamer1")).thenReturn(Optional.of(userMock));
        when(compartidoRepository.save(any(EventoCompartido.class))).thenAnswer(inv -> {
            EventoCompartido c = inv.getArgument(0);
            c.setId(51L);
            return c;
        });

        Map<String, Object> respuestaNull = eventoService.compartirEvento(1L, "web", null, "gamer1");
        Map<String, Object> respuestaVacia = eventoService.compartirEvento(1L, "WEB", "   ", "gamer1");

        assertEquals("¡Mira este evento gamer: Torneo Valorant Santiago!", respuestaNull.get("mensaje"));
        assertEquals("¡Mira este evento gamer: Torneo Valorant Santiago!", respuestaVacia.get("mensaje"));
    }

    @Test
    @DisplayName("Debe fallar si la plataforma es null, vacía o no soportada")
    void compartirEvento_PlataformaInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.compartirEvento(1L, null, "hola", "gamer1"));
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.compartirEvento(1L, "  ", "hola", "gamer1"));
        assertThrows(IllegalArgumentException.class,
                () -> eventoService.compartirEvento(1L, "INSTAGRAM", "hola", "gamer1"));
    }
}