package org.jrae.carwashito.dominio.dto;

import jakarta.validation.constraints.NotNull;

public record ModReservaServicioDto(
        @NotNull(message = "El código del reserva es obligatorio")
        Long codigoReserva,
        @NotNull(message = "El código del servicio es obligatorio")
        Long codigoServicio
){
}
