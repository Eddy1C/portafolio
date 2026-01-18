package org.jrae.carwashito.web.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.EstadoCliente;
import org.jrae.carwashito.dominio.dto.ClienteDto;
import org.jrae.carwashito.dominio.dto.ModClienteDto;
import org.jrae.carwashito.persistence.entity.ClienteEntity;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class ClienteMapperImpl implements ClienteMapper {

    @Override
    public ClienteDto toDto(ClienteEntity entity) {
        if ( entity == null ) {
            return null;
        }

        String name = null;
        String lastName = null;
        String nickname = null;
        String password = null;
        String email = null;
        String phoneNumber = null;
        String address = null;
        EstadoCliente status = null;
        Long codigoCliente = null;

        name = entity.getNombre();
        lastName = entity.getApellido();
        nickname = entity.getApodo();
        password = entity.getContrasena();
        email = entity.getCorreo();
        phoneNumber = entity.getTelefono();
        address = entity.getDireccion();
        status = EstadoClienteMapper.generarEstadoCliente( entity.getEstado() );
        codigoCliente = entity.getCodigoCliente();

        ClienteDto clienteDto = new ClienteDto( codigoCliente, name, lastName, nickname, password, email, phoneNumber, address, status );

        return clienteDto;
    }

    @Override
    public List<ClienteDto> toDto(Iterable<ClienteEntity> entities) {
        if ( entities == null ) {
            return null;
        }

        List<ClienteDto> list = new ArrayList<ClienteDto>();
        for ( ClienteEntity clienteEntity : entities ) {
            list.add( toDto( clienteEntity ) );
        }

        return list;
    }

    @Override
    public ClienteEntity toEntity(ClienteDto dto) {
        if ( dto == null ) {
            return null;
        }

        ClienteEntity clienteEntity = new ClienteEntity();

        clienteEntity.setEstado( EstadoClienteMapper.generarEstadoClienteString( dto.status() ) );
        clienteEntity.setNombre( dto.name() );
        clienteEntity.setApellido( dto.lastName() );
        clienteEntity.setApodo( dto.nickname() );
        clienteEntity.setContrasena( dto.password() );
        clienteEntity.setCorreo( dto.email() );
        clienteEntity.setTelefono( dto.phoneNumber() );
        clienteEntity.setDireccion( dto.address() );
        if ( dto.codigoCliente() != null ) {
            clienteEntity.setCodigoCliente( dto.codigoCliente() );
        }

        return clienteEntity;
    }

    @Override
    public void updateEntityFromDto(ModClienteDto modClientesDto, ClienteEntity entity) {
        if ( modClientesDto == null ) {
            return;
        }

        entity.setNombre( modClientesDto.name() );
        entity.setApellido( modClientesDto.lastName() );
        entity.setApodo( modClientesDto.nickname() );
        entity.setContrasena( modClientesDto.password() );
        entity.setCorreo( modClientesDto.email() );
        entity.setTelefono( modClientesDto.phoneNumber() );
        entity.setDireccion( modClientesDto.address() );
        entity.setEstado( EstadoClienteMapper.generarEstadoClienteString( modClientesDto.status() ) );
    }
}
