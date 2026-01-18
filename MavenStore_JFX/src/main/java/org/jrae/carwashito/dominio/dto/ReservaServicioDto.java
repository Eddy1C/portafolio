package org.jrae.carwashito.dominio.dto;

import jakarta.validation.constraints.NotNull;

public record ReservaServicioDto (
        Long codigoReservaServicio,
        Integer codigoReserva,
        @NotNull(message = "El código del servicio es obligatorio")
        Long codigoServicio
){
}
