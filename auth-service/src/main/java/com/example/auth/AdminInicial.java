package com.example.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import com.example.auth.service.HashService;

// Al arrancar crea la cuenta de administrador si no existe (el rol ADMIN no se puede elegir al registrarse)
@Component
public class AdminInicial implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HashService hashService;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@alba.cl") == null) {
            userRepository.save(new User(null, "admin@alba.cl", hashService.sha1("Admin123"), "ADMIN", null, null));
        }
    }
}
