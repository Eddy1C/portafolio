package org.jrae.carwashito.dominio.repository;

import org.jrae.carwashito.dominio.dto.ModServicioDto;
import org.jrae.carwashito.dominio.dto.ServicioDto;

import java.util.List;

public interface ServicioRepository {
    List<ServicioDto> obtenerTodo();
    ServicioDto obtenerServicioPorCodigo(Long codigoServicio);
    ServicioDto guardarServicio(ServicioDto servicioDto);
    ServicioDto modificarServicio(Long codigoServicio, ModServicioDto modServicioDto);
    void eliminarServicio(Long codigoServicio);
}
