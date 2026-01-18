package org.jrae.carwashito.web.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class InventarioView implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer inventoryId;
    private Double cost;
    private String name;
    private LocalDate expirationDate;
    private Integer stock;
    private AdministradorView administrador;
    private ProveedoresView proveedor;

    // Métodos helper para Administrador (como en EmpleadoView)
    public Long getCodigoAdministrador() {
        return administrador != null ? administrador.getCodigoAdministrador() : null;
    }

    public void setCodigoAdministrador(Long codigo) {
        if (administrador == null) {
            administrador = new AdministradorView();
        }
        administrador.setCodigoAdministrador(codigo);
    }

    // Métodos helper para Proveedor
    public Long getCodigoProveedor() {
        return proveedor != null ? proveedor.getCodigoProveedor() : null;
    }

    public void setCodigoProveedor(Long codigo) {
        if (proveedor == null) {
            proveedor = new ProveedoresView();
        }
        proveedor.setCodigoProveedor(codigo);
    }
}