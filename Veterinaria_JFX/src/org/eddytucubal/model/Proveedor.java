
package org.eddytucubal.model;

/**
 *
 * @author edy14
 */
public class Proveedor extends Persona{
    private String direccion;

    public Proveedor(int Id, String nombre, String direccion, String telefono, String correo) {
        super(Id, nombre, telefono, correo);
        this.direccion = direccion;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
}
