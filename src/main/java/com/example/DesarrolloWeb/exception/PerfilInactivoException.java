package com.example.DesarrolloWeb.exception;

import lombok.Getter;

@Getter
public class PerfilInactivoException extends RuntimeException {
    private final Long perfilId;
    private final String nombreExistente;

    public PerfilInactivoException(String mensaje, Long perfilId, String nombreExistente) {
        super(mensaje);
        this.perfilId = perfilId;
        this.nombreExistente = nombreExistente;
    }
}