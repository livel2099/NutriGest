package com.nutrigest.model;

import java.time.LocalDateTime;

public class Usuario {
    private Integer id;
    private String username;
    private String passwordHash;
    private Role rol;
    private String nombre;
    private String apellido;      // <-- agregado
    private LocalDateTime creadoEn;

    // Enum de roles
    public enum Role { 
        NUTRICIONISTA, 
        ASISTENTE, 
        ADMIN, 
        SECRETARIO 
    }

    public Usuario() {}

    public Usuario(Integer id, String username, String passwordHash, Role rol, String nombre, String apellido) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.nombre = nombre;
        this.apellido = apellido;     // <-- inicializado
        this.creadoEn = LocalDateTime.now(); // opcional: inicializa la fecha de creación
    }

    // Getters y setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Role getRol() { return rol; }
    public void setRol(Role rol) { this.rol = rol; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }  // <-- agregado
    public void setApellido(String apellido) { this.apellido = apellido; }  // <-- agregado

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}

