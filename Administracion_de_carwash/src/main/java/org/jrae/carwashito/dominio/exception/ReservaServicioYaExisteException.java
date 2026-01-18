package org.jrae.carwashito.dominio.exception;

public class ReservaServicioYaExisteException extends RuntimeException {
    public ReservaServicioYaExisteException(String identificador) {
        super("La ASOCIACIÓN RESERVA-SERVICIO con identificador: " + identificador + " ya existe en el sistema");
    }
}