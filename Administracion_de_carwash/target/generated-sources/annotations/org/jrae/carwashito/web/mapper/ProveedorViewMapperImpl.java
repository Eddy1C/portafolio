package org.jrae.carwashito.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.dto.ProveedorDto;
import org.jrae.carwashito.web.view.ProveedoresView;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class ProveedorViewMapperImpl implements ProveedorViewMapper {

    @Override
    public ProveedoresView fromDto(ProveedorDto dto) {
        if ( dto == null ) {
            return null;
        }

        ProveedoresView proveedoresView = new ProveedoresView();

        proveedoresView.setCodigoProveedor( dto.codigoProveedor() );
        proveedoresView.setName( dto.name() );
        proveedoresView.setNumber( dto.number() );
        proveedoresView.setEmail( dto.email() );
        proveedoresView.setAddress( dto.address() );

        return proveedoresView;
    }

    @Override
    public List<ProveedoresView> fromDto(Iterable<ProveedorDto> dtos) {
        if ( dtos == null ) {
            return null;
        }

        List<ProveedoresView> list = new ArrayList<ProveedoresView>();
        for ( ProveedorDto proveedorDto : dtos ) {
            list.add( fromDto( proveedorDto ) );
        }

        return list;
    }

    @Override
    public ProveedorDto toDto(ProveedoresView view) {
        if ( view == null ) {
            return null;
        }

        Long codigoProveedor = null;
        String name = null;
        String number = null;
        String email = null;
        String address = null;

        codigoProveedor = view.getCodigoProveedor();
        name = view.getName();
        number = view.getNumber();
        email = view.getEmail();
        address = view.getAddress();

        ProveedorDto proveedorDto = new ProveedorDto( codigoProveedor, name, number, email, address );

        return proveedorDto;
    }
}
