package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.ModReservaServicioDto;
import org.jrae.carwashito.dominio.dto.ReservaServicioDto;
import org.jrae.carwashito.persistence.entity.ReservaServicioEntity;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReservaServicioMapper {
    @Mapping(source = "codigoReservaServicio", target = "codigoReservaServicio")
    @Mapping(source = "reserva.codigoReserva", target = "codigoReserva")
    @Mapping(source = "servicio.codigoServicio", target = "codigoServicio")
    public ReservaServicioDto toDto(ReservaServicioEntity entity);

    public List<ReservaServicioDto> toDto(Iterable<ReservaServicioEntity> entities);

    @InheritInverseConfiguration
    ReservaServicioEntity toEntity(ReservaServicioDto dto);

    @Mapping(target = "codigoReservaServicio", ignore = true)
    @Mapping(source = "codigoReserva", target = "reserva.codigoReserva")
    @Mapping(source = "codigoServicio", target = "servicio.codigoServicio")
    void updateEntityFromDto(ModReservaServicioDto modReservaServicioDto, @MappingTarget ReservaServicioEntity entity);
}