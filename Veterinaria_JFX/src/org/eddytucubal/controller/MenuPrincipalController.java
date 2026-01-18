
package org.eddytucubal.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author informatica
 */
public class MenuPrincipalController implements Initializable {
    @FXML private Button btnCerrar; 
    @FXML private Button btnCita; 
    @FXML private Button btnConsulta;
    @FXML private Button btnVacunacion;
    @FXML private Button btnVacuna;
    
    private Main principal; 
    
    public void setPrincipal(Main principal){
        this.principal = principal;
    }
    
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
    }    
    @FXML
    public void clickManejadorEventos (ActionEvent evento){
        if (evento.getSource()== btnCerrar) {
            System.out.println("Cerrando, adios");
            principal.getInicioView();
        } else if (evento.getSource() == btnCita){
            System.out.println("Nos vamos con el cliente ");
            principal.getCitaView();
        } else if (evento.getSource() == btnConsulta){
            principal.getConsultaView();
        } else if (evento.getSource() == btnVacunacion){
            principal.getVacunacionView();
        } else if (evento.getSource() == btnVacuna){
            principal.getVacunaView();
        } 
    }
}
