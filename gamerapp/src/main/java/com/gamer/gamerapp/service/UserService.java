package com.gamer.gamerapp.service;

import com.gamer.gamerapp.model.User;
import com.gamer.gamerapp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registrarUsuario(User nuevoUsuario) {

        if (nuevoUsuario == null || 
            nuevoUsuario.getUsername() == null || nuevoUsuario.getUsername().trim().isEmpty() ||
            nuevoUsuario.getPassword() == null || nuevoUsuario.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario y la contraseña son obligatorios.");
        }

        String usernameLimpio = nuevoUsuario.getUsername().trim();

        if (userRepository.existsByUsername(usernameLimpio)) {
            throw new IllegalArgumentException("El nombre de usuario '" + usernameLimpio + "' ya está registrado.");
        }

        if (nuevoUsuario.getEmail() != null && !nuevoUsuario.getEmail().trim().isEmpty()) {
            if (userRepository.existsByEmail(nuevoUsuario.getEmail().trim())) {
                throw new IllegalArgumentException("El correo electrónico ya se encuentra registrado.");
            }
        }

        nuevoUsuario.setUsername(usernameLimpio);
        nuevoUsuario.setPassword(passwordEncoder.encode(nuevoUsuario.getPassword()));

        if (nuevoUsuario.getRoles() == null || nuevoUsuario.getRoles().isEmpty()) {
            nuevoUsuario.setRoles(new HashSet<>(Set.of("USER")));
        }
        
        userRepository.save(nuevoUsuario);
    }



    public List<User> listarTodos() {
        return userRepository.findAll();
    }

    @Transactional
    public User alternarRolAdmin(Long userId, String adminActualUsername) {
        User usuario = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + userId));

        if (usuario.getUsername().equals(adminActualUsername)) {
            throw new IllegalArgumentException("No puedes modificar tus propios permisos de administrador.");
        }

        Set<String> rolesActuales = usuario.getRoles() != null
                ? new HashSet<>(usuario.getRoles())
                : new HashSet<>(Set.of("USER"));

        if (rolesActuales.contains("ADMIN")) {
            rolesActuales.remove("ADMIN");
            if (rolesActuales.isEmpty()) {
                rolesActuales.add("USER");
            }
        } else {
            rolesActuales.add("ADMIN");
        }

        usuario.setRoles(rolesActuales);
        return userRepository.save(usuario);
    }

    @Transactional
    public void eliminarUsuario(Long userId, String adminActualUsername) {
        User usuario = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + userId));

        if (usuario.getUsername().equals(adminActualUsername)) {
            throw new IllegalArgumentException("No puedes eliminar tu propia cuenta de administrador.");
        }

        userRepository.delete(usuario);
    }
}