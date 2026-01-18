package org.jrae.carwashito.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.dto.ModReservaServicioDto;
import org.jrae.carwashito.dominio.dto.ReservaServicioDto;
import org.jrae.carwashito.persistence.entity.ReservaEntity;
import org.jrae.carwashito.persistence.entity.ReservaServicioEntity;
import org.jrae.carwashito.persistence.entity.ServicioEntity;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class ReservaServicioMapperImpl implements ReservaServicioMapper {

    @Override
    public ReservaServicioDto toDto(ReservaServicioEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Long codigoReservaServicio = null;
        Integer codigoReserva = null;
        Long codigoServicio = null;

        codigoReservaServicio = entity.getCodigoReservaServicio();
        Long codigoReserva1 = entityReservaCodigoReserva( entity );
        if ( codigoReserva1 != null ) {
            codigoReserva = codigoReserva1.intValue();
        }
        codigoServicio = entityServicioCodigoServicio( entity );

        ReservaServicioDto reservaServicioDto = new ReservaServicioDto( codigoReservaServicio, codigoReserva, codigoServicio );

        return reservaServicioDto;
    }

    @Override
    public List<ReservaServicioDto> toDto(Iterable<ReservaServicioEntity> entities) {
        if ( entities == null ) {
            return null;
        }

        List<ReservaServicioDto> list = new ArrayList<ReservaServicioDto>();
        for ( ReservaServicioEntity reservaServicioEntity : entities ) {
            list.add( toDto( reservaServicioEntity ) );
        }

        return list;
    }

    @Override
    public ReservaServicioEntity toEntity(ReservaServicioDto dto) {
        if ( dto == null ) {
            return null;
        }

        ReservaServicioEntity reservaServicioEntity = new ReservaServicioEntity();

        reservaServicioEntity.setReserva( reservaServicioDtoToReservaEntity( dto ) );
        reservaServicioEntity.setServicio( reservaServicioDtoToServicioEntity( dto ) );
        reservaServicioEntity.setCodigoReservaServicio( dto.codigoReservaServicio() );

        return reservaServicioEntity;
    }

    @Override
    public void updateEntityFromDto(ModReservaServicioDto modReservaServicioDto, ReservaServicioEntity entity) {
        if ( modReservaServicioDto == null ) {
            return;
        }

        if ( entity.getReserva() == null ) {
            entity.setReserva( new ReservaEntity() );
        }
        modReservaServicioDtoToReservaEntity( modReservaServicioDto, entity.getReserva() );
        if ( entity.getServicio() == null ) {
            entity.setServicio( new ServicioEntity() );
        }
        modReservaServicioDtoToServicioEntity( modReservaServicioDto, entity.getServicio() );
    }

    private Long entityReservaCodigoReserva(ReservaServicioEntity reservaServicioEntity) {
        ReservaEntity reserva = reservaServicioEntity.getReserva();
        if ( reserva == null ) {
            return null;
        }
        return reserva.getCodigoReserva();
    }

    private Long entityServicioCodigoServicio(ReservaServicioEntity reservaServicioEntity) {
        ServicioEntity servicio = reservaServicioEntity.getServicio();
        if ( servicio == null ) {
            return null;
        }
        return servicio.getCodigoServicio();
    }

    protected ReservaEntity reservaServicioDtoToReservaEntity(ReservaServicioDto reservaServicioDto) {
        if ( reservaServicioDto == null ) {
            return null;
        }

        ReservaEntity reservaEntity = new ReservaEntity();

        if ( reservaServicioDto.codigoReserva() != null ) {
            reservaEntity.setCodigoReserva( reservaServicioDto.codigoReserva().longValue() );
        }

        return reservaEntity;
    }

    protected ServicioEntity reservaServicioDtoToServicioEntity(ReservaServicioDto reservaServicioDto) {
        if ( reservaServicioDto == null ) {
            return null;
        }

        ServicioEntity servicioEntity = new ServicioEntity();

        servicioEntity.setCodigoServicio( reservaServicioDto.codigoServicio() );

        return servicioEntity;
    }

    protected void modReservaServicioDtoToReservaEntity(ModReservaServicioDto modReservaServicioDto, ReservaEntity mappingTarget) {
        if ( modReservaServicioDto == null ) {
            return;
        }

        mappingTarget.setCodigoReserva( modReservaServicioDto.codigoReserva() );
    }

    protected void modReservaServicioDtoToServicioEntity(ModReservaServicioDto modReservaServicioDto, ServicioEntity mappingTarget) {
        if ( modReservaServicioDto == null ) {
            return;
        }

        mappingTarget.setCodigoServicio( modReservaServicioDto.codigoServicio() );
    }
}
