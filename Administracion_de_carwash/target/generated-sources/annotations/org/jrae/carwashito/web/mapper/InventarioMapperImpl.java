package org.jrae.carwashito.web.mapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.dto.InventarioDto;
import org.jrae.carwashito.dominio.dto.ModInventarioDto;
import org.jrae.carwashito.persistence.entity.AdministradorEntity;
import org.jrae.carwashito.persistence.entity.InventarioEntity;
import org.jrae.carwashito.persistence.entity.ProveedorEntity;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class InventarioMapperImpl implements InventarioMapper {

    @Override
    public InventarioDto toDto(InventarioEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Long inventoryId = null;
        Double cost = null;
        String name = null;
        LocalDate expirationDate = null;
        Integer stock = null;
        Long administratorId = null;
        Long providerId = null;

        inventoryId = entity.getCodigoInventario();
        cost = entity.getCosto();
        name = entity.getNombre();
        expirationDate = entity.getFechaCaducidad();
        stock = entity.getStock();
        administratorId = entityAdministradorCodigoAdministrador( entity );
        providerId = entityProveedorCodigoProveedor( entity );

        InventarioDto inventarioDto = new InventarioDto( inventoryId, cost, name, expirationDate, stock, administratorId, providerId );

        return inventarioDto;
    }

    @Override
    public List<InventarioDto> toDto(Iterable<InventarioEntity> entities) {
        if ( entities == null ) {
            return null;
        }

        List<InventarioDto> list = new ArrayList<InventarioDto>();
        for ( InventarioEntity inventarioEntity : entities ) {
            list.add( toDto( inventarioEntity ) );
        }

        return list;
    }

    @Override
    public InventarioEntity toEntity(InventarioDto inventarioDto) {
        if ( inventarioDto == null ) {
            return null;
        }

        InventarioEntity inventarioEntity = new InventarioEntity();

        inventarioEntity.setAdministrador( inventarioDtoToAdministradorEntity( inventarioDto ) );
        inventarioEntity.setProveedor( inventarioDtoToProveedorEntity( inventarioDto ) );
        inventarioEntity.setCodigoInventario( inventarioDto.inventoryId() );
        inventarioEntity.setCosto( inventarioDto.cost() );
        inventarioEntity.setNombre( inventarioDto.name() );
        inventarioEntity.setFechaCaducidad( inventarioDto.expirationDate() );
        inventarioEntity.setStock( inventarioDto.stock() );

        return inventarioEntity;
    }

    @Override
    public void modificarEntityFromDto(ModInventarioDto modInventarioDto, InventarioEntity inventarioEntity) {
        if ( modInventarioDto == null ) {
            return;
        }

        inventarioEntity.setCosto( modInventarioDto.cost() );
        inventarioEntity.setNombre( modInventarioDto.name() );
        inventarioEntity.setFechaCaducidad( modInventarioDto.expirationDate() );
        inventarioEntity.setStock( modInventarioDto.stock() );
    }

    @Override
    public void updateEntityFromDto(InventarioDto dto, InventarioEntity entity) {
        if ( dto == null ) {
            return;
        }

        if ( entity.getAdministrador() == null ) {
            entity.setAdministrador( new AdministradorEntity() );
        }
        inventarioDtoToAdministradorEntity1( dto, entity.getAdministrador() );
        if ( entity.getProveedor() == null ) {
            entity.setProveedor( new ProveedorEntity() );
        }
        inventarioDtoToProveedorEntity1( dto, entity.getProveedor() );
        entity.setCosto( dto.cost() );
        entity.setNombre( dto.name() );
        entity.setFechaCaducidad( dto.expirationDate() );
        entity.setStock( dto.stock() );
    }

    private Long entityAdministradorCodigoAdministrador(InventarioEntity inventarioEntity) {
        AdministradorEntity administrador = inventarioEntity.getAdministrador();
        if ( administrador == null ) {
            return null;
        }
        return administrador.getCodigoAdministrador();
    }

    private Long entityProveedorCodigoProveedor(InventarioEntity inventarioEntity) {
        ProveedorEntity proveedor = inventarioEntity.getProveedor();
        if ( proveedor == null ) {
            return null;
        }
        return proveedor.getCodigoProveedor();
    }

    protected AdministradorEntity inventarioDtoToAdministradorEntity(InventarioDto inventarioDto) {
        if ( inventarioDto == null ) {
            return null;
        }

        AdministradorEntity administradorEntity = new AdministradorEntity();

        administradorEntity.setCodigoAdministrador( inventarioDto.administratorId() );

        return administradorEntity;
    }

    protected ProveedorEntity inventarioDtoToProveedorEntity(InventarioDto inventarioDto) {
        if ( inventarioDto == null ) {
            return null;
        }

        ProveedorEntity proveedorEntity = new ProveedorEntity();

        proveedorEntity.setCodigoProveedor( inventarioDto.providerId() );

        return proveedorEntity;
    }

    protected void inventarioDtoToAdministradorEntity1(InventarioDto inventarioDto, AdministradorEntity mappingTarget) {
        if ( inventarioDto == null ) {
            return;
        }

        mappingTarget.setCodigoAdministrador( inventarioDto.administratorId() );
    }

    protected void inventarioDtoToProveedorEntity1(InventarioDto inventarioDto, ProveedorEntity mappingTarget) {
        if ( inventarioDto == null ) {
            return;
        }

        mappingTarget.setCodigoProveedor( inventarioDto.providerId() );
    }
}
