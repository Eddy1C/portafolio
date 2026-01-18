
package org.eddytucubal.model;

import java.time.LocalDate;


/**
 *
 * @author edy14
 */
public class Veterinario  extends Persona{
   
    private String especialidad;
    private String estado;

    public Veterinario(int Id, String nombre, String apellido, String especialidad, 
            String telefono, String correo, LocalDate fechaRegistro, String estado) {
        super(Id, nombre, apellido, telefono, correo, fechaRegistro);
        this.especialidad = especialidad;
        this.estado = estado;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return  Id + " | " + nombre + " | " + apellido;
    }
}
