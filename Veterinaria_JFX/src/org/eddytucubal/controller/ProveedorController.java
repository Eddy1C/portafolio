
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import org.eddytucubal.database.Conexion;
import org.eddytucubal.model.Proveedor;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author edy14
 */
public class ProveedorController implements Initializable {
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar;
    @FXML private TableView<Proveedor> tablaProveedor;
    @FXML private TableColumn colId, colNombre, colDireccion, colTelefono, colCorreo;
    @FXML private TextField txtId, txtNombre, txtDireccion, txtTelefono, txtCorreo, txtBuscar;
     
    private ObservableList<Proveedor> listarProveedores;
    private Main principal; 
    private Proveedor modeloProveedor;
    private enum Acciones {AGREGAR, EDITAR, ELIMINAR, NINGUNA}
    private Acciones accion = Acciones.NINGUNA;
     
    public void setPrincipal(Main principal){
        this.principal = principal;
    }
        
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setFormatoCeldasModelo(); 
        cargarDatos(); 
        
        tablaProveedor.setOnMouseClicked(eventHandler -> getProveedorTextField());
        
        txtId.setDisable(true);
        txtNombre.setDisable(true);
        txtDireccion.setDisable(true);
        txtTelefono.setDisable(true);
        txtCorreo.setDisable(true);
    }

   
    private void setFormatoCeldasModelo() {
        
        colId.setCellValueFactory(new PropertyValueFactory<Proveedor, Integer>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<Proveedor, String>("nombre"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<Proveedor, String>("direccion"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<Proveedor, String>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<Proveedor, String>("correo"));
    }

    private void cargarDatos() {
      ArrayList<Proveedor> proveedor = listarProveedores();
        listarProveedores = FXCollections.observableArrayList(proveedor);
        tablaProveedor.setItems(listarProveedores);
        tablaProveedor.getSelectionModel().selectFirst();
        getProveedorTextField();
    }
    
    public void getProveedorTextField(){
        Proveedor proveedorSeleccionado = tablaProveedor.getSelectionModel().getSelectedItem();
        if (proveedorSeleccionado != null) {
        
        txtId.setText(String.valueOf(proveedorSeleccionado.getId()));
        txtNombre.setText(proveedorSeleccionado.getNombre());
        txtDireccion.setText(proveedorSeleccionado.getDireccion());
        txtTelefono.setText(proveedorSeleccionado.getTelefono());
        txtCorreo.setText(proveedorSeleccionado.getCorreo());
        }
    }
    
    private ArrayList<Proveedor> listarProveedores () {
        ArrayList<Proveedor> proveedor = new ArrayList<>();
        try {
            Connection conexionv = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarProveedores()}";
            CallableStatement enunciado = conexionv.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {                
                proveedor.add(new Proveedor(
                        resultado.getInt(1),
                        resultado.getString(2),
                        resultado.getString(3),
                        resultado.getString(4),
                        resultado.getString(5)));
            }
            
        } catch (SQLException e) {
            System.out.println("error al cargar: " + e.getMessage());
        }
        return proveedor;
    }
    
    private Proveedor getModeloProveedor(){
        int id;
        if (txtId.getText().isEmpty()) {
            //verdadero
            id =1;
        } else {
            id = Integer.parseInt(txtId.getText());
        }
        String nombre = txtNombre.getText();
        String apellido = txtDireccion.getText();
        String telefono = txtTelefono.getText();
        String correo = txtCorreo.getText();
        Proveedor proveedor = new Proveedor(id, nombre, apellido, telefono, correo);
        
        return proveedor;
    }
    public boolean existeProveedorGuardar(String nombre, String correo) {
        for (Proveedor proveedor : listarProveedores) {
            if (proveedor.getNombre().equalsIgnoreCase(nombre) ||
                proveedor.getCorreo().equalsIgnoreCase(correo)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean existeProveedorEditar(String nombre, String correo, int codigo) {
        for (Proveedor proveedor : listarProveedores) {
            if (proveedor.getId() != codigo){
                if (proveedor.getNombre().equalsIgnoreCase(nombre) ||
                    proveedor.getCorreo().equalsIgnoreCase(correo)) {
                    return true;
                }
            }    
        }
        return false;
    }
    
    public void agregarProveedor(){
        if (txtNombre.getText().isEmpty() || txtDireccion.getText().isEmpty() 
                || txtTelefono.getText().isEmpty() || txtCorreo.getText().isEmpty()) {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar al Proveedor");
            alert.showAndWait();
        } else if (existeProveedorGuardar(txtNombre.getText(),txtCorreo.getText())) {
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Duplicado");
            alerta.setHeaderText("Este proveedor ya existe");
            alerta.setContentText("Ya hay un proveedor con el mismo nombre o correo");
            alerta.showAndWait();
            return;
        } else {
            modeloProveedor = getModeloProveedor();

            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion().prepareCall("{call sp_agregarProveedor(?,?,?,?)}");
                enunciado.setString(1, modeloProveedor.getNombre());
                enunciado.setString(2, modeloProveedor.getDireccion());
                enunciado.setString(3, modeloProveedor.getTelefono());
                enunciado.setString(4, modeloProveedor.getCorreo());
                enunciado.execute();
                cargarDatos();
                cambiarOriginal();
                habilitarDeshabilitarNodo();
                System.out.println(" Proveedor agregado correctamente");
            } catch (SQLException ex) {
                System.out.println(" error al agregar proveedor: " + ex.getSQLState());
                ex.printStackTrace();
            }
        }
    }
    
    
    public void editarProveedor(){
        if (txtNombre.getText().isEmpty() || txtDireccion.getText().isEmpty() 
                || txtTelefono.getText().isEmpty() || txtCorreo.getText().isEmpty()){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos para terminar de editar");
            alert.showAndWait();
        } else if (existeProveedorEditar(txtNombre.getText(),txtCorreo.getText(), 
                Integer.parseInt(txtId.getText()))) {
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Duplicado");
            alerta.setHeaderText("Este proveedor ya existe");
            alerta.setContentText("Ya hay un proveedor con el mismo nombre o correo");
            alerta.showAndWait();
            return; 
        } else{
                modeloProveedor = getModeloProveedor();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion().prepareCall("{call sp_actualizarProveedor(?,?,?,?,?)}");
                enunciado.setInt(1, modeloProveedor.getId());
                enunciado.setString(2, modeloProveedor.getNombre());
                enunciado.setString(3, modeloProveedor.getDireccion());
                enunciado.setString(4, modeloProveedor.getTelefono());
                enunciado.setString(5, modeloProveedor.getCorreo());
                enunciado.execute();
                cargarDatos();
                cambiarOriginal();
                habilitarDeshabilitarNodo();
                System.out.println(" Proveedor editado correctamente");
            } catch (SQLException ex) {
                System.out.println(" error al editar Proveedor: " + ex.getSQLState());
                ex.printStackTrace();
            }
        }
    }
    
    public void eliminarProveedor(){
         Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Eliminacion de Proveedor");
            alert.setHeaderText("Deceas eliminar este Proveedor");
            Optional<ButtonType> resultado = alert.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK){
            modeloProveedor = getModeloProveedor();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion().prepareCall("{call sp_eliminarProveedor(?)}");
                enunciado.setInt(1, modeloProveedor.getId());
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
        txtDireccion.clear();
        txtTelefono.clear();
        txtCorreo.clear();
    }
    
    public void btnRegresarActionEvent(ActionEvent evento){
        System.out.println("regreso a Administracion");
        principal.getAdministracionView();
    }
    @FXML
    private void cambiarNuevoProveedor(){
        if (null != accion) switch (accion) {
            case NINGUNA:
                cambiarGuardarEditar();
                accion = Acciones.AGREGAR;
                limpiarTexto();
                habilitarDeshabilitarNodo();
                break;
            case AGREGAR:
                System.out.println(" accion de metodo agregar ");
                agregarProveedor();
                break;
            case EDITAR:
                System.out.println(" Accion del metodo editar");
                editarProveedor();
                break;
            default:
                break;
        }
    }
    
    @FXML
    public void cambiarEdicionVeterinario(){
        cambiarGuardarEditar();
        accion = Acciones.EDITAR;
        habilitarDeshabilitarNodo();
    }
    
    @FXML
    public void cambiarCancelarEliminar(){
        if (accion == Acciones.NINGUNA) {
            eliminarProveedor();
        } else if (accion == Acciones.AGREGAR || accion == Acciones.EDITAR) {
            cambiarOriginal();
            habilitarDeshabilitarNodo();
        }
    }
    
    @FXML
    private void btnSiguienteAccion(){
        int indice = tablaProveedor.getSelectionModel().getSelectedIndex();
        if (indice < listarProveedores.size()-1) {
            tablaProveedor.getSelectionModel().select(indice+1);
            getProveedorTextField();
        }
    }
    
    @FXML
    private void btnAnteriorAccion(){
        int indice = tablaProveedor.getSelectionModel().getSelectedIndex();
        if (indice > 0) {
            tablaProveedor.getSelectionModel().select(indice-1);
            getProveedorTextField();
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
        txtDireccion.setDisable(estado);
        txtTelefono.setDisable(estado);
        txtCorreo.setDisable(estado);
    }
    
    private void habilitarDeshabilitarNodo(){
        boolean deshabilitado = txtNombre.isDisable();
        cambiarEstado(!deshabilitado);
        btnSiguiente.setDisable(deshabilitado);
        btnAnterior.setDisable(deshabilitado);
        tablaProveedor.setDisable(deshabilitado);
    }
    
    @FXML
    private void btnBuscarPorNombre(){
        ArrayList<Proveedor> resultadoBusqueda = new ArrayList<>();
        String nombreBuscado = txtBuscar.getText();
        for(Proveedor proveedor:listarProveedores){
            if (proveedor.getNombre().toLowerCase().contains(nombreBuscado.toLowerCase())) {
                resultadoBusqueda.add(proveedor);
            }
        }
        tablaProveedor.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (resultadoBusqueda.isEmpty()) {
            tablaProveedor.getSelectionModel().selectFirst();
        }
    }
}