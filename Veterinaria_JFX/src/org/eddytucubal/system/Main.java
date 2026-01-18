
package org.eddytucubal.system;

import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.fxml.JavaFXBuilderFactory;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.eddytucubal.controller.AdministracionController;
import org.eddytucubal.controller.CitaController;
import org.eddytucubal.controller.ClienteController;
import org.eddytucubal.controller.CompraController;
import org.eddytucubal.controller.ConsultaController;
import org.eddytucubal.controller.EmpleadoController;
import org.eddytucubal.controller.FacturaController;
import org.eddytucubal.controller.InicioController;
import org.eddytucubal.controller.MascotaController;
import org.eddytucubal.controller.MedicamentoController;
import org.eddytucubal.controller.MenuPrincipalController;
import org.eddytucubal.controller.ProveedorController;
import org.eddytucubal.controller.RecetasController;
import org.eddytucubal.controller.TratamientoController;
import org.eddytucubal.controller.VacunaController;
import org.eddytucubal.controller.VacunacionController;
import org.eddytucubal.controller.VeterinarioController;

/**
 *
 * @author informatica
 */
public class Main extends Application {
    private Stage escenarioPrincipal; 
    private Scene siguienteEscena;
    private static String URL = "/org/eddytucubal/view/"; 
  
    public static void main(String[] args) {
        launch(args); 
    }

    
    @Override
    public void start(Stage stage) throws Exception {
        this.escenarioPrincipal = stage; 
        getInicioView();
        stage.show();
    }
    
    public Initializable cambiarEscena(String fxml, double ancho, double alto ) throws Exception{
            Initializable interfazDeCambio = null; 
            // cargadorFXML
            FXMLLoader cargadorFXML = new FXMLLoader();
            InputStream archivoFXML = Main.class.getResourceAsStream(URL + fxml);
            cargadorFXML.setBuilderFactory(new JavaFXBuilderFactory());
            cargadorFXML.setLocation(Main.class.getResource(URL+fxml));
            
            siguienteEscena = new Scene(cargadorFXML.load(archivoFXML),ancho,alto);
            escenarioPrincipal.setScene(siguienteEscena);
            escenarioPrincipal.sizeToScene();
            
            interfazDeCambio = cargadorFXML.getController();
            return interfazDeCambio;
    }
    
    public void getInicioView(){
        try {
            InicioController control = (InicioController) cambiarEscena("InicioView.fxml ",1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void getMenuPrincipalView(){
        try {
            MenuPrincipalController control = (MenuPrincipalController) cambiarEscena("MenuPrincipalView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
    }
    
    public void getClienteView(){
        try {
            ClienteController control = (ClienteController) cambiarEscena("ClienteView.fxml",1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getCitaView(){
        try {
            CitaController control = (CitaController) cambiarEscena("CitaView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getConsultaView(){
        try {
            ConsultaController control = (ConsultaController) cambiarEscena("ConsultaView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getVacunacionView(){
        try {
            VacunacionController control = (VacunacionController) cambiarEscena("VacunacionView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getAdministracionView(){
        try {
            AdministracionController control = (AdministracionController) cambiarEscena ("AdministracionView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getCompraView(){
        try {
            CompraController control = (CompraController) cambiarEscena ("CompraView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getProveedorView(){
        try {
            ProveedorController control = (ProveedorController) cambiarEscena ("ProveedorView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void  getFacturaView(){
        try {
            FacturaController control = (FacturaController) cambiarEscena ("FacturaView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getMascotaView(){
        try {
            MascotaController control = (MascotaController) cambiarEscena ("MascotaView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getEmpleadoView(){
        try {
            EmpleadoController control = (EmpleadoController) cambiarEscena ("EmpleadoView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getMedicamentoView(){
        try {
            MedicamentoController control = (MedicamentoController) cambiarEscena ("MedicamentoView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getTratamientoView(){
        try {
            TratamientoController control = (TratamientoController) cambiarEscena ("TratamientoView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getVacunaView(){
        try {
            VacunaController control = (VacunaController) cambiarEscena ("VacunaView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getVeterinarioView(){
        try {
            VeterinarioController control = (VeterinarioController) cambiarEscena ("VeterinarioView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
     public void getRecetaView(){
        try {
            RecetasController control = (RecetasController) cambiarEscena ("RecetasView.fxml", 1560, 750);
            control.setPrincipal(this);
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
