package org.jrae.carwashito.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.dto.ReservaServicioDto;
import org.jrae.carwashito.web.view.ReservaServicioView;
import org.jrae.carwashito.web.view.ReservaView;
import org.jrae.carwashito.web.view.ServicioView;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class ReservaServicioViewMapperImpl implements ReservaServicioViewMapper {

    @Override
    public ReservaServicioView fromDto(ReservaServicioDto dto) {
        if ( dto == null ) {
            return null;
        }

        ReservaServicioView reservaServicioView = new ReservaServicioView();

        if ( dto.codigoReserva() != null ) {
            reservaServicioView.setCodigoReserva( dto.codigoReserva().longValue() );
        }
        reservaServicioView.setCodigoServicio( dto.codigoServicio() );
        reservaServicioView.setCodigoReservaServicio( dto.codigoReservaServicio() );

        return reservaServicioView;
    }

    @Override
    public List<ReservaServicioView> fromDto(Iterable<ReservaServicioDto> dtos) {
        if ( dtos == null ) {
            return null;
        }

        List<ReservaServicioView> list = new ArrayList<ReservaServicioView>();
        for ( ReservaServicioDto reservaServicioDto : dtos ) {
            list.add( fromDto( reservaServicioDto ) );
        }

        return list;
    }

    @Override
    public ReservaServicioDto toDto(ReservaServicioView view) {
        if ( view == null ) {
            return null;
        }

        Integer codigoReserva = null;
        Long codigoServicio = null;
        Long codigoReservaServicio = null;

        Long codigoReserva1 = viewReservaCodigoReserva( view );
        if ( codigoReserva1 != null ) {
            codigoReserva = codigoReserva1.intValue();
        }
        codigoServicio = viewServicioCodigoServicio( view );
        codigoReservaServicio = view.getCodigoReservaServicio();

        ReservaServicioDto reservaServicioDto = new ReservaServicioDto( codigoReservaServicio, codigoReserva, codigoServicio );

        return reservaServicioDto;
    }

    private Long viewReservaCodigoReserva(ReservaServicioView reservaServicioView) {
        ReservaView reserva = reservaServicioView.getReserva();
        if ( reserva == null ) {
            return null;
        }
        return reserva.getCodigoReserva();
    }

    private Long viewServicioCodigoServicio(ReservaServicioView reservaServicioView) {
        ServicioView servicio = reservaServicioView.getServicio();
        if ( servicio == null ) {
            return null;
        }
        return servicio.getCodigoServicio();
    }
}
