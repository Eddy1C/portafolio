
package org.eddytucubal.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author edy14
 */
public class AdministracionController implements Initializable {
    @FXML private Button btnCerrar;
    @FXML private MenuItem ItemCompra; 
    @FXML private MenuItem ItemProveedor; 
    @FXML private MenuItem ItemFactura; 
    @FXML private MenuItem ItemMascota; 
    @FXML private MenuItem ItemCliente; 
    @FXML private MenuItem ItemEmpleado; 
    @FXML private MenuItem ItemMedicamento; 
    @FXML private MenuItem ItemTratamiento; 
    @FXML private MenuItem ItemVeterinario; 
    @FXML private MenuItem ItemReceta; 
    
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
            principal.getInicioView();
       } else if (evento.getSource() == ItemCompra){
           principal.getCompraView();
       } else if (evento.getSource() == ItemProveedor){
           principal.getProveedorView();
       } else if (evento.getSource() == ItemFactura) {
           principal.getFacturaView();
       } else if (evento.getSource() == ItemMascota){
           principal.getMascotaView();
       } else if (evento.getSource() == ItemCliente){
           principal.getClienteView();
       } else if (evento.getSource() == ItemEmpleado){
           principal.getEmpleadoView();
       } else if (evento.getSource() == ItemMedicamento){
           principal.getMedicamentoView();
       } else if (evento.getSource() == ItemTratamiento){
           principal.getTratamientoView();
       } else if (evento.getSource() == ItemVeterinario){
           principal.getVeterinarioView();
       } else if (evento.getSource() == ItemReceta) {
            principal.getRecetaView();
        }
    }
    
}
