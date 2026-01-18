package org.jrae.carwashito.web.mapper;

import org.mapstruct.Named;
import org.jrae.carwashito.dominio.EstadoCliente;

public class EstadoClienteMapper {

    @Named("generarEstadoCliente")
    public static EstadoCliente generarEstadoCliente(String estado){
        if (estado == null) return null;
        return switch (estado.toUpperCase()){
            case "ACTIVO" -> EstadoCliente.ACTIVO;
            case "INACTIVO" -> EstadoCliente.INACTIVO;
            case "SUSPENDIDO" -> EstadoCliente.SUSPENDIDO;
            default -> null;
        };
    }

    @Named("generarEstadoClienteString")
    public static String generarEstadoClienteString(EstadoCliente estado){
        if (estado == null) return null;
        return switch (estado) {
            case ACTIVO -> "ACTIVO";
            case INACTIVO -> "INACTIVO";
            case SUSPENDIDO -> "SUSPENDIDO";
            default -> null;
        };
    }
}