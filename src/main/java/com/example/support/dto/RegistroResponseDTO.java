package com.example.support.dto;

public class RegistroResponseDTO {
    private Long id;
    private String username;
    private String email;
    private String rol;
    private String mensaje;

    public RegistroResponseDTO(Long id, String username, String email, String rol, String mensaje) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.rol = rol;
        this.mensaje = mensaje;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
