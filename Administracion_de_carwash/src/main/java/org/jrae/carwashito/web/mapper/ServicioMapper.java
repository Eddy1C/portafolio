package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.ModServicioDto;
import org.jrae.carwashito.dominio.dto.ServicioDto;
import org.jrae.carwashito.persistence.entity.ServicioEntity;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = EstadoServicioMapper.class)
public interface ServicioMapper {

    @Mapping(source = "nombre", target = "name")
    @Mapping(source = "descripcion", target = "description")
    @Mapping(source = "precio", target = "price")
    @Mapping(source = "estado", target = "status")
    ServicioDto toDto(ServicioEntity entity);

    List<ServicioDto> toDto(Iterable<ServicioEntity> entities);

    @InheritInverseConfiguration
    ServicioEntity toEntity(ServicioDto dto);

    @Mapping(source = "name", target = "nombre")
    @Mapping(source = "description", target = "descripcion")
    @Mapping(source = "price", target = "precio")
    @Mapping(source = "status", target = "estado")
    void updateEntityFromDto(ModServicioDto modServicioDto, @MappingTarget ServicioEntity entity);
}