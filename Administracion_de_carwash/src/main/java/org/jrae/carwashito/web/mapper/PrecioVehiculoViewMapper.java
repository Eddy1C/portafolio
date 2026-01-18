package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.PrecioVehiculoDto;
import org.jrae.carwashito.web.view.PrecioVehiculoView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PrecioVehiculoViewMapper {

    @Mapping(source = "codigo", target = "codigoVehiculo")
    @Mapping(source = "typeVehicle", target = "tipoVehiculo")
    @Mapping(source = "value", target = "valor")
    PrecioVehiculoView fromDto(PrecioVehiculoDto dto);

    List<PrecioVehiculoView> fromDto(Iterable<PrecioVehiculoDto> dtos);

    @Mapping(source = "codigoVehiculo", target = "codigo")
    @Mapping(source = "tipoVehiculo", target = "typeVehicle")
    @Mapping(source = "valor", target = "value")
    PrecioVehiculoDto toDto(PrecioVehiculoView view);
}