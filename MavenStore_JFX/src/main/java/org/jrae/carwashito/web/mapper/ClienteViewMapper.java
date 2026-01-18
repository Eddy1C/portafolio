package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.ClienteDto;
import org.jrae.carwashito.web.view.ClienteView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {EstadoClienteMapper.class})
public interface ClienteViewMapper {

    @Mapping(source = "status", target = "estado", qualifiedByName = "generarEstadoClienteString")
    ClienteView fromDto(ClienteDto dto);

    List<ClienteView> fromDto(Iterable<ClienteDto> dtos);

    @Mapping(source = "estado", target = "status", qualifiedByName = "generarEstadoCliente")
    ClienteDto toDto(ClienteView view);
}