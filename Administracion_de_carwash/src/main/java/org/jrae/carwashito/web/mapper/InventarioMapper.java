package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.InventarioDto;
import org.jrae.carwashito.dominio.dto.ModInventarioDto;
import org.jrae.carwashito.persistence.entity.InventarioEntity;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventarioMapper {
    @Mapping(source = "codigoInventario", target = "inventoryId")
    @Mapping(source = "costo", target = "cost")
    @Mapping(source = "nombre", target = "name")
    @Mapping(source = "fechaCaducidad", target = "expirationDate")
    @Mapping(source = "stock", target = "stock")
    @Mapping(source = "administrador.codigoAdministrador", target = "administratorId")
    @Mapping(source = "proveedor.codigoProveedor", target = "providerId")
    InventarioDto toDto(InventarioEntity entity);

    List<InventarioDto> toDto(Iterable<InventarioEntity> entities);

    @InheritInverseConfiguration
    InventarioEntity toEntity(InventarioDto inventarioDto);

    @Mapping(source = "cost", target = "costo")
    @Mapping(source = "name", target = "nombre")
    @Mapping(source = "expirationDate", target = "fechaCaducidad")
    @Mapping(source = "stock", target = "stock")
    void modificarEntityFromDto(ModInventarioDto modInventarioDto, @MappingTarget InventarioEntity inventarioEntity);

    // Nuevo método para actualizar una entidad existente desde InventarioDto
    @Mapping(source = "cost", target = "costo")
    @Mapping(source = "name", target = "nombre")
    @Mapping(source = "expirationDate", target = "fechaCaducidad")
    @Mapping(source = "stock", target = "stock")
    @Mapping(source = "administratorId", target = "administrador.codigoAdministrador")
    @Mapping(source = "providerId", target = "proveedor.codigoProveedor")
    @Mapping(target = "codigoInventario", ignore = true) // No cambiar el ID
    void updateEntityFromDto(InventarioDto dto, @MappingTarget InventarioEntity entity);
}