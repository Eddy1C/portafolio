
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import org.eddytucubal.database.Conexion;
import org.eddytucubal.model.Mascota;
import org.eddytucubal.model.Vacuna;
import org.eddytucubal.model.Vacunacion;
import org.eddytucubal.model.Veterinario;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author edy14
 */
public class VacunacionController implements Initializable {
    private Main principal;
    private ObservableList<Vacunacion>listaVacunacion;
    private Vacunacion vacunacion;
    private Mascota mascotas; 
    private Vacuna vacunas; 
    private Veterinario veterinarios;
    private enum EstadoFormulario{
        AGREGAR, EDITAR, ELIMINAR, NINGUNO;
    }
    EstadoFormulario estadoActual = EstadoFormulario.NINGUNO;
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar;
    @FXML private TableView<Vacunacion> tablaVacunacion;
    @FXML private TableColumn colIdVacunacion, colFechaAplicacion, colObservaciones, colMascota, colVacuna, colVeterinario ; 
    @FXML private TextField txtIdVacunacion, txtObservacion;
    @FXML private DatePicker dpFechaAplicacion, dpBuscar;
    @FXML private ComboBox<Mascota> cbxMascota;
    @FXML private ComboBox<Vacuna> cbxVacuna; 
    @FXML private ComboBox<Veterinario> cbxVeterinario;

    public void setPrincipal(Main principal) {
        this.principal = principal;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        cargarTablaVacunacion();
        cargarMascotaComboBox();
        cargarVacunaComboBox();
        cargarVeterinarioComboBox();
        tablaVacunacion.setOnMouseClicked(event -> cargarVacunacionFormulario());
        actualizarEstadoFormulario(false);
        
    }

    private void configurarColumnas() {
        colIdVacunacion.setCellValueFactory(new PropertyValueFactory<Vacunacion, Integer>("idVacunacion"));
        colFechaAplicacion.setCellValueFactory(new PropertyValueFactory<Vacunacion, LocalDate>("fechaAplicacion"));
        colObservaciones.setCellValueFactory(new PropertyValueFactory<Vacunacion, String>("ObservacionesVacuna"));
        colMascota.setCellValueFactory(new PropertyValueFactory<>("idMascota"));
        colVacuna.setCellValueFactory(new PropertyValueFactory<>("idVacuna"));
        colVeterinario.setCellValueFactory(new PropertyValueFactory<>("idVeterinario"));
    }
     
    private void cargarTablaVacunacion() { 
        listaVacunacion = FXCollections.observableArrayList(listarVacunacion());
        tablaVacunacion.setItems(listaVacunacion);
        tablaVacunacion.getSelectionModel().selectFirst();
        cargarVacunacionFormulario();
    }
    
    public void cargarVacunacionFormulario() {
        Vacunacion VacunacionSeleccionada = tablaVacunacion.getSelectionModel().getSelectedItem();
        if (VacunacionSeleccionada != null) {
            txtIdVacunacion.setText(String.valueOf(VacunacionSeleccionada.getIdVacunacion()));
            dpFechaAplicacion.setValue(VacunacionSeleccionada.getFechaAplicacion());
            txtObservacion.setText(VacunacionSeleccionada.getObservacionesVacuna());
            // Mascota
            for (Mascota mascotas : cbxMascota.getItems()){
                if (mascotas.getIdMascota() == VacunacionSeleccionada.getIdMascota()) {
                    cbxMascota.setValue(mascotas);
                    break; 
                }
            }
            
            // Vacuna
            for (Vacuna vacunas : cbxVacuna.getItems()){
                if (vacunas.getId() == VacunacionSeleccionada.getIdVacuna()) {
                    cbxVacuna.setValue(vacunas);
                }
            }
            // Veterinario
            for (Veterinario veterinarios : cbxVeterinario.getItems()){
                if (veterinarios.getId() == VacunacionSeleccionada.getIdVeterinario()) {
                    cbxVeterinario.setValue(veterinarios);
                    break; 
                }
            }
        }
    }
    
