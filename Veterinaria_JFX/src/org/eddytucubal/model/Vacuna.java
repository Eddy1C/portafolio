
package org.eddytucubal.model;

/**
 *
 * @author edy14
 */
public class Vacuna extends Medicina{
    private String dosis; 
    private int frecuencia; 

    public Vacuna(int id, String nombre, String descripcion, String dosis, int frecuencia ) {
        super(id, nombre, descripcion);
        this.dosis = dosis;
        this.frecuencia = frecuencia;
    }

    public String getDosis() {
        return dosis;
    }

    public void setDosis(String dosis) {
        this.dosis = dosis;
    }

    public int getFrecuencia() {
        return frecuencia;
    }

    public void setFrecuencia(int frecuencia) {
        this.frecuencia = frecuencia;
    }

    @Override
    public String toString() {
        return id + " | " + nombre ;
    }
   
}
