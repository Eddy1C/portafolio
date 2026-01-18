
package org.eddytucubal.model;

import java.time.LocalDate;

/**
 *
 * @author edy14
 */
public class Vacunacion {
    private int idVacunacion, idMascota, idVacuna, idVeterinario; 
    private LocalDate fechaAplicacion;
    private String ObservacionesVacuna;

    public Vacunacion(int idVacunacion, LocalDate fechaAplicacion, String ObservacionesVacuna, 
            int idMascota, int idVacuna, int idVeterinario) {
        this.idVeterinario = idVeterinario;
        this.fechaAplicacion = fechaAplicacion;
        this.ObservacionesVacuna = ObservacionesVacuna;
        this.idMascota = idMascota;
        this.idVacuna = idVacuna;
        this.idVacunacion = idVacunacion;
    }

    public int getIdVacunacion() {
        return idVacunacion;
    }

    public void setIdVacunacion(int idVacunacion) {
        this.idVacunacion = idVacunacion;
    }

    public int getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(int idMascota) {
        this.idMascota = idMascota;
    }

    public int getIdVacuna() {
        return idVacuna;
    }

    public void setIdVacuna(int idVacuna) {
        this.idVacuna = idVacuna;
    }

    public int getIdVeterinario() {
        return idVeterinario;
    }

    public void setIdVeterinario(int idVeterinario) {
        this.idVeterinario = idVeterinario;
    }

    public LocalDate getFechaAplicacion() {
        return fechaAplicacion;
    }

    public void setFechaAplicacion(LocalDate fechaAplicacion) {
        this.fechaAplicacion = fechaAplicacion;
    }

    public String getObservacionesVacuna() {
        return ObservacionesVacuna;
    }

    public void setObservacionesVacuna(String ObservacionesVacuna) {
        this.ObservacionesVacuna = ObservacionesVacuna;
    }
    
    
}
