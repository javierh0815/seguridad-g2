package com.gamer.gamerapp.controller;

import com.gamer.gamerapp.model.User;
import com.gamer.gamerapp.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


import java.util.Map;

@RestController
@RequestMapping("/api/admin/usuarios")
public class AdminRestController {

    private final UserService userService;

    public AdminRestController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<?> listarUsuarios() {
        var usuarios = userService.listarTodos().stream()
                .map(this::mapearUsuarioSeguro)
                .toList();
        return ResponseEntity.ok(usuarios);
    }

    @PatchMapping("/{id}/rol")
    public ResponseEntity<?> alternarRolAdmin(@PathVariable Long id, Authentication authentication) {
        try {
            User actualizado = userService.alternarRolAdmin(id, authentication.getName());
            return ResponseEntity.ok(mapearUsuarioSeguro(actualizado));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Operación no permitida", "message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id, Authentication authentication) {
        try {
            userService.eliminarUsuario(id, authentication.getName());
            return ResponseEntity.ok(Map.of("message", "Usuario eliminado correctamente."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Operación no permitida", "message", e.getMessage()));
        }
    }

    private Map<String, Object> mapearUsuarioSeguro(User u) {
        return Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "email", u.getEmail() != null ? u.getEmail() : "",
                "roles", u.getRoles()
        );
    }
}