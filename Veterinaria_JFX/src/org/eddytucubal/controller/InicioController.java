
package org.eddytucubal.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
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
public class InicioController implements Initializable {
    
    @FXML private Button btnAdministracion, btnRecepcion, btnCerrar; 
    
    private Main principal; 
    
    public void setPrincipal(Main principal){
        this.principal = principal;
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
    }   
    
    @FXML
    public void clickManejadorEventos (ActionEvent evento){
        if (evento.getSource()== btnAdministracion) {
            principal.getAdministracionView();
        } else if (evento.getSource() == btnRecepcion){
            principal.getMenuPrincipalView();
        } else if (evento.getSource() == btnCerrar){
            Platform.exit();
        }
    }
    
}
