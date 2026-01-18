package org.jrae.carwashito.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.dto.ModProveedorDto;
import org.jrae.carwashito.dominio.dto.ProveedorDto;
import org.jrae.carwashito.persistence.entity.ProveedorEntity;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class ProveedorMapperImpl implements ProveedorMapper {

    @Override
    public ProveedorDto toDto(ProveedorEntity entity) {
        if ( entity == null ) {
            return null;
        }

        String name = null;
        String number = null;
        String email = null;
        String address = null;
        Long codigoProveedor = null;

        name = entity.getNombre();
        number = entity.getNumero();
        email = entity.getCorreo();
        address = entity.getDireccion();
        codigoProveedor = entity.getCodigoProveedor();

        ProveedorDto proveedorDto = new ProveedorDto( codigoProveedor, name, number, email, address );

        return proveedorDto;
    }

    @Override
    public List<ProveedorDto> toDto(Iterable<ProveedorEntity> entities) {
        if ( entities == null ) {
            return null;
        }

        List<ProveedorDto> list = new ArrayList<ProveedorDto>();
        for ( ProveedorEntity proveedorEntity : entities ) {
            list.add( toDto( proveedorEntity ) );
        }

        return list;
    }

    @Override
    public ProveedorEntity toEntity(ProveedorDto proveedorDto) {
        if ( proveedorDto == null ) {
            return null;
        }

        ProveedorEntity proveedorEntity = new ProveedorEntity();

        proveedorEntity.setNombre( proveedorDto.name() );
        proveedorEntity.setNumero( proveedorDto.number() );
        proveedorEntity.setCorreo( proveedorDto.email() );
        proveedorEntity.setDireccion( proveedorDto.address() );
        proveedorEntity.setCodigoProveedor( proveedorDto.codigoProveedor() );

        return proveedorEntity;
    }

    @Override
    public void modificarEntityFromDto(ModProveedorDto modProveedorDto, ProveedorEntity proveedorEntity) {
        if ( modProveedorDto == null ) {
            return;
        }

        proveedorEntity.setNumero( modProveedorDto.number() );
        proveedorEntity.setCorreo( modProveedorDto.email() );
    }
}
