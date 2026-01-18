
package org.eddytucubal.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author edy14
 */
public class Cita {
    
    private int idCita, idMascota, idVeterinario; 
    LocalDate fechaCita;
    LocalTime horaCita; 
    private String motivoCita, estadoCita;
    
    public Cita(int idCita, LocalDate fechaCita, LocalTime horaCita, String motivoCita, String estadoCita, int idMascota, int idVeterinario) {
        this.idCita = idCita;
        this.fechaCita = fechaCita;
        this.horaCita = horaCita;
        this.motivoCita = motivoCita;
        this.estadoCita = estadoCita;
        this.idMascota = idMascota;
        this.idVeterinario = idVeterinario;
    }

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public int getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(int idMascota) {
        this.idMascota = idMascota;
    }

    public int getIdVeterinario() {
        return idVeterinario;
    }

    public void setIdVeterinario(int idVeterinario) {
        this.idVeterinario = idVeterinario;
    }

    public LocalDate getFechaCita() {
        return fechaCita;
    }

    public void setFechaCita(LocalDate fechaCita) {
        this.fechaCita = fechaCita;
    }

    public LocalTime getHoraCita() {
        return horaCita;
    }

    public void setHoraCita(LocalTime horaCita) {
        this.horaCita = horaCita;
    }

    public String getMotivoCita() {
        return motivoCita;
    }

    public void setMotivoCita(String motivoCita) {
        this.motivoCita = motivoCita;
    }

    public String getEstadoCita() {
        return estadoCita;
    }

    public void setEstadoCita(String estadoCita) {
        this.estadoCita = estadoCita;
    }
    
}
