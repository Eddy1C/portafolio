package org.jrae.carwashito.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.EstadoAdministrador;
import org.jrae.carwashito.dominio.dto.AdministradorDto;
import org.jrae.carwashito.dominio.dto.ModAdministradorDto;
import org.jrae.carwashito.persistence.entity.AdministradorEntity;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class AdministradorMapperImpl implements AdministradorMapper {

    @Override
    public AdministradorDto toDto(AdministradorEntity entity) {
        if ( entity == null ) {
            return null;
        }

        String name = null;
        String lastName = null;
        String email = null;
        String password = null;
        String phoneNumber = null;
        EstadoAdministrador status = null;
        Long codigoAdministrador = null;

        name = entity.getNombre();
        lastName = entity.getApellido();
        email = entity.getCorreo();
        password = entity.getContrasena();
        phoneNumber = entity.getTelefono();
        status = EstadoAdministradorMapper.generarEstadoAdministrador( entity.getEstado() );
        codigoAdministrador = entity.getCodigoAdministrador();

        AdministradorDto administradorDto = new AdministradorDto( codigoAdministrador, name, lastName, password, email, phoneNumber, status );

        return administradorDto;
    }

    @Override
    public List<AdministradorDto> toDto(Iterable<AdministradorEntity> entities) {
        if ( entities == null ) {
            return null;
        }

        List<AdministradorDto> list = new ArrayList<AdministradorDto>();
        for ( AdministradorEntity administradorEntity : entities ) {
            list.add( toDto( administradorEntity ) );
        }

        return list;
    }

    @Override
    public AdministradorEntity toEntity(AdministradorDto dto) {
        if ( dto == null ) {
            return null;
        }

        AdministradorEntity administradorEntity = new AdministradorEntity();

        administradorEntity.setEstado( EstadoAdministradorMapper.generarEstadoAdministradorString( dto.status() ) );
        administradorEntity.setNombre( dto.name() );
        administradorEntity.setApellido( dto.lastName() );
        administradorEntity.setCorreo( dto.email() );
        administradorEntity.setContrasena( dto.password() );
        administradorEntity.setTelefono( dto.phoneNumber() );
        administradorEntity.setCodigoAdministrador( dto.codigoAdministrador() );

        return administradorEntity;
    }

    @Override
    public void updateEntityFromDto(ModAdministradorDto modAdministradorDto, AdministradorEntity entity) {
        if ( modAdministradorDto == null ) {
            return;
        }

        entity.setEstado( EstadoAdministradorMapper.generarEstadoAdministradorString( modAdministradorDto.status() ) );
    }
}
