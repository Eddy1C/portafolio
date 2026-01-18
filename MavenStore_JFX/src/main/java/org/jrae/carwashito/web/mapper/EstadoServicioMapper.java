package org.jrae.carwashito.web.mapper;

import org.mapstruct.Named;
import org.jrae.carwashito.dominio.EstadoServicio;

public class EstadoServicioMapper {

    @Named("generarEstadoServicio")
    public static EstadoServicio generarEstadoServicio(String estado){
        if (estado == null) return null;
        return switch (estado.toUpperCase()){
            case "DISPONIBLE" -> EstadoServicio.DISPONIBLE;
            case "INDISPONIBLE" -> EstadoServicio.INDISPONIBLE;
            default -> null;
        };
    }

    @Named("generarEstadoServicioString")
    public static String generarEstadoServicioString(EstadoServicio estado){
        if (estado == null) return null;
        return switch (estado){
            case DISPONIBLE -> "DISPONIBLE";
            case INDISPONIBLE -> "INDISPONIBLE";
        };
    }
}