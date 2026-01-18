package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.dto.AdministradorDto;
import org.jrae.carwashito.web.view.AdministradorView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {EstadoAdministradorMapper.class}) // Añadir dependencia
public interface AdministradorViewMapper {

    @Mapping(source = "status", target = "estado", qualifiedByName = "generarEstadoAdministradorString") // DTO a View
    AdministradorView fromDto(AdministradorDto dto);
    List<AdministradorView> fromDto(Iterable<AdministradorDto> dtos);

    @Mapping(source = "estado", target = "status", qualifiedByName = "generarEstadoAdministrador") // View a DTO
    AdministradorDto toDto(AdministradorView view);

    default AdministradorView map(Long codigoAdministrador) {
        if (codigoAdministrador == null) return null;
        AdministradorView admin = new AdministradorView();
        admin.setCodigoAdministrador(codigoAdministrador);
        return admin;
    }

    default Long map(AdministradorView view) {
        return view != null ? view.getCodigoAdministrador() : null;
    }
}