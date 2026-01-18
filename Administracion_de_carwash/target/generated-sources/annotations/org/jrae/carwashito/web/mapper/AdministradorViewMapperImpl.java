package org.jrae.carwashito.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.EstadoAdministrador;
import org.jrae.carwashito.dominio.dto.AdministradorDto;
import org.jrae.carwashito.web.view.AdministradorView;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class AdministradorViewMapperImpl implements AdministradorViewMapper {

    @Override
    public AdministradorView fromDto(AdministradorDto dto) {
        if ( dto == null ) {
            return null;
        }

        AdministradorView administradorView = new AdministradorView();

        administradorView.setEstado( EstadoAdministradorMapper.generarEstadoAdministradorString( dto.status() ) );
        administradorView.setCodigoAdministrador( dto.codigoAdministrador() );
        administradorView.setName( dto.name() );
        administradorView.setLastName( dto.lastName() );
        administradorView.setPassword( dto.password() );
        administradorView.setEmail( dto.email() );
        administradorView.setPhoneNumber( dto.phoneNumber() );

        return administradorView;
    }

    @Override
    public List<AdministradorView> fromDto(Iterable<AdministradorDto> dtos) {
        if ( dtos == null ) {
            return null;
        }

        List<AdministradorView> list = new ArrayList<AdministradorView>();
        for ( AdministradorDto administradorDto : dtos ) {
            list.add( fromDto( administradorDto ) );
        }

        return list;
    }

    @Override
    public AdministradorDto toDto(AdministradorView view) {
        if ( view == null ) {
            return null;
        }

        EstadoAdministrador status = null;
        Long codigoAdministrador = null;
        String name = null;
        String lastName = null;
        String password = null;
        String email = null;
        String phoneNumber = null;

        status = EstadoAdministradorMapper.generarEstadoAdministrador( view.getEstado() );
        codigoAdministrador = view.getCodigoAdministrador();
        name = view.getName();
        lastName = view.getLastName();
        password = view.getPassword();
        email = view.getEmail();
        phoneNumber = view.getPhoneNumber();

        AdministradorDto administradorDto = new AdministradorDto( codigoAdministrador, name, lastName, password, email, phoneNumber, status );

        return administradorDto;
    }
}
