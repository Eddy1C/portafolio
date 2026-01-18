
package org.eddytucubal.model;

/**
 *
 * @author edy14
 */
public class Empleado extends Persona{
    private String cargo;

    public Empleado(int Id, String nombre, String apellido, String cargo,
            String telefono, String correo) {
        super(Id, nombre, apellido, telefono, correo);
        this.cargo = cargo;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    @Override
    public String toString() {
        return Id + " | " + nombre + " | " + apellido ;
    }
    
    
}
