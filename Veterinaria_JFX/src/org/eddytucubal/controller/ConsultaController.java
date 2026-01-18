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
import org.eddytucubal.model.Consulta;
import org.eddytucubal.model.Mascota;
import org.eddytucubal.model.Veterinario;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author edy14
 */
public class ConsultaController implements Initializable {
    private Main principal;
    private ObservableList<Consulta>listaConsultas;
    private Consulta consulta;
    private Mascota mascotas;
    private Veterinario veterinarios;
    private enum EstadoFormulario{
        AGREGAR, EDITAR, ELIMINAR, NINGUNO;
    }
    EstadoFormulario estadoActual = EstadoFormulario.NINGUNO;
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar, btnRefresh;
    @FXML private TableView<Consulta> tablaConsulta;
    @FXML private TableColumn colIdConsulta, colFecha, colMotivo, colDiagnostico, colObservaciones, colIdMascota, colIdVeterinario ; 
    @FXML private TextField txtIdConsulta, txtMotivo, txtDiagnostico, txtObservaciones;
    @FXML private DatePicker dpFechaConsulta, dpBuscar;
    @FXML private ComboBox<Mascota> cbxMascota;
    @FXML private ComboBox<Veterinario> cbxVeterinario;

    public void setPrincipal(Main principal) {
        this.principal = principal;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        cargarTablaConsulta();
        cargarMascotaComboBox();
        cargarVeterinarioComboBox();
        tablaConsulta.setOnMouseClicked(event -> cargarConsultaFormulario());
        actualizarEstadoFormulario(false);
        
    }

    private void configurarColumnas() {
        colIdConsulta.setCellValueFactory(new PropertyValueFactory<Consulta, Integer>("idConsulta"));
        colFecha.setCellValueFactory(new PropertyValueFactory<Consulta, LocalDate>("fechaConsulta"));
        colMotivo.setCellValueFactory(new PropertyValueFactory<Consulta, String>("motivoConsulta"));
        colDiagnostico.setCellValueFactory(new PropertyValueFactory<Consulta, String>("diagnosticoConsulta"));
        colObservaciones.setCellValueFactory(new PropertyValueFactory<Consulta, String>("observacionesConsulta"));
        colIdMascota.setCellValueFactory(new PropertyValueFactory<>("idMascota"));
        colIdVeterinario.setCellValueFactory(new PropertyValueFactory<>("idVeterinario"));
    }

    private void cargarTablaConsulta() { 
        listaConsultas = FXCollections.observableArrayList(listarConsultas());
        tablaConsulta.setItems(listaConsultas);
        tablaConsulta.getSelectionModel().selectFirst();
        cargarConsultaFormulario();
    }
    
