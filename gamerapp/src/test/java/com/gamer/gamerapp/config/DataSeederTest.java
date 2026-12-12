package com.gamer.gamerapp.config;

import com.gamer.gamerapp.model.User;
import com.gamer.gamerapp.repository.EventoRepository;
import com.gamer.gamerapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DataSeeder dataSeeder;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(dataSeeder, "adminPassword", UUID.randomUUID().toString());
        ReflectionTestUtils.setField(dataSeeder, "userPassword", UUID.randomUUID().toString());
        ReflectionTestUtils.setField(dataSeeder, "gamerPassword", UUID.randomUUID().toString());
    }

    @Test
    @DisplayName("Debe crear los 3 usuarios base, reparar usuarios sin roles y poblar 2 eventos cuando la BD está vacía")
    void run_BaseDatosVacia() {
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hash");

        User usuarioSinRol = new User();
        usuarioSinRol.setUsername("antiguo");
        usuarioSinRol.setRoles(Collections.emptySet());
        when(userRepository.findAll()).thenReturn(List.of(usuarioSinRol));
        when(eventoRepository.count()).thenReturn(0L);

        dataSeeder.run();

        verify(userRepository, times(3)).save(any(User.class));
        verify(userRepository, times(1)).saveAll(anyList());
        verify(eventoRepository, times(1)).saveAll(anyList());
    }

    @Test
    @DisplayName("No debe duplicar usuarios ni eventos si ya existen en la BD")
    void run_DatosYaExistentes() {
        when(userRepository.existsByUsername(anyString())).thenReturn(true);
        when(userRepository.findAll()).thenReturn(Collections.emptyList());
        when(eventoRepository.count()).thenReturn(2L);

        dataSeeder.run();

        verify(userRepository, never()).save(any(User.class));
        verify(userRepository, never()).saveAll(anyList());
        verify(eventoRepository, never()).saveAll(anyList());
    }
}