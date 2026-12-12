package com.example.auth.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    // Uno de los 4 roles: ADMIN, DONANTE, VOLUNTARIO o EMPRESA
    @Column(nullable = false)
    private String role;

    // Recuperación de contraseña: código de 6 dígitos y hasta cuándo sirve (milisegundos)
    private String codigoRecuperacion;
    private Long codigoExpira;
}
