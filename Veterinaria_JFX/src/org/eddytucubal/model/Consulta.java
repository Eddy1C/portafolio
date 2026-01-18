
package org.eddytucubal.model;

import java.time.LocalDate;

/**
 *
 * @author edy14
 */
public class Consulta {
    private int idConsulta, idMascota, idVeterinario; 
    private LocalDate fechaConsulta; 
    private String motivoConsulta, diagnosticoConsulta, observacionesConsulta; 

    public Consulta(int idConsulta, LocalDate fechaConsulta, String motivoConsulta, String diagnosticoConsulta,
            String observacionesConsulta, int idMascota, int idVeterinario) {
        this.idConsulta = idConsulta;
        this.fechaConsulta = fechaConsulta;
        this.motivoConsulta = motivoConsulta;
        this.diagnosticoConsulta = diagnosticoConsulta;
        this.observacionesConsulta = observacionesConsulta;
        this.idMascota = idMascota;
        this.idVeterinario = idVeterinario;
    }

    public int getIdConsulta() {
        return idConsulta;
    }

    public void setIdConsulta(int idConsulta) {
        this.idConsulta = idConsulta;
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

    public LocalDate getFechaConsulta() {
        return fechaConsulta;
    }

    public void setFechaConsulta(LocalDate fechaConsulta) {
        this.fechaConsulta = fechaConsulta;
    }

    public String getMotivoConsulta() {
        return motivoConsulta;
    }

    public void setMotivoConsulta(String motivoConsulta) {
        this.motivoConsulta = motivoConsulta;
    }

    public String getDiagnosticoConsulta() {
        return diagnosticoConsulta;
    }

    public void setDiagnosticoConsulta(String diagnosticoConsulta) {
        this.diagnosticoConsulta = diagnosticoConsulta;
    }

    public String getObservacionesConsulta() {
        return observacionesConsulta;
    }

    public void setObservacionesConsulta(String observacionesConsulta) {
        this.observacionesConsulta = observacionesConsulta;
    }

    @Override
    public String toString() {
        return idConsulta + " | " + fechaConsulta;
    }
}
