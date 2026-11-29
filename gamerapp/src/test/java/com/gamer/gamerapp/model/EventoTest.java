package com.gamer.gamerapp.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventoTest {

    @Test
    @DisplayName("Debe retornar 0.0 si la lista de comentarios es vacía o null")
    void getPromedioValoracion_SinComentarios() {
        Evento evento = new Evento();
        assertEquals(0.0, evento.getPromedioValoracion());

        evento.setComentarios(null);
        assertEquals(0.0, evento.getPromedioValoracion());
    }

    @Test
    @DisplayName("Debe calcular correctamente el promedio de valoraciones")
    void getPromedioValoracion_ConComentarios() {
        Evento evento = new Evento();
        EventoComentario c1 = new EventoComentario();
        c1.setValoracion(5);

        EventoComentario c2 = new EventoComentario();
        c2.setValoracion(3);

        evento.setComentarios(List.of(c1, c2));

        assertEquals(4.0, evento.getPromedioValoracion());
    }
}