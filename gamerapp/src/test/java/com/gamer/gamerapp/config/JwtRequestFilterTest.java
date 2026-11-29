package com.gamer.gamerapp.config;

import com.gamer.gamerapp.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.io.IOException;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtRequestFilterTest {

    @Mock
    private UserDetailsServiceImpl userDetailsService;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtRequestFilter jwtRequestFilter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Debe continuar la cadena sin autenticar cuando no hay header Authorization")
    void doFilterInternal_SinHeader() throws ServletException, IOException {
        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtUtil, userDetailsService);
    }

    @Test
    @DisplayName("Debe continuar sin autenticar cuando el header no empieza con 'Bearer '")
    void doFilterInternal_HeaderSinBearer() throws ServletException, IOException {
        request.addHeader("Authorization", "Basic dXNlcjpwYXNz");

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Debe autenticar en SecurityContext cuando el token JWT es válido")
    void doFilterInternal_TokenValido() throws ServletException, IOException {
        String token = "token.jwt.valido";
        UserDetails userDetails = new User("gamer1", "pass", Collections.emptyList());

        request.addHeader("Authorization", "Bearer " + token);
        when(jwtUtil.extractUsername(token)).thenReturn("gamer1");
        when(userDetailsService.loadUserByUsername("gamer1")).thenReturn(userDetails);
        when(jwtUtil.validateToken(token, userDetails)).thenReturn(true);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("gamer1", SecurityContextHolder.getContext().getAuthentication().getName());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("No debe autenticar si jwtUtil.validateToken retorna false")
    void doFilterInternal_TokenInvalido() throws ServletException, IOException {
        String token = "token.invalido";
        UserDetails userDetails = new User("gamer1", "pass", Collections.emptyList());

        request.addHeader("Authorization", "Bearer " + token);
        when(jwtUtil.extractUsername(token)).thenReturn("gamer1");
        when(userDetailsService.loadUserByUsername("gamer1")).thenReturn(userDetails);
        when(jwtUtil.validateToken(token, userDetails)).thenReturn(false);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Debe manejar excepción al extraer username de un token malformado sin romper el filtro")
    void doFilterInternal_ErrorAlExtraerUsername() throws ServletException, IOException {
        request.addHeader("Authorization", "Bearer token_corrupto");
        when(jwtUtil.extractUsername("token_corrupto")).thenThrow(new RuntimeException("JWT malformado"));

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Debe limpiar SecurityContext si el usuario del token no existe en BD")
    void doFilterInternal_UsuarioNoEncontrado() throws ServletException, IOException {
        String token = "token.fantasma";
        request.addHeader("Authorization", "Bearer " + token);
        when(jwtUtil.extractUsername(token)).thenReturn("fantasma");
        when(userDetailsService.loadUserByUsername("fantasma")).thenThrow(new UsernameNotFoundException("No existe"));

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}