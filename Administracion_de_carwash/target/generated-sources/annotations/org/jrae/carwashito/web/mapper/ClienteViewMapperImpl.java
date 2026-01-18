package org.jrae.carwashito.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.EstadoCliente;
import org.jrae.carwashito.dominio.dto.ClienteDto;
import org.jrae.carwashito.web.view.ClienteView;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:44-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class ClienteViewMapperImpl implements ClienteViewMapper {

    @Override
    public ClienteView fromDto(ClienteDto dto) {
        if ( dto == null ) {
            return null;
        }

        ClienteView clienteView = new ClienteView();

        clienteView.setEstado( EstadoClienteMapper.generarEstadoClienteString( dto.status() ) );
        clienteView.setCodigoCliente( dto.codigoCliente() );
        clienteView.setName( dto.name() );
        clienteView.setLastName( dto.lastName() );
        clienteView.setNickname( dto.nickname() );
        clienteView.setPassword( dto.password() );
        clienteView.setEmail( dto.email() );
        clienteView.setPhoneNumber( dto.phoneNumber() );
        clienteView.setAddress( dto.address() );

        return clienteView;
    }

    @Override
    public List<ClienteView> fromDto(Iterable<ClienteDto> dtos) {
        if ( dtos == null ) {
            return null;
        }

        List<ClienteView> list = new ArrayList<ClienteView>();
        for ( ClienteDto clienteDto : dtos ) {
            list.add( fromDto( clienteDto ) );
        }

        return list;
    }

    @Override
    public ClienteDto toDto(ClienteView view) {
        if ( view == null ) {
            return null;
        }

        EstadoCliente status = null;
        Long codigoCliente = null;
        String name = null;
        String lastName = null;
        String nickname = null;
        String password = null;
        String email = null;
        String phoneNumber = null;
        String address = null;

        status = EstadoClienteMapper.generarEstadoCliente( view.getEstado() );
        codigoCliente = view.getCodigoCliente();
        name = view.getName();
        lastName = view.getLastName();
        nickname = view.getNickname();
        password = view.getPassword();
        email = view.getEmail();
        phoneNumber = view.getPhoneNumber();
        address = view.getAddress();

        ClienteDto clienteDto = new ClienteDto( codigoCliente, name, lastName, nickname, password, email, phoneNumber, address, status );

        return clienteDto;
    }
}
