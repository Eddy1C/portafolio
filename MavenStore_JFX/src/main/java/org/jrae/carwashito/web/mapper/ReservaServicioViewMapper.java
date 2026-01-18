package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.ReservaServicioDto;
import org.jrae.carwashito.web.view.ReservaServicioView;
import org.jrae.carwashito.web.view.ReservaView;
import org.jrae.carwashito.web.view.ServicioView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ReservaViewMapper.class, ServicioMapper.class})
public interface ReservaServicioViewMapper {
    default ReservaServicioView fromDto(ReservaServicioDto dto, ReservaView reservaView, ServicioView servicioView) {
        ReservaServicioView view = fromDto(dto);
        view.setReserva(reservaView);
        view.setServicio(servicioView);
        return view;
    }

    ReservaServicioView fromDto(ReservaServicioDto dto);
    List<ReservaServicioView> fromDto(Iterable<ReservaServicioDto> dtos);

    @Mapping(source = "reserva.codigoReserva", target = "codigoReserva")
    @Mapping(source = "servicio.codigoServicio", target = "codigoServicio")
    ReservaServicioDto toDto(ReservaServicioView view);
}
