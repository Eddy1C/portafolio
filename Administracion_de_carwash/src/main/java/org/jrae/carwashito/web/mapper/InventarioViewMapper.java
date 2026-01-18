package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.InventarioDto;
import org.jrae.carwashito.web.view.AdministradorView;
import org.jrae.carwashito.web.view.InventarioView;
import org.jrae.carwashito.web.view.ProveedoresView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventarioViewMapper {

    default InventarioView fromDto(InventarioDto dto, AdministradorView adminView, ProveedoresView proveedorView) {
        InventarioView view = fromDto(dto);
        view.setAdministrador(adminView);
        view.setProveedor(proveedorView);
        return view;
    }

    InventarioView fromDto(InventarioDto dto);
    List<InventarioView> fromDto(Iterable<InventarioDto> dtos);

    @Mapping(source = "administrador.codigoAdministrador", target = "administratorId")
    @Mapping(source = "proveedor.codigoProveedor", target = "providerId")
    InventarioDto toDto(InventarioView view);
}