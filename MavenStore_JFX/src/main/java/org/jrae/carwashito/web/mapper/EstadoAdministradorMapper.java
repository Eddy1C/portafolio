package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.EstadoAdministrador;
import org.mapstruct.Named;

public class EstadoAdministradorMapper {

    @Named("generarEstadoAdministrador")
    public static EstadoAdministrador generarEstadoAdministrador(String estado){
        if (estado == null) return null;
        try {
            return EstadoAdministrador.valueOf(estado.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null; // O manejar con una excepción o un valor por defecto si es necesario
        }
    }

    @Named("generarEstadoAdministradorString")
    public static String generarEstadoAdministradorString(EstadoAdministrador estado){
        if (estado == null) return null;
        return estado.name();
    }
}