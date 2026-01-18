package org.jrae.carwashito.web.mapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.EstadoServicio;
import org.jrae.carwashito.dominio.dto.ModServicioDto;
import org.jrae.carwashito.dominio.dto.ServicioDto;
import org.jrae.carwashito.persistence.entity.ServicioEntity;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class ServicioMapperImpl implements ServicioMapper {

    @Override
    public ServicioDto toDto(ServicioEntity entity) {
        if ( entity == null ) {
            return null;
        }

        String name = null;
        String description = null;
        Double price = null;
        EstadoServicio status = null;
        Long codigoServicio = null;

        name = entity.getNombre();
        description = entity.getDescripcion();
        if ( entity.getPrecio() != null ) {
            price = entity.getPrecio().doubleValue();
        }
        status = entity.getEstado();
        codigoServicio = entity.getCodigoServicio();

        ServicioDto servicioDto = new ServicioDto( codigoServicio, name, description, price, status );

        return servicioDto;
    }

    @Override
    public List<ServicioDto> toDto(Iterable<ServicioEntity> entities) {
        if ( entities == null ) {
            return null;
        }

        List<ServicioDto> list = new ArrayList<ServicioDto>();
        for ( ServicioEntity servicioEntity : entities ) {
            list.add( toDto( servicioEntity ) );
        }

        return list;
    }

    @Override
    public ServicioEntity toEntity(ServicioDto dto) {
        if ( dto == null ) {
            return null;
        }

        ServicioEntity servicioEntity = new ServicioEntity();

        servicioEntity.setNombre( dto.name() );
        servicioEntity.setDescripcion( dto.description() );
        if ( dto.price() != null ) {
            servicioEntity.setPrecio( BigDecimal.valueOf( dto.price() ) );
        }
        servicioEntity.setEstado( dto.status() );
        servicioEntity.setCodigoServicio( dto.codigoServicio() );

        return servicioEntity;
    }

    @Override
    public void updateEntityFromDto(ModServicioDto modServicioDto, ServicioEntity entity) {
        if ( modServicioDto == null ) {
            return;
        }

        entity.setNombre( modServicioDto.name() );
        entity.setDescripcion( modServicioDto.description() );
        if ( modServicioDto.price() != null ) {
            entity.setPrecio( BigDecimal.valueOf( modServicioDto.price() ) );
        }
        else {
            entity.setPrecio( null );
        }
        entity.setEstado( modServicioDto.status() );
    }
}
