
package org.eddytucubal.controller;

import java.net.URL;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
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
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import org.eddytucubal.database.Conexion;
import org.eddytucubal.model.Veterinario;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author informatica
 */
public class VeterinarioController implements Initializable {
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar;
    @FXML private TableView<Veterinario> tablaVeterinario;
    @FXML private TableColumn colId, colNombre, colApellido, colEspecialidad, colTelefono, colCorreo, colFechaIngreso, colEstado;
    @FXML private TextField txtId, txtNombre, txtApellido, txtEspecialidad, txtTelefono, txtCorreo, txtEstado, txtBuscar;
    @FXML private DatePicker dpFechaIngreso;
     
    private ObservableList<Veterinario> listarVeterinarios;
    private Main principal; 
    private Veterinario modeloVeterinario;
    private enum Acciones {AGREGAR, EDITAR, ELIMINAR, NINGUNA}
    private Acciones accion = Acciones.NINGUNA;
     
    public void setPrincipal(Main principal){
        this.principal = principal;
    }
        
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setFormatoCeldasModelo(); 
        cargarDatos(); 
        
        tablaVeterinario.setOnMouseClicked(eventHandler -> getVeterinarioTextField());
        
        txtId.setDisable(true);
        txtNombre.setDisable(true);
        txtApellido.setDisable(true);
        txtTelefono.setDisable(true);
        txtEspecialidad.setDisable(true);
        txtCorreo.setDisable(true);
        dpFechaIngreso.setDisable(true);
        txtEstado.setDisable(true);
        
    }

   
    private void setFormatoCeldasModelo() {
        
        colId.setCellValueFactory(new PropertyValueFactory<Veterinario, Integer>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<Veterinario, String>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<Veterinario, String>("apellido"));
        colEspecialidad.setCellValueFactory(new PropertyValueFactory<Veterinario, String>("especialidad"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<Veterinario, String>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<Veterinario, String>("correo"));
        colFechaIngreso.setCellValueFactory(new PropertyValueFactory<Veterinario, LocalDate>("fechaRegistro"));
        colEstado.setCellValueFactory(new PropertyValueFactory<Veterinario, String>("estado"));
        
    }

    private void cargarDatos() {
      ArrayList<Veterinario> veterinarios = ListarVeterinarios();
        listarVeterinarios = FXCollections.observableArrayList(veterinarios);
        tablaVeterinario.setItems(listarVeterinarios);
        tablaVeterinario.getSelectionModel().selectFirst();
        getVeterinarioTextField();
    }
    
    public void getVeterinarioTextField(){
        Veterinario veterinarioSeleccionado = tablaVeterinario.getSelectionModel().getSelectedItem();
        if (veterinarioSeleccionado != null) {
        
        txtId.setText(String.valueOf(veterinarioSeleccionado.getId()));
        txtNombre.setText(veterinarioSeleccionado.getNombre());
        txtApellido.setText(veterinarioSeleccionado.getApellido());
        txtEspecialidad.setText(veterinarioSeleccionado.getEspecialidad());
        txtTelefono.setText(veterinarioSeleccionado.getTelefono());
        txtCorreo.setText(veterinarioSeleccionado.getCorreo());
        dpFechaIngreso.setValue(veterinarioSeleccionado.getFechaRegistro());
        txtEstado.setText(veterinarioSeleccionado.getEstado());
        
        }
    }
    
    private ArrayList<Veterinario> ListarVeterinarios () {
        ArrayList<Veterinario> veterinario = new ArrayList<>();
        try {
            Connection conexionv = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarVeterinarios()}";
            CallableStatement enunciado = conexionv.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {                
                veterinario.add(new Veterinario(
                        resultado.getInt(1),
                        resultado.getString(2),
                        resultado.getString(3),
                        resultado.getString(4),
                        resultado.getString(5),
                        resultado.getString(6),
                        resultado.getDate(7).toLocalDate(),
                        resultado.getString(8)));
            }
            
        } catch (SQLException e) {
            System.out.println("error al cargar: " + e.getMessage());
        }
        return veterinario;
    }
    
    private Veterinario getModeloVeterinario(){
        int id;
        if (txtId.getText().isEmpty()) {
            //verdadero
            id =1;
        } else {
            id = Integer.parseInt(txtId.getText());
        }
        String nombre = txtNombre.getText();
        String apellido = txtApellido.getText();
        String especialidad = txtEspecialidad.getText();
        String telefono = txtTelefono.getText();
        String correo = txtCorreo.getText();
        LocalDate fechaRegistro = dpFechaIngreso.getValue();
        String estado = txtEstado.getText();
        Veterinario veterinario = new Veterinario(id, nombre, apellido, especialidad, telefono, correo, fechaRegistro, estado);
        
        return veterinario;
    }
    public boolean existeVeterinarioGuardar(String nombre, String apellido, String correo) {
        for (Veterinario veterinario : listarVeterinarios) {
            if (veterinario.getNombre().equalsIgnoreCase(nombre) &&
                veterinario.getApellido().equalsIgnoreCase(apellido) ||
                veterinario.getCorreo().equalsIgnoreCase(correo)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean existeVeterinarioEditar(String nombre, String apellido, String correo, int codigo) {
        for (Veterinario veterinario : listarVeterinarios) {
            if (veterinario.getId() != codigo){
                if (veterinario.getNombre().equalsIgnoreCase(nombre) &&
                    veterinario.getApellido().equalsIgnoreCase(apellido) ||
                    veterinario.getCorreo().equalsIgnoreCase(correo)) {
                    return true;
                }
            }    
        }
        return false;
    }
    
    public void agregarVeterinario(){
        if (txtNombre.getText().isEmpty() || txtApellido.getText().isEmpty() 
                || txtTelefono.getText().isEmpty() || txtCorreo.getText().isEmpty() 
                || txtEspecialidad.getText().isEmpty()|| dpFechaIngreso.getValue()
                == null || txtEstado.getText().isEmpty()) {
            // Crear una alerta de advertencia si falta algún campo
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar el veterinario");
            alert.showAndWait();
        } else if (existeVeterinarioGuardar(txtNombre.getText(), txtApellido.getText(),txtCorreo.getText())) {
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Duplicado");
            alerta.setHeaderText("Este veterinario ya existe");
            alerta.setContentText("Ya hay un veterinario con el mismo nombre y apellido o correo");
            alerta.showAndWait();
            return;
        } else {
            modeloVeterinario = getModeloVeterinario();

            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion().prepareCall("{call sp_agregarVeterinarios(?,?,?,?,?,?,?)}");
                enunciado.setString(1, modeloVeterinario.getNombre());
                enunciado.setString(2, modeloVeterinario.getApellido());
                enunciado.setString(3, modeloVeterinario.getEspecialidad());
                enunciado.setString(4, modeloVeterinario.getTelefono());
                enunciado.setString(5, modeloVeterinario.getCorreo());
                enunciado.setDate(6, Date.valueOf(modeloVeterinario.getFechaRegistro()));
                enunciado.setString(7, modeloVeterinario.getEstado());
                enunciado.execute();
                cargarDatos();
                cambiarOriginal();
                habilitarDeshabilitarNodo();
                System.out.println(" Veterinario agregado correctamente");
            } catch (SQLException ex) {
                System.out.println(" error al agregar Veterinario: " + ex.getSQLState());
                ex.printStackTrace();
            }
        }
    }
    
    
    public void editarVeterinario(){
        if (txtNombre.getText().isEmpty() || txtApellido.getText().isEmpty() 
                || txtTelefono.getText().isEmpty() || txtCorreo.getText().isEmpty() 
                || txtEspecialidad.getText().isEmpty()|| dpFechaIngreso.getValue()
                == null || txtEstado.getText().isEmpty()) {
           
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos para terminar de editar");
            alert.showAndWait();
        } else if (existeVeterinarioEditar(txtNombre.getText(), txtApellido.getText(), 
                txtCorreo.getText(), Integer.parseInt(txtId.getText()))) {
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Duplicado");
            alerta.setHeaderText("Este veterinario ya existe");
            alerta.setContentText("Ya hay un veterinario con el mismo nombre y apellido o correo");
            alerta.showAndWait();
            return; 
        } else{
                modeloVeterinario = getModeloVeterinario();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion().prepareCall("{call sp_actualizarVeterinarios(?,?,?,?,?,?,?,?)}");
                enunciado.setInt(1, modeloVeterinario.getId());
                enunciado.setString(2, modeloVeterinario.getNombre());
                enunciado.setString(3, modeloVeterinario.getApellido());
                enunciado.setString(4, modeloVeterinario.getEspecialidad());
                enunciado.setString(5, modeloVeterinario.getTelefono());
                enunciado.setString(6, modeloVeterinario.getCorreo());
                enunciado.setDate(7, Date.valueOf(modeloVeterinario.getFechaRegistro()));
                enunciado.setString(8, modeloVeterinario.getEstado());
                enunciado.execute();
                cargarDatos();
                cambiarOriginal();
                habilitarDeshabilitarNodo();
                System.out.println(" Veterinario editado correctamente");
            } catch (SQLException ex) {
                System.out.println(" error al editar Veterinario: " + ex.getSQLState());
                ex.printStackTrace();
            }
        }
    }
    
    public void eliminarVeterinario(){
         Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Eliminacion de Veterinario");
            alert.setHeaderText("Deceas eliminar este Veterinario");
            Optional<ButtonType> resultado = alert.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK){
            modeloVeterinario = getModeloVeterinario();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion().prepareCall("{call sp_eliminarVeterinarios(?)}");
                enunciado.setInt(1, modeloVeterinario.getId());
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
        txtApellido.clear();
        txtTelefono.clear();
        txtEspecialidad.clear();
        txtCorreo.clear();
        dpFechaIngreso.setValue(null);
        txtEstado.clear();
    }
    
    public void btnRegresarActionEvent(ActionEvent evento){
        System.out.println("regreso a Administracion");
        principal.getAdministracionView();
    }
    @FXML
    private void cambiarNuevoVeterinario(){
        if (null != accion) switch (accion) {
            case NINGUNA:
                cambiarGuardarEditar();
                accion = Acciones.AGREGAR;
                limpiarTexto();
                habilitarDeshabilitarNodo();
                break;
            case AGREGAR:
                System.out.println(" accion de metodo agregar ");
                agregarVeterinario();
                break;
            case EDITAR:
                System.out.println(" Accion del metodo editar");
                editarVeterinario();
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
            eliminarVeterinario();
        } else if (accion == Acciones.AGREGAR || accion == Acciones.EDITAR) {
            cambiarOriginal();
            habilitarDeshabilitarNodo();
        }
    }
    
    @FXML
    private void btnSiguienteAccion(){
        //en donde estamos (index),
        int indice = tablaVeterinario.getSelectionModel().getSelectedIndex();
        if (indice < listarVeterinarios.size()-1) {
            tablaVeterinario.getSelectionModel().select(indice+1);
            getVeterinarioTextField();
        }
    }
    
    @FXML
    private void btnAnteriorAccion(){
        int indice = tablaVeterinario.getSelectionModel().getSelectedIndex();
        if (indice > 0) {
            tablaVeterinario.getSelectionModel().select(indice-1);
            getVeterinarioTextField();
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
        txtApellido.setDisable(estado);
        txtTelefono.setDisable(estado);
        txtCorreo.setDisable(estado);
        txtEspecialidad.setDisable(estado);
        dpFechaIngreso.setDisable(estado);
        txtEstado.setDisable(estado);
    }
    
    private void habilitarDeshabilitarNodo(){
        boolean deshabilitado = txtNombre.isDisable();
        cambiarEstado(!deshabilitado);
        btnSiguiente.setDisable(deshabilitado);
        btnAnterior.setDisable(deshabilitado);
        tablaVeterinario.setDisable(deshabilitado);
    }
    
    @FXML
    private void btnBuscarPorNombre(){
        ArrayList<Veterinario> resultadoBusqueda = new ArrayList<>();
        String nombreBuscado = txtBuscar.getText();
        for(Veterinario veterinario:listarVeterinarios){
            if (veterinario.getNombre().toLowerCase().contains(nombreBuscado.toLowerCase())) {
                resultadoBusqueda.add(veterinario);
            }
        }
        tablaVeterinario.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (resultadoBusqueda.isEmpty()) {
            tablaVeterinario.getSelectionModel().selectFirst();
        }
    }
    
    @FXML private void refrescarLIsta(ActionEvent evento) {
        txtBuscar.clear();
        tablaVeterinario.setItems(listarVeterinarios);

   }
}
