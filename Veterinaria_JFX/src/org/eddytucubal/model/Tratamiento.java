
package org.eddytucubal.model;

import java.time.LocalDate;

/**
 *
 * @author edy14
 */
public class Tratamiento extends Medicina{
    private LocalDate fechaTratamiento; 
    private String MedicamentosIndicados; 
    private int idConsulta; 

    public Tratamiento(int id, String descripcion, LocalDate fechaTratamiento, 
            String MedicamentosIndicados, int idConsulta) {
        super(id, descripcion);
        this.fechaTratamiento = fechaTratamiento;
        this.MedicamentosIndicados = MedicamentosIndicados;
        this.idConsulta = idConsulta;
    }

    public LocalDate getFechaTratamiento() {
        return fechaTratamiento;
    }

    public void setFechaTratamiento(LocalDate fechaTratamiento) {
        this.fechaTratamiento = fechaTratamiento;
    }

    public String getMedicamentosIndicados() {
        return MedicamentosIndicados;
    }

    public void setMedicamentosIndicados(String MedicamentosIndicados) {
        this.MedicamentosIndicados = MedicamentosIndicados;
    }

    public int getIdConsulta() {
        return idConsulta;
    }

    public void setIdConsulta(int idConsulta) {
        this.idConsulta = idConsulta;
    }
    
    
}
