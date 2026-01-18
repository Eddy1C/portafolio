package org.jrae.carwashito.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.EstadoServicio;
import org.jrae.carwashito.dominio.dto.ServicioDto;
import org.jrae.carwashito.web.view.ServicioView;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class ServicioViewMapperImpl implements ServicioViewMapper {

    @Override
    public ServicioView fromDto(ServicioDto dto) {
        if ( dto == null ) {
            return null;
        }

        ServicioView servicioView = new ServicioView();

        servicioView.setCodigoServicio( dto.codigoServicio() );
        servicioView.setName( dto.name() );
        servicioView.setDescription( dto.description() );
        servicioView.setPrice( dto.price() );
        servicioView.setStatus( dto.status() );

        return servicioView;
    }

    @Override
    public List<ServicioView> fromDto(Iterable<ServicioDto> dtos) {
        if ( dtos == null ) {
            return null;
        }

        List<ServicioView> list = new ArrayList<ServicioView>();
        for ( ServicioDto servicioDto : dtos ) {
            list.add( fromDto( servicioDto ) );
        }

        return list;
    }

    @Override
    public ServicioDto toDto(ServicioView view) {
        if ( view == null ) {
            return null;
        }

        Long codigoServicio = null;
        String name = null;
        String description = null;
        Double price = null;
        EstadoServicio status = null;

        codigoServicio = view.getCodigoServicio();
        name = view.getName();
        description = view.getDescription();
        price = view.getPrice();
        status = view.getStatus();

        ServicioDto servicioDto = new ServicioDto( codigoServicio, name, description, price, status );

        return servicioDto;
    }
}