    private void cargarMascotaComboBox(){
        ObservableList<Mascota> listarMascota = FXCollections.observableArrayList();
        try {
            CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_listarMascotas()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                listarMascota.add(new Mascota(
                    resultado.getInt("ID"),
                    resultado.getString("NOMBRE"),
                    resultado.getString("ESPECIE"),
                    resultado.getString("RAZA"),
                    resultado.getString("SEXO"),
                    resultado.getDate("FECHA DE NACIMIENTO").toLocalDate(),
                    resultado.getString("COLOR"),
                    resultado.getDouble("PESO ACTUAL (KG)"),
                    resultado.getInt("IdCliente")));
            }
        } catch (SQLException e) {
            System.out.println("Erro al listar Mascota");
            e.printStackTrace();
        }
        cbxMascota.setItems(listarMascota);
    }
    
    private void cargarVacunaComboBox(){
        ObservableList<Vacuna> listarVacuna = FXCollections.observableArrayList(); 
        try {
           CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_listarVacunas()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
               listarVacuna.add(new Vacuna(
                        resultado.getInt(1),
                        resultado.getString(2),
                        resultado.getString(3),
                        resultado.getString(4),
                        resultado.getInt(5)));
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar: ");
             e.printStackTrace();
        }
        cbxVacuna.setItems(listarVacuna);
    }
    private void cargarVeterinarioComboBox() {
        ObservableList<Veterinario> listarVeterinario = FXCollections.observableArrayList(); 
        try {
           CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_listarVeterinarios()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
               listarVeterinario.add(new Veterinario(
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
            System.out.println("Error al cargar: ");
             e.printStackTrace();
        }
        cbxVeterinario.setItems(listarVeterinario);
    }
    
    private ArrayList<Vacunacion> listarVacunacion() {
        ArrayList<Vacunacion> vacunaciones = new ArrayList<>();
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarVacunaciones()}";
            CallableStatement enunciado = conexion.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                vacunaciones.add(new Vacunacion(
                    resultado.getInt("ID"),
                    resultado.getDate("FECHA").toLocalDate(),
                    resultado.getString("OBSERVACIONES"),
                    resultado.getInt("MASCOTA"),
                    resultado.getInt("VACUNA"),
                    resultado.getInt("VETERINARIO")));
            }
            
        } catch (SQLException e) {
            System.out.println("Error al listar Vacunacion: ");
            e.printStackTrace();
        }
        return vacunaciones;
    }
    
    private Vacunacion cargarModeloVacunacion() {
        
        int codigoVacunacion = txtIdVacunacion.getText().isEmpty() ? 0 : Integer.parseInt(txtIdVacunacion.getText());
        Mascota mascotaSeleccionada = cbxMascota.getValue();
        Vacuna vacunaSeleccionada = cbxVacuna.getValue();
        Veterinario veterinarioSeleccionado = cbxVeterinario.getValue();
        
        return new Vacunacion (codigoVacunacion, dpFechaAplicacion.getValue(),txtObservacion.getText(), 
                mascotaSeleccionada.getIdMascota(), vacunaSeleccionada.getId(), veterinarioSeleccionado.getId());
    }
    
     public boolean existeVacunacionGuardar(LocalDate fechaVacunacion, int Mascota) {
        for (Vacunacion vacunacion : listarVacunacion()) {
            if (vacunacion.getFechaAplicacion().equals(fechaVacunacion) &&
                vacunacion.getIdMascota() == Mascota) {
                return true;
            }
        }
        return false;
    }
    
    public boolean existeCitaEditar(LocalDate fechaVacunacion, int Mascota, int codigoVacunacion) {
        for (Vacunacion vacunacion : listarVacunacion()) {
            if (vacunacion.getIdVacunacion()!= codigoVacunacion){
                if (vacunacion.getFechaAplicacion().equals(fechaVacunacion) &&
                vacunacion.getIdMascota() == Mascota) {
                return true;
                }
            }    
        }
        return false;
    }

    public void agregarNuevaCita() {
        if (dpFechaAplicacion.getValue() == null || txtObservacion.getText().isEmpty() || cbxMascota.getValue() == null
                || cbxVeterinario.getValue() == null || cbxVacuna.getValue() == null){
            // Crear una alerta de advertencia si falta algún campo
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar una nueva Vacunacion");
            alert.showAndWait();
        } else if (existeVacunacionGuardar(dpFechaAplicacion.getValue(), cbxMascota.getValue().getIdMascota())){
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Ya registrado");
            alerta.setHeaderText("Esta mascota ya esta registrada con la misma fecha de Vacunacion");
            alerta.setContentText("Por favor verifique la fecha y mascota");
            alerta.showAndWait();
            return;
        } else {
            vacunacion = cargarModeloVacunacion();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{call sp_agregarVacunacion(?,?,?,?,?)}");
                enunciado.setDate(1, Date.valueOf(vacunacion.getFechaAplicacion())); 
                enunciado.setString(2, vacunacion.getObservacionesVacuna());
                enunciado.setInt(3, vacunacion.getIdMascota());
                enunciado.setInt(4, vacunacion.getIdVacuna());
                enunciado.setInt(5, vacunacion.getIdVeterinario());
                cambiarOriginalVacunacion();
                actualizarEstadoFormulario(false);
                int registrosAgregados = enunciado.executeUpdate();
                if (registrosAgregados > 0) {
                    System.out.println("Vacunacion Agregada correctamente");
                    cargarTablaVacunacion();
                    // tablaMascota.getSelectionModel().selectFirst();
                }
            } catch (SQLException e) {
                System.out.println("Error al agregar Cita: " + e.getMessage());
            }
        }
    }   

    public void editarCita() {
       if (dpFechaAplicacion.getValue() == null || txtObservacion.getText().isEmpty() || cbxMascota.getValue() == null
                || cbxVeterinario.getValue() == null || cbxVacuna.getValue() == null){
            
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar una nueva Vacunacion");
            alert.showAndWait();
        } else if (existeCitaEditar(dpFechaAplicacion.getValue(), cbxMascota.getValue().getIdMascota(), 
                Integer.parseInt(txtIdVacunacion.getText()))){
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Ya registrado");
            alerta.setHeaderText("Esta mascota ya esta registrada con la misma fecha de Vacunacion");
            alerta.setContentText("Por favor verifique la fecha y mascota");
            alerta.showAndWait();
            return;
        } else {     
            vacunacion = cargarModeloVacunacion();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                        .prepareCall("{call sp_actualizarVacunacion(?,?,?,?,?,?)}");
                enunciado.setInt(1, vacunacion.getIdVacunacion());
                enunciado.setDate(2, Date.valueOf(vacunacion.getFechaAplicacion())); 
                enunciado.setString(3, vacunacion.getObservacionesVacuna());
                enunciado.setInt(4, vacunacion.getIdMascota());
                enunciado.setInt(5, vacunacion.getIdVacuna());
                enunciado.setInt(6, vacunacion.getIdVeterinario());
                enunciado.execute();
                cargarTablaVacunacion();  
                cambiarOriginalVacunacion();
                actualizarEstadoFormulario(false);
                tablaVacunacion.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al editar Vacunacion: ");
                e.printStackTrace();
            }
        }    
    }

    public void eliminarVacunacion() {
         Alert alert = new Alert(AlertType.CONFIRMATION);
                alert.setTitle("Eliminacion de Vacunacion");
            alert.setHeaderText("Deceas eliminar esta Vacunacion");
            Optional<ButtonType> resultado = alert.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK){
            vacunacion = tablaVacunacion.getSelectionModel().getSelectedItem();
            try {
                CallableStatement enucniado = Conexion.getInstancia().getConexion()
                        .prepareCall("{Call sp_eliminarVacunacion(?)}");
                enucniado.setInt(1, vacunacion.getIdVacunacion());
                enucniado.execute();
                cargarTablaVacunacion();
                tablaVacunacion.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al eliminar Mascota");
                e.printStackTrace();
            }
        }
    }

    public void limpiarFormulario() {
        txtIdVacunacion.clear();
        dpFechaAplicacion.setValue(null);
        txtObservacion.clear();
        cbxMascota.getSelectionModel().clearSelection();
        cbxVacuna.getSelectionModel().clearSelection();
        cbxVeterinario.getSelectionModel().clearSelection();
    }
    
    public void btnRegresarActionEvent(ActionEvent evento){
        System.out.println("regreso a menu Principal");
        principal.getMenuPrincipalView();
    }
    
    @FXML private void agregarGuardar(){
         if (null != estadoActual)
        switch (estadoActual) {
            case NINGUNO:
                cambiarGuardarCancelar(); 
                estadoActual = EstadoFormulario.AGREGAR;
                limpiarFormulario();
                actualizarEstadoFormulario(true);      
                break;
                
            case AGREGAR:
                System.out.println("Guardar nueva cita");
                agregarNuevaCita();
                break; 
                
            case EDITAR:
                System.out.println("Editar nueva cita");
                editarCita();
                break;
        }
    }
    
    
    @FXML private void cambiarEdicionVacunacion(){
        cambiarGuardarCancelar();
        estadoActual = EstadoFormulario.EDITAR;
        actualizarEstadoFormulario(true);
    }
    @FXML private void cambiarCancelarEliminarVacunacion() {
        if (estadoActual == EstadoFormulario.NINGUNO) {
            eliminarVacunacion(); 
        } else if (estadoActual == EstadoFormulario.AGREGAR || estadoActual == EstadoFormulario.EDITAR){
            cambiarOriginalVacunacion();
            actualizarEstadoFormulario(false);
        }
    }
    
    private void cambiarGuardarCancelar() {
    btnNuevo.setText("Guardar");
    btnEliminar.setText("Cancelar");
    btnEditar.setDisable(true);
    }

    private void cambiarOriginalVacunacion() {
        btnNuevo.setText("Nuevo");
        btnEliminar.setText("Eliminar");
        btnEditar.setDisable(false);
        estadoActual = EstadoFormulario.NINGUNO;
    }
    
    private void actualizarEstadoFormulario(boolean activo){
        txtIdVacunacion.setDisable(true);
        dpFechaAplicacion.setDisable(!activo);
        txtObservacion.setDisable(!activo);
        cbxMascota.setDisable(!activo);
        cbxVacuna.setDisable(!activo);
        cbxVeterinario.setDisable(!activo);
        tablaVacunacion.setDisable(activo);
        btnBuscar.setDisable(activo);
        dpBuscar.setDisable(activo);
    }
    
    @FXML private void btnSiguienteAccion(){
        int total  = tablaVacunacion.getItems().size();
        int indice = tablaVacunacion.getSelectionModel().getSelectedIndex();
        if (total > 0 ) {
            int siguiente = (indice + 1) % total;
            tablaVacunacion.getSelectionModel().select(siguiente);
            cargarVacunacionFormulario();
        }
    }
    
    @FXML private void btnAnteriorAccion(){
        int total = tablaVacunacion.getItems().size();
        int indice = tablaVacunacion.getSelectionModel().getSelectedIndex();
        if (total > 0) {
            int anterior = (indice - 1 + total) % total;
            tablaVacunacion.getSelectionModel().select(anterior);
            cargarVacunacionFormulario();
        }
    }
    
    @FXML private void buscarPorFecha(ActionEvent evento){
        LocalDate fecha  = dpBuscar.getValue();
        ArrayList<Vacunacion> resultadoBusqueda = new ArrayList<>();
        for (Vacunacion vacunacion : listaVacunacion ){
            if (vacunacion.getFechaAplicacion().equals(fecha)) {
                resultadoBusqueda.add(vacunacion);
            }
        }
        tablaVacunacion.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (!resultadoBusqueda.isEmpty()) {
            tablaVacunacion.getSelectionModel().selectFirst();
        }
    }
    
    @FXML private void refrescarLIsta(ActionEvent evento) {
        dpBuscar.setValue(null);
        tablaVacunacion.setItems(listaVacunacion);

   }
   
    @FXML private void irAMascotas(ActionEvent evento) {
        principal.getMascotaView();
   }
    
    @FXML private void irAVeterinario(ActionEvent evento) {
        principal.getVeterinarioView();
   }
    
    @FXML private void irAVacuna(ActionEvent evento) {
        principal.getVeterinarioView();
   }
}
