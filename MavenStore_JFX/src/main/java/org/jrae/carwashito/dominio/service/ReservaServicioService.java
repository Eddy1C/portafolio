package org.jrae.carwashito.dominio.service;

import org.jrae.carwashito.dominio.dto.ModReservaServicioDto;
import org.jrae.carwashito.dominio.dto.ReservaServicioDto;
import org.jrae.carwashito.dominio.repository.ReservaServicioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservaServicioService {
    private final ReservaServicioRepository reservaServicioRepository;

    public ReservaServicioService(ReservaServicioRepository reservaServicioRepository){
        this.reservaServicioRepository = reservaServicioRepository;
    }

    public List<ReservaServicioDto> obtenerTodo(){
        return this.reservaServicioRepository.obtenerTodo();
    }

    public ReservaServicioDto obtenerReservaServicioPorCodigo(Long codigoReservaServicio){
        return this.reservaServicioRepository.obtenerReservaServicioPorCodigo(codigoReservaServicio);
    }

    public ReservaServicioDto guardarReservaServicio(ReservaServicioDto reservaServicioDto){
        return this.reservaServicioRepository.guardarReservaServicio(reservaServicioDto);
    }

    public ReservaServicioDto modificarReservaServicio(Long codigoReservaServicio, ModReservaServicioDto modReservaServicioDto) {
        return reservaServicioRepository.modificarReservaServicio(codigoReservaServicio, modReservaServicioDto);
    }

    public void eliminarReservaServicio(Long codigoReservaServicio){
        this.reservaServicioRepository.eliminarReservaServicio(codigoReservaServicio);
    }
}
