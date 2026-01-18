
package org.eddytucubal.model;

/**
 *
 * @author edy14
 */
public class Receta {
    private int idReceta, idConsulta, idMedicamento, duracionDias;
    private String dosisReceta, frecuenciaReceta, indicacionesReceta; 

    public Receta(int idReceta, String dosisReceta, String frecuenciaReceta, int duracionDias, 
            String indicacionesReceta, int idConsulta, int idMedicamento) {
        this.idReceta = idReceta;
        this.dosisReceta = dosisReceta;
        this.frecuenciaReceta = frecuenciaReceta;
        this.duracionDias = duracionDias;
        this.indicacionesReceta = indicacionesReceta;
        this.idConsulta = idConsulta;
        this.idMedicamento = idMedicamento;
    }

    public int getIdReceta() {
        return idReceta;
    }

    public void setIdReceta(int idReceta) {
        this.idReceta = idReceta;
    }

    public int getIdConsulta() {
        return idConsulta;
    }

    public void setIdConsulta(int idConsulta) {
        this.idConsulta = idConsulta;
    }

    public int getIdMedicamento() {
        return idMedicamento;
    }

    public void setIdMedicamento(int idMedicamento) {
        this.idMedicamento = idMedicamento;
    }

    public int getDuracionDias() {
        return duracionDias;
    }

    public void setDuracionDias(int duracionDias) {
        this.duracionDias = duracionDias;
    }

    public String getDosisReceta() {
        return dosisReceta;
    }

    public void setDosisReceta(String dosisReceta) {
        this.dosisReceta = dosisReceta;
    }

    public String getFrecuenciaReceta() {
        return frecuenciaReceta;
    }

    public void setFrecuenciaReceta(String frecuenciaReceta) {
        this.frecuenciaReceta = frecuenciaReceta;
    }

    public String getIndicacionesReceta() {
        return indicacionesReceta;
    }

    public void setIndicacionesReceta(String indicacionesReceta) {
        this.indicacionesReceta = indicacionesReceta;
    }
    
    
}
