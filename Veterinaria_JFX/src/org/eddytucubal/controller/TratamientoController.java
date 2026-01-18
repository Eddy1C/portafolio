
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
import org.eddytucubal.model.Tratamiento;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author edy14
 */
public class TratamientoController implements Initializable {
    private Main principal;
    private ObservableList<Tratamiento>listaTratamiento;
    private Tratamiento tratamiento;
    private Consulta consultas;
    private enum EstadoFormulario{
        AGREGAR, EDITAR, ELIMINAR, NINGUNO;
    }
    EstadoFormulario estadoActual = EstadoFormulario.NINGUNO;
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar;
    @FXML private TableView<Tratamiento> tablaTratamiento;
    @FXML private TableColumn colIdTratamiento, colDescripcion, colFechaInicioTratamiento, colMedicamentosIndicaddos, colIdConsulta;
    @FXML private TextField txtIdTratamiento, txtDescripcion, txtMedicamentoIndicado;
    @FXML private DatePicker dpFechaInicioTratamiento, dpBuscar;
    @FXML private ComboBox<Consulta> cbxConsulta; 

    public void setPrincipal(Main principal) {
        this.principal = principal;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        cargarTablaTratamiento();
        cargarConsultaComboBox();
        tablaTratamiento.setOnMouseClicked(event -> cargarTratamientoFormulario());
        actualizarEstadoFormulario(false);
        
    }

    private void configurarColumnas() {
        colIdTratamiento.setCellValueFactory(new PropertyValueFactory<Tratamiento, Integer>("id"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<Tratamiento, String>("descripcion"));
        colFechaInicioTratamiento.setCellValueFactory(new PropertyValueFactory<Tratamiento, LocalDate>("fechaTratamiento"));
        colMedicamentosIndicaddos.setCellValueFactory(new PropertyValueFactory<Tratamiento, String>("MedicamentosIndicados"));
        colIdConsulta .setCellValueFactory(new PropertyValueFactory<Tratamiento, Integer>("idConsulta"));
        
    }
    
    private void cargarTablaTratamiento() {
        listaTratamiento = FXCollections.observableArrayList(listarTratamientos());
        tablaTratamiento.setItems(listaTratamiento);
        tablaTratamiento.getSelectionModel().selectFirst();
        cargarTratamientoFormulario();
    }
    
    public void cargarTratamientoFormulario() {
        Tratamiento tratamientoSeleccionado = tablaTratamiento.getSelectionModel().getSelectedItem();
        if (tratamientoSeleccionado != null) {
            txtIdTratamiento.setText(String.valueOf(tratamientoSeleccionado.getId()));
            txtDescripcion.setText(tratamientoSeleccionado.getDescripcion());
            dpFechaInicioTratamiento.setValue(tratamientoSeleccionado.getFechaTratamiento());
            txtMedicamentoIndicado.setText(tratamientoSeleccionado.getMedicamentosIndicados());
            for (Consulta consulta : cbxConsulta.getItems()){
                if (consulta.getIdConsulta() == tratamientoSeleccionado.getIdConsulta()) {
                    cbxConsulta.setValue(consulta);
                    break; 
                }
            }
        }
    }
    
    private void cargarConsultaComboBox(){
        ObservableList<Consulta> listarConsultas = FXCollections.observableArrayList();
        try {
            CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_listarConsultas()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                listarConsultas.add(new Consulta(
                    resultado.getInt("ID"),
                    resultado.getDate("FECHA CONSULTA").toLocalDate(),
                    resultado.getString("MOTIVO"),
                    resultado.getString("DIAGNOSTICO"),
                    resultado.getString("OBSERVACIONES"),
                    resultado.getInt("IdMascota"),
                    resultado.getInt("IdVeterinario"))); 
                    
            }
        } catch (SQLException e) {
            System.out.println("Erro al listar Consulta");
            e.printStackTrace();
        }
        cbxConsulta.setItems(listarConsultas);
    }
    
