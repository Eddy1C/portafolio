
package org.eddytucubal.model;

import java.time.LocalDate;

/**
 *
 * @author edy14
 */
public abstract class Persona {

    protected int Id;
    protected String nombre, apellido, telefono, correo;
    protected LocalDate fechaRegistro;

    public Persona(int Id, String nombre, String apellido, String telefono, String correo, LocalDate fechaRegistro) {
        this.Id = Id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.correo = correo;
        this.fechaRegistro = fechaRegistro;
    }

    public Persona(int Id, String nombre, String apellido, String telefono, String correo) {
        this.Id = Id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.correo = correo;
    }

    public Persona(int Id, String nombre, String telefono, String correo) {
        this.Id = Id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
    }
    
    public Persona(int Id, String nombre) {
        this.Id = Id;
        this.nombre = nombre;
    }

    public int getId() {
        return Id;
    }

    public void setId(int Id) {
        this.Id = Id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
