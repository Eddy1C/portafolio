
package org.eddytucubal.model;

import java.awt.Image;
import java.time.LocalDate;

/**
 *
 * @author informatica
 */
public class Cliente extends Persona{
    
    private String direccion;
    private Image imagenCliente;

    public Cliente(int Id, String nombre, String apellido, String telefono, String direccion, String correo, LocalDate fechaRegistro) {
        super(Id, nombre, apellido, telefono, correo, fechaRegistro);
        this.direccion = direccion;
    }

    public Cliente(int Id, String nombre) {
        super(Id, nombre);
    }
    
    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
     return Id + " | " + nombre + " | " + apellido; 
    }   
}
