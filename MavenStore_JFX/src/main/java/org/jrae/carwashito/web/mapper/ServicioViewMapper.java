package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.ServicioDto;
import org.jrae.carwashito.web.view.ServicioView;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ServicioViewMapper {
    ServicioView fromDto(ServicioDto dto);
    List<ServicioView> fromDto(Iterable<ServicioDto> dtos);

    // De View a DTO
    ServicioDto toDto(ServicioView view);
}