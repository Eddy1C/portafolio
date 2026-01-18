package org.jrae.carwashito.web.mapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.dto.PrecioVehiculoDto;
import org.jrae.carwashito.persistence.entity.PrecioVehiculo;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class PrecioVehiculoMapperImpl implements PrecioVehiculoMapper {

    @Override
    public PrecioVehiculoDto toDto(PrecioVehiculo entity) {
        if ( entity == null ) {
            return null;
        }

        Long codigo = null;
        String typeVehicle = null;
        Double value = null;

        codigo = entity.getCodigoVehiculo();
        typeVehicle = entity.getTipoVehiculo();
        if ( entity.getValor() != null ) {
            value = entity.getValor().doubleValue();
        }

        PrecioVehiculoDto precioVehiculoDto = new PrecioVehiculoDto( codigo, typeVehicle, value );

        return precioVehiculoDto;
    }

    @Override
    public List<PrecioVehiculoDto> toDto(Iterable<PrecioVehiculo> entities) {
        if ( entities == null ) {
            return null;
        }

        List<PrecioVehiculoDto> list = new ArrayList<PrecioVehiculoDto>();
        for ( PrecioVehiculo precioVehiculo : entities ) {
            list.add( toDto( precioVehiculo ) );
        }

        return list;
    }

    @Override
    public PrecioVehiculo toEntity(PrecioVehiculoDto dto) {
        if ( dto == null ) {
            return null;
        }

        PrecioVehiculo precioVehiculo = new PrecioVehiculo();

        precioVehiculo.setCodigoVehiculo( dto.codigo() );
        precioVehiculo.setTipoVehiculo( dto.typeVehicle() );
        if ( dto.value() != null ) {
            precioVehiculo.setValor( BigDecimal.valueOf( dto.value() ) );
        }

        return precioVehiculo;
    }

    @Override
    public void updateEntityFromDto(PrecioVehiculoDto dto, PrecioVehiculo entity) {
        if ( dto == null ) {
            return;
        }

        entity.setCodigoVehiculo( dto.codigo() );
        entity.setTipoVehiculo( dto.typeVehicle() );
        if ( dto.value() != null ) {
            entity.setValor( BigDecimal.valueOf( dto.value() ) );
        }
        else {
            entity.setValor( null );
        }
    }
}
