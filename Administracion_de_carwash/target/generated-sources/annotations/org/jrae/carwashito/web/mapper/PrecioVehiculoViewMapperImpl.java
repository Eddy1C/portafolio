package org.jrae.carwashito.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.dto.PrecioVehiculoDto;
import org.jrae.carwashito.web.view.PrecioVehiculoView;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class PrecioVehiculoViewMapperImpl implements PrecioVehiculoViewMapper {

    @Override
    public PrecioVehiculoView fromDto(PrecioVehiculoDto dto) {
        if ( dto == null ) {
            return null;
        }

        PrecioVehiculoView precioVehiculoView = new PrecioVehiculoView();

        precioVehiculoView.setCodigoVehiculo( dto.codigo() );
        precioVehiculoView.setTipoVehiculo( dto.typeVehicle() );
        precioVehiculoView.setValor( dto.value() );

        return precioVehiculoView;
    }

    @Override
    public List<PrecioVehiculoView> fromDto(Iterable<PrecioVehiculoDto> dtos) {
        if ( dtos == null ) {
            return null;
        }

        List<PrecioVehiculoView> list = new ArrayList<PrecioVehiculoView>();
        for ( PrecioVehiculoDto precioVehiculoDto : dtos ) {
            list.add( fromDto( precioVehiculoDto ) );
        }

        return list;
    }

    @Override
    public PrecioVehiculoDto toDto(PrecioVehiculoView view) {
        if ( view == null ) {
            return null;
        }

        Long codigo = null;
        String typeVehicle = null;
        Double value = null;

        codigo = view.getCodigoVehiculo();
        typeVehicle = view.getTipoVehiculo();
        value = view.getValor();

        PrecioVehiculoDto precioVehiculoDto = new PrecioVehiculoDto( codigo, typeVehicle, value );

        return precioVehiculoDto;
    }
}
