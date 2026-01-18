
package org.eddytucubal.controller;

import java.net.URL;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import org.eddytucubal.database.Conexion;
import org.eddytucubal.model.Vacuna;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author edy14
 */
public class VacunaController implements Initializable {
    @FXML private MenuItem itemRegresar, itemCerrar;
    @FXML private Button btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar;
    @FXML private TableView<Vacuna> tablaVacuna;
    @FXML private TableColumn colId, colNombre, colDescripcion, colDosis, colFrecuencia;
    @FXML private TextField txtId, txtNombre, txtDescripcion, txtDosis, txtFrecuencia, txtBuscar;
    
    
    private ObservableList<Vacuna> listarVacunas ;
    private Main principal; 
    private Vacuna modeloVacuna;
    private enum Acciones {AGREGAR, EDITAR, ELIMINAR, NINGUNA}
    private Acciones accion = Acciones.NINGUNA;
    public void setPrincipal(Main principal){
        this.principal = principal;
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setFormatoCeldasModelo(); 
        cargarDatos(); 
        
        tablaVacuna.setOnMouseClicked(eventHandler -> getVacunaTextField());
        
        txtId.setDisable(true);
        txtNombre.setDisable(true);
        txtDescripcion.setDisable(true);
        txtDosis.setDisable(true);
        txtFrecuencia.setDisable(true);
    }   
   
