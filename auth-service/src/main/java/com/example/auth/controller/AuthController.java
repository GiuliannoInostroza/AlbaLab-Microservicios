package com.example.auth.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.auth.service.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    // Devuelve el token y el rol: {"status": "ok", "token": "...", "role": "DONANTE"}
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");
        String token = userService.login(email, password);

        Map<String, String> resp = new HashMap<>();
        if (token == null) {
            resp.put("status", "error");
            resp.put("token", "");
        } else {
            resp.put("status", "ok");
            resp.put("token", token);
            resp.put("role", userService.getRole(email));
        }
        return resp;
    }

    // Cuerpo: {"email": "...", "password": "...", "role": "DONANTE" | "VOLUNTARIO" | "EMPRESA"}
    @PostMapping("/register")
    public Map<String, String> register(@RequestBody Map<String, String> request) {
        String resultado = userService.register(request.get("email"), request.get("password"), request.get("role"));

        Map<String, String> resp = new HashMap<>();
        resp.put("message", resultado);
        return resp;
    }

    // Recuperar contraseña, paso 1: {"email": "..."}. No hay servidor de correo, así que el código
    // se devuelve en la respuesta y la app lo muestra en una notificación (simula el correo)
    @PostMapping("/recuperar")
    public Map<String, String> recuperar(@RequestBody Map<String, String> request) {
        String codigo = userService.solicitarRecuperacion(request.get("email"));

        Map<String, String> resp = new HashMap<>();
        resp.put("status", codigo == null ? "error" : "ok");
        resp.put("codigo", codigo == null ? "" : codigo);
        return resp;
    }

    // Recuperar contraseña, paso 2: {"email": "...", "codigo": "123456", "password": "nueva"}
    @PostMapping("/restablecer")
    public Map<String, String> restablecer(@RequestBody Map<String, String> request) {
        boolean ok = userService.restablecerClave(request.get("email"), request.get("codigo"), request.get("password"));

        Map<String, String> resp = new HashMap<>();
        resp.put("status", ok ? "ok" : "error");
        return resp;
    }
}
