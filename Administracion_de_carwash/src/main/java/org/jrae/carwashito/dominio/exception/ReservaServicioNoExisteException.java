package org.jrae.carwashito.dominio.exception;

public class ReservaServicioNoExisteException extends RuntimeException {
    public ReservaServicioNoExisteException(Long codigoReservaServicio) {
        super("La ASOCIACIÓN RESERVA-SERVICIO con codigo: " + codigoReservaServicio + " no existe en el sistema");
    }
}