    private void setFormatoCeldasModelo() {
        colId.setCellValueFactory(new PropertyValueFactory<Vacuna, Integer>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<Vacuna, String>("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<Vacuna, String>("descripcion"));
        colDosis.setCellValueFactory(new PropertyValueFactory<Vacuna, String>("dosis"));
        colFrecuencia.setCellValueFactory(new PropertyValueFactory<Vacuna, String>("frecuencia"));
    }

    private void cargarDatos() {
        ArrayList<Vacuna> vacunas = listaVacunas();
        listarVacunas = FXCollections.observableArrayList(vacunas);
        tablaVacuna.setItems(listarVacunas);
        tablaVacuna.getSelectionModel().selectFirst();
        getVacunaTextField();
    }
    
    public void getVacunaTextField(){
        Vacuna vacunaSeleccionada = tablaVacuna.getSelectionModel().getSelectedItem();
        if (vacunaSeleccionada != null) {
        
        txtId.setText(String.valueOf(vacunaSeleccionada.getId()));
        txtNombre.setText(vacunaSeleccionada.getNombre());
        txtDescripcion.setText(vacunaSeleccionada.getDescripcion());
        txtDosis.setText(vacunaSeleccionada.getDosis());
        txtFrecuencia.setText(String.valueOf(vacunaSeleccionada.getFrecuencia()));
        }
    }

    private ArrayList<Vacuna> listaVacunas() {
        ArrayList<Vacuna> vacunas = new ArrayList<>();
        try {
            Connection conexionv = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarVacunas()}";
            CallableStatement enunciado = conexionv.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {                
                vacunas.add(new Vacuna(
                        resultado.getInt(1),
                        resultado.getString(2),
                        resultado.getString(3),
                        resultado.getString(4),
                        resultado.getInt(5)));
            }
            
        } catch (SQLException e) {
            System.out.println("error al cargar: " + e.getMessage());
        }
        return vacunas;
    }
    
    private Vacuna getModeloVacuna(){
        int id;
        if (txtId.getText().isEmpty()) {
            id =1;
        } else {
            id = Integer.parseInt(txtId.getText());
        }
        String nombre = txtNombre.getText();
        String descripcion = txtDescripcion.getText();
        String dosis = txtDosis.getText();
        int frecuencia = Integer.parseInt(txtFrecuencia.getText());
        Vacuna vacuna = new Vacuna(id, nombre, descripcion, dosis, frecuencia);
        return vacuna;
    }
    
    public void agregarVacuna(){
        if (txtNombre.getText().isEmpty() || txtDescripcion.getText().isEmpty() 
                || txtDosis.getText().isEmpty() || txtFrecuencia.getText().isEmpty()) {
            // Crear una alerta de advertencia si falta algún campo
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la vacuna");
            alert.showAndWait();
        } else {
            modeloVacuna = getModeloVacuna();

            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion().prepareCall("{call sp_agregarVacuna(?,?,?,?)}");
                enunciado.setString(1, modeloVacuna.getNombre());
                enunciado.setString(2, modeloVacuna.getDescripcion());
                enunciado.setString(3, modeloVacuna.getDosis());
                enunciado.setInt(4, modeloVacuna.getFrecuencia());
                enunciado.execute();
                cargarDatos();
                cambiarOriginal();
                habilitarDeshabilitarNodo();
                System.out.println(" Vacuna agregado correctamente");
            } catch (SQLException ex) {
                System.out.println(" error al agregar vacuna: " + ex.getSQLState());
                ex.printStackTrace();
            }
        }
    }
    
    
    public void editarVacuna(){
        if (txtNombre.getText().isEmpty() || txtDescripcion.getText().isEmpty() 
                || txtDosis.getText().isEmpty() || txtFrecuencia.getText().isEmpty()) {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la vacuna");
            alert.showAndWait();
        } else {
                modeloVacuna = getModeloVacuna();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion().prepareCall("{call sp_actualizarVacuna(?,?,?,?,?)}");
                enunciado.setInt(1, modeloVacuna.getId());
                enunciado.setString(2, modeloVacuna.getNombre());
                enunciado.setString(3, modeloVacuna.getDescripcion());
                enunciado.setString(4, modeloVacuna.getDosis());
                enunciado.setInt(5, modeloVacuna.getFrecuencia());
                enunciado.execute();
                cargarDatos();
                cambiarOriginal();
                habilitarDeshabilitarNodo();
                System.out.println("Vacuna editada correctamente");
            } catch (SQLException ex) {
                System.out.println(" error al editar la vacuna: " + ex.getSQLState());
                ex.printStackTrace();
            }
        }
    }
    
    public void eliminarVacuna(){
         Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Eliminacion de vacuna");
            alert.setHeaderText("Deceas eliminar esta vacuna");
            Optional<ButtonType> resultado = alert.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK){
            modeloVacuna = getModeloVacuna();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion().prepareCall("{call sp_eliminarVacuna(?)}");
                enunciado.setInt(1, modeloVacuna.getId());
                enunciado.execute();
                cargarDatos();
            } catch (SQLException e) {
                System.out.println(" error al eliminar " + e.getMessage());
                e.printStackTrace();
            }
        }
    }    
    
    public void limpiarTexto(){
        txtId.clear();
        txtNombre.clear();
        txtDescripcion.clear();
        txtDosis.clear();
        txtFrecuencia.clear();
    }
    
    public void btnRegresarActionEvent(ActionEvent evento){
         principal.getMenuPrincipalView();
    }
    
    @FXML
    private void cambiarNuevaVacuna(){
        if (null != accion) switch (accion) {
            case NINGUNA:
                cambiarGuardarEditar();
                accion = Acciones.AGREGAR;
                limpiarTexto();
                habilitarDeshabilitarNodo();
                break;
            case AGREGAR:
                System.out.println(" accion de metodo agregar ");
                agregarVacuna();
                break;
            case EDITAR:
                System.out.println(" Accion del metodo editar");
                editarVacuna();
                break;
            default:
                break;
        }
    }
    
    @FXML
    public void cambiarEdicionVacuna(){
        cambiarGuardarEditar();
        accion = Acciones.EDITAR;
        habilitarDeshabilitarNodo();
    }
    
    @FXML
    public void cambiarCancelarEliminarVacuna(){
        if (accion == Acciones.NINGUNA) {
            eliminarVacuna();
        } else if (accion == Acciones.AGREGAR || accion == Acciones.EDITAR) {
            cambiarOriginal();
            habilitarDeshabilitarNodo();
        }
    }
    
    @FXML
    private void btnSiguienteAccion(){
        int indice = tablaVacuna.getSelectionModel().getSelectedIndex();
        if (indice < listarVacunas.size()-1) {
            tablaVacuna.getSelectionModel().select(indice+1);
            getVacunaTextField();
        }
    }
    
    @FXML
    private void btnAnteriorAccion(){
        int indice = tablaVacuna.getSelectionModel().getSelectedIndex();
        if (indice > 0) {
            tablaVacuna.getSelectionModel().select(indice-1);
            getVacunaTextField();
        }
    }
    
    public void cambiarGuardarEditar(){
        btnNuevo.setText("Guardar");
        btnEliminar.setText("Cancelar");
        btnEditar.setDisable(true);
    }
    
    public void cambiarOriginal(){
        btnNuevo.setText("Nuevo");
        btnEliminar.setText("Eliminar");
        btnEditar.setDisable(false);
        accion = Acciones.NINGUNA;
    }
    
    private void cambiarEstado(boolean estado){
        
        txtNombre.setDisable(estado);
        txtDescripcion.setDisable(estado);
        txtDosis.setDisable(estado);
        txtFrecuencia.setDisable(estado);
    }
    
    private void habilitarDeshabilitarNodo(){
        boolean deshabilitado = txtNombre.isDisable();
        cambiarEstado(!deshabilitado);
        btnSiguiente.setDisable(deshabilitado);
        btnAnterior.setDisable(deshabilitado);
        tablaVacuna.setDisable(deshabilitado);
    }
    
     @FXML
    private void btnBuscarPorNombre(){
        //nuevo Arraylist -> obtener el texto -> usar for each del OL -> mostrar resultado
        ArrayList<Vacuna> resultadoBusqueda = new ArrayList<>();
        String nombreBuscado = txtBuscar.getText();
        for(Vacuna vacuna:listarVacunas){
            if (vacuna.getNombre().toLowerCase().contains(nombreBuscado.toLowerCase())) {
                resultadoBusqueda.add(vacuna);
            }
        }
        tablaVacuna.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (resultadoBusqueda.isEmpty()) {
            tablaVacuna.getSelectionModel().selectFirst();
        }
    }
    @FXML private void refrescarLIsta(ActionEvent evento) {
        txtBuscar.clear();
        tablaVacuna.setItems(listarVacunas);

   }
}
