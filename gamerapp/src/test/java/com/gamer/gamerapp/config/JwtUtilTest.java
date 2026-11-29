package com.gamer.gamerapp.config;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // Clave válida de más de 32 caracteres (256 bits)
        ReflectionTestUtils.setField(jwtUtil, "secret", "ClaveSecretaSuperSeguraParaPruebasUnitarias2026!");
        ReflectionTestUtils.setField(jwtUtil, "jwtExpiration", 3600000L); // 1 hora
        jwtUtil.init();

        userDetails = new User("gamer1", "pass", Collections.emptyList());
    }

    @Test
    @DisplayName("Debe fallar init() si jwt.secret es null, vacío o menor a 32 caracteres")
    void init_ValidacionesClaveSecreta() {
        JwtUtil utilSinClave = new JwtUtil();
        assertThrows(IllegalStateException.class, utilSinClave::init);

        ReflectionTestUtils.setField(utilSinClave, "secret", "   ");
        assertThrows(IllegalStateException.class, utilSinClave::init);

        ReflectionTestUtils.setField(utilSinClave, "secret", "clave_corta_123");
        IllegalStateException ex = assertThrows(IllegalStateException.class, utilSinClave::init);
        assertTrue(ex.getMessage().contains("al menos 32 caracteres"));
    }

    @Test
    @DisplayName("Debe generar un token válido y extraer correctamente username y expiración")
    void generateAndExtract_Exito() {
        String token = jwtUtil.generateToken(userDetails);

        assertNotNull(token);
        assertEquals("gamer1", jwtUtil.extractUsername(token));
        assertTrue(jwtUtil.extractExpiration(token).after(new Date()));
        assertTrue(jwtUtil.validateToken(token, userDetails));
    }

    @Test
    @DisplayName("Debe retornar false en validateToken si el usuario del token no coincide")
    void validateToken_UsuarioDistinto() {
        String token = jwtUtil.generateToken(userDetails);
        UserDetails otroUsuario = new User("gamer2", "pass", Collections.emptyList());

        assertFalse(jwtUtil.validateToken(token, otroUsuario));
    }

    @Test
    @DisplayName("Debe lanzar ExpiredJwtException cuando el token ya expiró")
    void validateToken_Expirado() {
        ReflectionTestUtils.setField(jwtUtil, "jwtExpiration", -1000L); // Expirado hace 1 segundo
        String tokenExpirado = jwtUtil.generateToken(userDetails);

        assertThrows(ExpiredJwtException.class, () -> jwtUtil.validateToken(tokenExpirado, userDetails));
    }
}