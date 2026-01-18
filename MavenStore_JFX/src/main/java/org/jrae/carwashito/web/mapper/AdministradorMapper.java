package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.AdministradorDto;
import org.jrae.carwashito.dominio.dto.ModAdministradorDto;
import org.jrae.carwashito.persistence.entity.AdministradorEntity;

import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {EstadoAdministradorMapper.class}) // Añadir dependencia
public interface AdministradorMapper {

    @Mapping(source = "nombre", target = "name")
    @Mapping(source = "apellido", target = "lastName")
    @Mapping(source = "correo", target = "email")
    @Mapping(source = "contrasena", target = "password")
    @Mapping(source = "telefono", target = "phoneNumber")
    @Mapping(source = "estado", target = "status", qualifiedByName = "generarEstadoAdministrador") // Mapeo de Entity a DTO
    public AdministradorDto toDto(AdministradorEntity entity);
    public List<AdministradorDto> toDto(Iterable<AdministradorEntity> entities);

    @InheritInverseConfiguration
    @Mapping(source = "status", target = "estado", qualifiedByName = "generarEstadoAdministradorString") // Mapeo de DTO a Entity
    AdministradorEntity toEntity(AdministradorDto dto);

    @Mapping(source = "status", target = "estado", qualifiedByName = "generarEstadoAdministradorString") // Mapeo de ModDto a Entity
    void updateEntityFromDto(ModAdministradorDto modAdministradorDto, @MappingTarget AdministradorEntity entity);
}