package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.ClienteDto;
import org.jrae.carwashito.dominio.dto.ModClienteDto;
import org.jrae.carwashito.persistence.entity.ClienteEntity;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {EstadoClienteMapper.class})
public interface ClienteMapper {

    @Mapping(source = "nombre", target = "name")
    @Mapping(source = "apellido", target = "lastName")
    @Mapping(source = "apodo", target = "nickname")
    @Mapping(source = "contrasena", target = "password")
    @Mapping(source = "correo", target = "email")
    @Mapping(source = "telefono", target = "phoneNumber")
    @Mapping(source = "direccion", target = "address")
    @Mapping(source = "estado", target = "status", qualifiedByName = "generarEstadoCliente")
    public ClienteDto toDto(ClienteEntity entity);
    public List<ClienteDto> toDto(Iterable<ClienteEntity> entities);

    @InheritInverseConfiguration
    @Mapping(source = "status", target = "estado", qualifiedByName = "generarEstadoClienteString")
    ClienteEntity toEntity(ClienteDto dto);

    @Mapping(source = "name", target = "nombre")
    @Mapping(source = "lastName", target = "apellido")
    @Mapping(source = "nickname", target = "apodo")
    @Mapping(source = "password", target = "contrasena")
    @Mapping(source = "email", target = "correo")
    @Mapping(source = "phoneNumber", target = "telefono")
    @Mapping(source = "address", target = "direccion")
    @Mapping(source = "status", target = "estado", qualifiedByName = "generarEstadoClienteString")
    void updateEntityFromDto(ModClienteDto modClientesDto, @MappingTarget ClienteEntity entity);
}