    public void cargarConsultaFormulario() {
        Consulta consultaSeleccionada = tablaConsulta.getSelectionModel().getSelectedItem();
        if (consultaSeleccionada != null) {
            txtIdConsulta.setText(String.valueOf(consultaSeleccionada.getIdConsulta()));
            dpFechaConsulta.setValue(consultaSeleccionada.getFechaConsulta());
            txtMotivo.setText(consultaSeleccionada.getMotivoConsulta());
            txtDiagnostico.setText(consultaSeleccionada.getDiagnosticoConsulta());
            txtObservaciones.setText(consultaSeleccionada.getObservacionesConsulta());
            // Mascota
            for (Mascota mascotas : cbxMascota.getItems()){
                if (mascotas.getIdMascota() == consultaSeleccionada.getIdMascota()) {
                    cbxMascota.setValue(mascotas);
                    break; 
                }
            }
            // Veterinario
            for (Veterinario veterinarios : cbxVeterinario.getItems()){
                if (veterinarios.getId() == consultaSeleccionada.getIdVeterinario()) {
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
    
    private ArrayList<Consulta> listarConsultas() {
        ArrayList<Consulta> consultas = new ArrayList<>();
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarConsultas()}";
            CallableStatement enunciado = conexion.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                consultas.add(new Consulta(
                    resultado.getInt("ID"),
                    resultado.getDate("FECHA CONSULTA").toLocalDate(),
                    resultado.getString("MOTIVO"),
                    resultado.getString("DIAGNOSTICO"),
                    resultado.getString("OBSERVACIONES"),
                    resultado.getInt("IdMascota"),
                    resultado.getInt("IdVeterinario"))); 
            }
        } catch (SQLException e) {
            System.out.println("Error al listar Consultas: ");
            e.printStackTrace();
        }
        return consultas;
    }
    
    private Consulta cargarModeloConsulta() {
        // Operador ternario
        int codicoConsulta = txtIdConsulta.getText().isEmpty() ? 0 : Integer.parseInt(txtIdConsulta.getText());
        Mascota mascotaSeleccionada = cbxMascota.getValue();
        Veterinario veterinarioSeleccionado = cbxVeterinario.getValue();
        
        return new Consulta(codicoConsulta, dpFechaConsulta.getValue(), txtMotivo.getText(), 
                txtDiagnostico.getText(), txtObservaciones.getText(), mascotaSeleccionada.getIdMascota(), 
                veterinarioSeleccionado.getId());
    }    
   
    public void agregarNuevaConsulta() {
        if (dpFechaConsulta.getValue() == null || txtMotivo.getText().isEmpty() || txtDiagnostico.getText().isEmpty()
                || txtObservaciones.getText().isEmpty() || cbxMascota.getValue() == null || cbxVeterinario.getValue() == null ){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Consulta");
            alert.showAndWait();
        } else {
            consulta = cargarModeloConsulta();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{call sp_agregarConsulta(?,?,?,?,?,?)}");
                enunciado.setDate(1, Date.valueOf(consulta.getFechaConsulta()));
                enunciado.setString(2, consulta.getMotivoConsulta());
                enunciado.setString(3, consulta.getDiagnosticoConsulta());
                enunciado.setString(4, consulta.getObservacionesConsulta());
                enunciado.setInt(5, consulta.getIdMascota());
                enunciado.setInt(6, consulta.getIdVeterinario());
                cambiarOriginalCita();
                actualizarEstadoFormulario(false);
                int registrosAgregados = enunciado.executeUpdate();
                if (registrosAgregados > 0) {
                    System.out.println("Consulta Agregada correctamente");
                    cargarTablaConsulta();
                    // tablaMascota.getSelectionModel().selectFirst();
                }
            } catch (SQLException e) {
                System.out.println("Error al agregar Consulta: " + e.getMessage());
            }
        }
    }   

