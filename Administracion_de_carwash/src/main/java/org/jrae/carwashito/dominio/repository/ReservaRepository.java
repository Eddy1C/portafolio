package org.jrae.carwashito.dominio.repository;

import org.jrae.carwashito.dominio.dto.ReservaDto;
import org.jrae.carwashito.web.view.ReservaView;

import java.time.LocalDate;
import java.util.List;

public interface ReservaRepository {
    List<ReservaDto> obtenerTodo();
    ReservaDto obtenerReservaPorCodigo(Long codigo);
    ReservaDto guardarReserva(ReservaDto reservaDto);
    ReservaDto modificarReserva(Long codigo, ReservaDto modReservaDto);
    void eliminarReserva(Long codigo);

        // NUEVO MÉTODO
    ReservaDto obtenerReservaActivaPorCliente(Long codigoCliente);
    void guardarReservaDesdeView(ReservaView reservaView);
    List<ReservaView> obtenerPorEmpleadoYFecha(Long codigo, LocalDate fecha);
    List<ReservaDto> obtenerPorCliente(Long clientId);

}

