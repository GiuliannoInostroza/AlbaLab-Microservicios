package com.example.auth.service;

import java.security.SecureRandom;
import java.util.List;

import com.example.auth.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.auth.repository.UserRepository;

@Service
public class UserService {

    // Roles que se pueden elegir al registrarse. ADMIN no: lo crea el sistema (AdminInicial)
    public static final List<String> ROLES_REGISTRO = List.of("DONANTE", "VOLUNTARIO", "EMPRESA");
    // El código de recuperación sirve 15 minutos
    private static final long DURACION_CODIGO_MS = 15 * 60 * 1000;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private HashService hashService;

    private final SecureRandom random = new SecureRandom();

    public String login (String email, String password) {
        User user = userRepository.findByEmail(email);

        if (user == null) return null;
        // compare SHA-1 hashes
        String hashedInput = hashService.sha1(password);
        if (!hashedInput.equals(user.getPassword())) return null;

        return jwtService.generateToken(email, user.getRole());
    }

    public String getRole(String email){
        User user = userRepository.findByEmail(email);
        return user.getRole();
    }

    public String register(String email, String password, String role) {
        User existing = userRepository.findByEmail(email);
        if (existing != null) {
            return "Usuario ya existe!";
        }

        User user = new User();
        user.setEmail(email);
        // store SHA-1 hash of the password
        user.setPassword(hashService.sha1(password));
        // Si el rol no viene o no es válido, queda como DONANTE
        user.setRole(ROLES_REGISTRO.contains(role) ? role : "DONANTE");

        userRepository.save(user);

        return "Usuario creado exitosamente!";
    }

    // Paso 1 de la recuperación: genera un código de 6 dígitos que vence en 15 minutos.
    // Devuelve null si el correo no está registrado.
    public String solicitarRecuperacion(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) return null;

        String codigo = String.format("%06d", random.nextInt(1_000_000));
        user.setCodigoRecuperacion(codigo);
        user.setCodigoExpira(System.currentTimeMillis() + DURACION_CODIGO_MS);
        userRepository.save(user);
        return codigo;
    }

    // Paso 2: si el código coincide y no ha vencido, guarda la nueva contraseña cifrada
    public boolean restablecerClave(String email, String codigo, String nuevaClave) {
        User user = userRepository.findByEmail(email);
        if (user == null || codigo == null || nuevaClave == null || nuevaClave.isBlank()) return false;
        if (!codigo.equals(user.getCodigoRecuperacion())) return false;
        if (user.getCodigoExpira() == null || user.getCodigoExpira() < System.currentTimeMillis()) return false;

        user.setPassword(hashService.sha1(nuevaClave));
        user.setCodigoRecuperacion(null);   // el código se usa una sola vez
        user.setCodigoExpira(null);
        userRepository.save(user);
        return true;
    }
}