    private ArrayList<Tratamiento> listarTratamientos() {
        ArrayList<Tratamiento> tratamientos = new ArrayList<>();
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarTratamientos()}";
            CallableStatement enunciado = conexion.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                tratamientos.add(new Tratamiento(
                    resultado.getInt("ID"),
                    resultado.getString("DESCRIPCION"),
                    resultado.getDate("FECHA DE INICIO").toLocalDate(),
                    resultado.getString("MEDICAMENTOS"),
                    resultado.getInt("CONSULTA")));
            }
            
        } catch (SQLException e) {
            System.out.println("Error al listar Consulta: ");
            e.printStackTrace();
        }
        return tratamientos;
    }

    
    private Tratamiento cargarModeloTratamiento() {
        // Operador ternario
        int codigoTratamiento = txtIdTratamiento.getText().isEmpty() ? 0 : Integer.parseInt(txtIdTratamiento.getText());
        Consulta consultaSeleccionada = cbxConsulta.getValue();
        
        return new Tratamiento(codigoTratamiento, txtDescripcion.getText(), dpFechaInicioTratamiento.getValue(),
                txtMedicamentoIndicado.getText(), consultaSeleccionada.getIdConsulta());
    }
    
     public boolean existeTratamientoGuardar(int Consulta) {
        for (Tratamiento tratamientos : listarTratamientos()) {
            if (tratamientos.getIdConsulta() == Consulta) {
                return true;
            }
        }
        return false;
    }
    
    public boolean existeTratamientoEditar(int Consulta, int codigoTratamientos) {
        for (Tratamiento tratamientos : listarTratamientos()) {
            if (tratamientos.getId()!= codigoTratamientos){
                if (tratamientos.getIdConsulta() == Consulta) {
                    return true;
                }
            }    
        }
        return false;
    }

    
    public void agregarNuevoTratamiento() {
        if (txtDescripcion.getText().isEmpty() || txtMedicamentoIndicado.getText().isEmpty()
                || dpFechaInicioTratamiento.getValue() == null || cbxConsulta.getValue() == null ){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar el tratamiento");
            alert.showAndWait();
        } else if (existeTratamientoGuardar(cbxConsulta.getValue().getIdConsulta())){
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Duplicado");
            alerta.setHeaderText("Este tratamiento ya fue aplicado a otra consulta");
            alerta.setContentText("Por favor revise el tratamiento y consulta");
            alerta.showAndWait();
            return;
        } else {
            tratamiento = cargarModeloTratamiento();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{call sp_agregarTratamiento(?,?,?,?)}");
                enunciado.setString(1, tratamiento.getDescripcion());
                enunciado.setDate(2, Date.valueOf(tratamiento.getFechaTratamiento()));
                enunciado.setString(3, tratamiento.getMedicamentosIndicados());
                enunciado.setInt(4, tratamiento.getIdConsulta());
                cambiarOriginalTratamiento();
                actualizarEstadoFormulario(false);
                int registrosAgregados = enunciado.executeUpdate();
                if (registrosAgregados > 0) {
                    System.out.println("Tratamiento Agregado correctamente");
                    cargarTablaTratamiento();                }
            } catch (SQLException e) {
                System.out.println("Error al agregar Tratamiento: " + e.getMessage());
            }
        }
    }

    public void editarTratamiento() {
        if (txtDescripcion.getText().isEmpty() || txtMedicamentoIndicado.getText().isEmpty()
                || dpFechaInicioTratamiento.getValue() == null || cbxConsulta.getValue() == null ){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar el tratamiento");
            alert.showAndWait();
        } else if (existeTratamientoEditar(cbxConsulta.getValue().getIdConsulta(),
                Integer.parseInt(txtIdTratamiento.getText()))){
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Duplicado");
            alerta.setHeaderText("Este tratamiento ya fue aplicado a otra consulta");
            alerta.setContentText("Por favor revise el tratamiento y consulta");
            alerta.showAndWait();
            return;
        } else {    
            tratamiento = cargarModeloTratamiento();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                        .prepareCall("{call sp_actualizarTratamiento(?,?,?,?,?)}");
                enunciado.setInt(1, tratamiento.getId());
                enunciado.setString(2, tratamiento.getDescripcion());
                enunciado.setDate(3, Date.valueOf(tratamiento.getFechaTratamiento()));
                enunciado.setString(4, tratamiento.getMedicamentosIndicados());
                enunciado.setInt(5, tratamiento.getIdConsulta());
                enunciado.execute();
                cargarTablaTratamiento();
                cambiarOriginalTratamiento();
                actualizarEstadoFormulario(false);
                tablaTratamiento.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al editar Tratamiento: ");
                e.printStackTrace();
            }
        }
    }

    public void eliminarTratamiento() {
         Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Eliminacion de Tratamiento");
            alert.setHeaderText("Deceas eliminar este Tratamiento");
            Optional<ButtonType> resultado = alert.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK){
                tratamiento = tablaTratamiento.getSelectionModel().getSelectedItem();
            try {
                CallableStatement enucniado = Conexion.getInstancia().getConexion()
                        .prepareCall("{Call sp_eliminarTratamiento(?)}");
                enucniado.setInt(1, tratamiento.getId());
                enucniado.execute();
                cargarTablaTratamiento();
                tablaTratamiento.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al eliminar Mascota");
                e.printStackTrace();
            }
        }
    }

    public void limpiarFormulario() {
        txtIdTratamiento.clear();
        txtDescripcion.clear();
        dpFechaInicioTratamiento.setValue(null);
        txtMedicamentoIndicado.clear();
        cbxConsulta.getSelectionModel().clearSelection();
    }
    
    public void btnRegresarActionEvent(ActionEvent evento){
        System.out.println("regreso a Administracion");
        principal.getAdministracionView();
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
                System.out.println("Guardar nuevo Tratamiento");
                agregarNuevoTratamiento();
                break; 
                
            case EDITAR:
                System.out.println("Editar nuevo Tratamiento");
                editarTratamiento();
                break;
        }
    }
    
    @FXML private void cambiarEdicionTratamiento(){
        cambiarGuardarCancelar();
        estadoActual = EstadoFormulario.EDITAR;
        actualizarEstadoFormulario(true);
    }
    @FXML private void cambiarCancelarEliminarTratamiento() {
        if (estadoActual == EstadoFormulario.NINGUNO) {
            eliminarTratamiento(); 
        } else if (estadoActual == EstadoFormulario.AGREGAR || estadoActual == EstadoFormulario.EDITAR){
            cambiarOriginalTratamiento();
            actualizarEstadoFormulario(false);
        }
    }
    
    private void cambiarGuardarCancelar() {
    btnNuevo.setText("Guardar");
    btnEliminar.setText("Cancelar");
    btnEditar.setDisable(true);
    }

    private void cambiarOriginalTratamiento() {
        btnNuevo.setText("Nuevo");
        btnEliminar.setText("Eliminar");
        btnEditar.setDisable(false);
        estadoActual = EstadoFormulario.NINGUNO;
    }
    
    private void actualizarEstadoFormulario(boolean activo){
        txtIdTratamiento.setDisable(true);
        txtDescripcion.setDisable(!activo);
        dpFechaInicioTratamiento.setDisable(!activo);
        txtMedicamentoIndicado.setDisable(!activo);
        cbxConsulta.setDisable(!activo);
        tablaTratamiento.setDisable(activo);
        btnBuscar.setDisable(activo);
        dpBuscar.setDisable(activo);
    }
    
    @FXML private void btnSiguienteAccion(){
        int total  = tablaTratamiento.getItems().size();
        int indice = tablaTratamiento.getSelectionModel().getSelectedIndex();
        if (total > 0 ) {
            int siguiente = (indice + 1) % total;
            tablaTratamiento.getSelectionModel().select(siguiente);
            cargarTratamientoFormulario();
        }
    }
    
    @FXML private void btnAnteriorAccion(){
        int total = tablaTratamiento.getItems().size();
        int indice = tablaTratamiento.getSelectionModel().getSelectedIndex();
        if (total > 0) {
            int anterior = (indice - 1 + total) % total;
            tablaTratamiento.getSelectionModel().select(anterior);
            cargarTratamientoFormulario();
        }
    }
    
    @FXML private void buscarPorFecha(ActionEvent evento){
        LocalDate fecha  = dpBuscar.getValue();
        ArrayList<Tratamiento> resultadoBusqueda = new ArrayList<>();
        for (Tratamiento tratamiento : listarTratamientos() ){
            if (tratamiento.getFechaTratamiento().equals(fecha)) {
                resultadoBusqueda.add(tratamiento);
            }
        }
        tablaTratamiento.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (!resultadoBusqueda.isEmpty()) {
            tablaTratamiento.getSelectionModel().selectFirst();
        }
    }
    
    @FXML private void refrescarLIsta(ActionEvent evento) {
        dpBuscar.setValue(null);
        tablaTratamiento.setItems(listaTratamiento);

   }
   
    @FXML private void irAConsulta(ActionEvent evento) {
        principal.getConsultaView();
   }
}