    public void editarConsulta() {
        if (dpFechaConsulta.getValue() == null || txtMotivo.getText().isEmpty() || txtDiagnostico.getText().isEmpty()
                || txtObservaciones.getText().isEmpty() || cbxMascota.getValue() == null || cbxVeterinario.getValue() == null ){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Consulta");
            alert.showAndWait();
        } else {
            consulta = cargarModeloConsulta();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                        .prepareCall("{call sp_actualizarConsulta(?,?,?,?,?,?,?)}");
                enunciado.setInt(1, consulta.getIdConsulta());
                enunciado.setDate(2, Date.valueOf(consulta.getFechaConsulta())); 
                enunciado.setString(3, consulta.getMotivoConsulta());
                enunciado.setString(4, consulta.getDiagnosticoConsulta());
                enunciado.setString(5, consulta.getObservacionesConsulta());
                enunciado.setInt(6, consulta.getIdMascota());
                enunciado.setInt(7, consulta.getIdVeterinario());
                enunciado.execute();
                cargarTablaConsulta();  
                cambiarOriginalCita();
                actualizarEstadoFormulario(false);
                tablaConsulta.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al editar Consulta: ");
                e.printStackTrace();
            }
        }    
    }

    public void eliminarConsulta() {
         Alert alert = new Alert(AlertType.CONFIRMATION);
                alert.setTitle("Eliminacion de Consulta");
            alert.setHeaderText("Deceas eliminar esta Consulta");
            Optional<ButtonType> resultado = alert.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK){
                consulta = tablaConsulta.getSelectionModel().getSelectedItem();
            try {
                CallableStatement enucniado = Conexion.getInstancia().getConexion()
                        .prepareCall("{Call sp_eliminarConsulta(?)}");
                enucniado.setInt(1, consulta.getIdConsulta());
                enucniado.execute();
                cargarTablaConsulta();
                tablaConsulta.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al eliminar Mascota");
                e.printStackTrace();
            }
        }
    }

    public void limpiarFormulario() {
        txtIdConsulta.clear();
        dpFechaConsulta.setValue(null);
        txtMotivo.clear();
        txtDiagnostico.clear();
        txtObservaciones.clear();
        cbxMascota.getSelectionModel().clearSelection();
        cbxVeterinario.getSelectionModel().clearSelection();
    }
    
    public void regresarActionEvent(ActionEvent evento){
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
                System.out.println("Guardar nueva Consulta");
                agregarNuevaConsulta();
                break; 
                
            case EDITAR:
                System.out.println("Editar nueva Consulta");
                editarConsulta();
                break;
        }
    }
    
    
    @FXML private void cambiarEdicionConsulta(){
        cambiarGuardarCancelar();
        estadoActual = EstadoFormulario.EDITAR;
        actualizarEstadoFormulario(true);
    }
    @FXML private void cambiarCancelarEliminarConsulta() {
        if (estadoActual == EstadoFormulario.NINGUNO) {
            eliminarConsulta(); 
        } else if (estadoActual == EstadoFormulario.AGREGAR || estadoActual == EstadoFormulario.EDITAR){
            cambiarOriginalCita();
            actualizarEstadoFormulario(false);
        }
    }
    
    private void cambiarGuardarCancelar() {
    btnNuevo.setText("Guardar");
    btnEliminar.setText("Cancelar");
    btnEditar.setDisable(true);
    }

    private void cambiarOriginalCita() {
        btnNuevo.setText("Nuevo");
        btnEliminar.setText("Eliminar");
        btnEditar.setDisable(false);
        estadoActual = EstadoFormulario.NINGUNO;
    }
    
    private void actualizarEstadoFormulario(boolean activo){
        txtIdConsulta.setDisable(true);
        dpFechaConsulta.setDisable(!activo);
        txtMotivo.setDisable(!activo);
        txtDiagnostico.setDisable(!activo);
        txtObservaciones.setDisable(!activo);
        cbxMascota.setDisable(!activo);
        cbxVeterinario.setDisable(!activo);
        tablaConsulta.setDisable(activo);
        btnBuscar.setDisable(activo);
        dpBuscar.setDisable(activo);
    }
    
    @FXML private void btnSiguienteAccion(){
        int total  = tablaConsulta.getItems().size();
        int indice = tablaConsulta.getSelectionModel().getSelectedIndex();
        if (total > 0 ) {
            int siguiente = (indice + 1) % total;
            tablaConsulta.getSelectionModel().select(siguiente);
            cargarConsultaFormulario();
        }
    }
    
    @FXML private void btnAnteriorAccion(){
        int total = tablaConsulta.getItems().size();
        int indice = tablaConsulta.getSelectionModel().getSelectedIndex();
        if (total > 0) {
            int anterior = (indice - 1 + total) % total;
            tablaConsulta.getSelectionModel().select(anterior);
            cargarConsultaFormulario();
        }
    }
    
    @FXML private void buscarPorFecha(ActionEvent evento){
        LocalDate fecha  = dpBuscar.getValue();
        ArrayList<Consulta> resultadoBusqueda = new ArrayList<>();
        for (Consulta consulta : listaConsultas ){
            if (consulta.getFechaConsulta().equals(fecha)) {
                resultadoBusqueda.add(consulta);
            }
        }
        tablaConsulta.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (!resultadoBusqueda.isEmpty()) {
            tablaConsulta.getSelectionModel().selectFirst();
        }
    }
      
    @FXML private void refrescarLIsta(ActionEvent evento) {
        dpBuscar.setValue(null);
        tablaConsulta.setItems(listaConsultas);
   }
    
    @FXML private void irAMascotas(ActionEvent evento) {
        principal.getMascotaView();
   }
    
    @FXML private void irAVeterinario(ActionEvent evento) {
        principal.getVeterinarioView();
   }
}
