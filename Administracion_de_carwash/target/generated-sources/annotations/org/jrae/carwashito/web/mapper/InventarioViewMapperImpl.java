package org.jrae.carwashito.web.mapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.dto.InventarioDto;
import org.jrae.carwashito.web.view.AdministradorView;
import org.jrae.carwashito.web.view.InventarioView;
import org.jrae.carwashito.web.view.ProveedoresView;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:44-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class InventarioViewMapperImpl implements InventarioViewMapper {

    @Override
    public InventarioView fromDto(InventarioDto dto) {
        if ( dto == null ) {
            return null;
        }

        InventarioView inventarioView = new InventarioView();

        if ( dto.inventoryId() != null ) {
            inventarioView.setInventoryId( dto.inventoryId().intValue() );
        }
        inventarioView.setCost( dto.cost() );
        inventarioView.setName( dto.name() );
        inventarioView.setExpirationDate( dto.expirationDate() );
        inventarioView.setStock( dto.stock() );

        return inventarioView;
    }

    @Override
    public List<InventarioView> fromDto(Iterable<InventarioDto> dtos) {
        if ( dtos == null ) {
            return null;
        }

        List<InventarioView> list = new ArrayList<InventarioView>();
        for ( InventarioDto inventarioDto : dtos ) {
            list.add( fromDto( inventarioDto ) );
        }

        return list;
    }

    @Override
    public InventarioDto toDto(InventarioView view) {
        if ( view == null ) {
            return null;
        }

        Long administratorId = null;
        Long providerId = null;
        Long inventoryId = null;
        Double cost = null;
        String name = null;
        LocalDate expirationDate = null;
        Integer stock = null;

        administratorId = viewAdministradorCodigoAdministrador( view );
        providerId = viewProveedorCodigoProveedor( view );
        if ( view.getInventoryId() != null ) {
            inventoryId = view.getInventoryId().longValue();
        }
        cost = view.getCost();
        name = view.getName();
        expirationDate = view.getExpirationDate();
        stock = view.getStock();

        InventarioDto inventarioDto = new InventarioDto( inventoryId, cost, name, expirationDate, stock, administratorId, providerId );

        return inventarioDto;
    }

    private Long viewAdministradorCodigoAdministrador(InventarioView inventarioView) {
        AdministradorView administrador = inventarioView.getAdministrador();
        if ( administrador == null ) {
            return null;
        }
        return administrador.getCodigoAdministrador();
    }

    private Long viewProveedorCodigoProveedor(InventarioView inventarioView) {
        ProveedoresView proveedor = inventarioView.getProveedor();
        if ( proveedor == null ) {
            return null;
        }
        return proveedor.getCodigoProveedor();
    }
}
