package org.jrae.carwashito.dominio.repository;

import org.jrae.carwashito.dominio.dto.ModReservaServicioDto;
import org.jrae.carwashito.dominio.dto.ReservaServicioDto;

import java.util.List;

public interface ReservaServicioRepository {
    List<ReservaServicioDto> obtenerTodo();
    ReservaServicioDto obtenerReservaServicioPorCodigo(Long codigoReservaServicio);
    ReservaServicioDto guardarReservaServicio(ReservaServicioDto reservaServicioDto);
    ReservaServicioDto modificarReservaServicio(Long codigoReservaServicio, ModReservaServicioDto modReservaServicioDto);
    void eliminarReservaServicio(Long codigoReservaServicio);
}
