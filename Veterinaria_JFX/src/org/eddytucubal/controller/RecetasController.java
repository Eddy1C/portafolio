
package org.eddytucubal.controller;

import java.net.URL;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import org.eddytucubal.database.Conexion;
import org.eddytucubal.model.Consulta;
import org.eddytucubal.model.Medicamento;
import org.eddytucubal.model.Receta;
import org.eddytucubal.system.Main;


/**
 * FXML Controller class
 *
 * @author edy14
 */
public class RecetasController implements Initializable {
 private Main principal;
    private ObservableList<Receta>listaRecetas;
    private Receta recetas;
    private Consulta consultas;
    private Medicamento medicamentos;
    private enum EstadoFormulario{
        AGREGAR, EDITAR, ELIMINAR, NINGUNO;
    }
    EstadoFormulario estadoActual = EstadoFormulario.NINGUNO;
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar;
    @FXML private TableView<Receta> tablaReceta;
    @FXML private TableColumn colIdReceta, colDosis, colFrecuencia, colDuracionDias, colIndicaciones, colIdConsulta, colIdMedicamento ; 
    @FXML private TextField txtIdReceta, txtDocis, txtFrecuencia, txtDuracionDias, txtIndicaciones, txtBuscar;
    @FXML private ComboBox<Consulta> cbxConsulta;
    @FXML private ComboBox<Medicamento> cbxMedicamento;

    public void setPrincipal(Main principal) {
        this.principal = principal;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        cargarTablaRecetas();
        cargarConsultaComboBox();
        cargarMedicamentoComboBox();
        tablaReceta.setOnMouseClicked(event -> cargarRecetaFormulario());
        actualizarEstadoFormulario(false);
        
    }

    private void configurarColumnas() {
        colIdReceta.setCellValueFactory(new PropertyValueFactory<Consulta, Integer>("idReceta"));
        colDosis.setCellValueFactory(new PropertyValueFactory<Consulta, LocalDate>("dosisReceta"));
        colFrecuencia.setCellValueFactory(new PropertyValueFactory<Consulta, String>("frecuenciaReceta"));
        colDuracionDias.setCellValueFactory(new PropertyValueFactory<Consulta, String>("duracionDias"));
        colIndicaciones.setCellValueFactory(new PropertyValueFactory<Consulta, String>("indicacionesReceta"));
        colIdConsulta.setCellValueFactory(new PropertyValueFactory<>("idConsulta"));
        colIdMedicamento.setCellValueFactory(new PropertyValueFactory<>("idMedicamento"));
    }

    private void cargarTablaRecetas() { 
        listaRecetas = FXCollections.observableArrayList(listarRecetas());
        tablaReceta.setItems(listaRecetas);
        tablaReceta.getSelectionModel().selectFirst();
        cargarRecetaFormulario();
    }
    
    public void cargarRecetaFormulario() {
        Receta recetaSeleccionada = tablaReceta.getSelectionModel().getSelectedItem();
        if (recetaSeleccionada != null) {
            txtIdReceta.setText(String.valueOf(recetaSeleccionada.getIdConsulta()));
            txtDocis.setText(recetaSeleccionada.getDosisReceta());
            txtFrecuencia.setText(recetaSeleccionada.getFrecuenciaReceta());
            txtDuracionDias.setText(String.valueOf(recetaSeleccionada.getDuracionDias()));
            txtIndicaciones.setText(recetaSeleccionada.getIndicacionesReceta());
            // Consulta
            for (Consulta consultas : cbxConsulta.getItems()){
                if (consultas.getIdConsulta()== recetaSeleccionada.getIdConsulta()) {
                    cbxConsulta.setValue(consultas);
                    break; 
                }
            }
            // Veterinario
            for (Medicamento medicamentos : cbxMedicamento.getItems()){
                if (medicamentos.getIdMedicamento()== recetaSeleccionada.getIdMedicamento()) {
                    cbxMedicamento.setValue(medicamentos);
                    break; 
                }
            }
        }
    }
    
    private void cargarConsultaComboBox(){
        ObservableList<Consulta> listarConsulta = FXCollections.observableArrayList();
        try {
            CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_listarConsultas()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                listarConsulta.add(new Consulta(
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
        cbxConsulta.setItems(listarConsulta);
    }
    
    private void cargarMedicamentoComboBox() {
        ObservableList<Medicamento> listarMedicamento = FXCollections.observableArrayList(); 
        try {
           CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_listarMedicamentos()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
               listarMedicamento.add(new Medicamento(
                    resultado.getInt("ID"),
                    resultado.getString("NOMBRE"),
                    resultado.getString("DESCRIPCION"),
                    resultado.getInt("STOCK"),
                    resultado.getDouble("PRECIO"),
                    resultado.getDate("VENCIMIENTO").toLocalDate(),
                    resultado.getInt("PROVEEDOR")));
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar: ");
             e.printStackTrace();
        }
        cbxMedicamento.setItems(listarMedicamento);
    }
    
    private ArrayList<Receta> listarRecetas() {
        ArrayList<Receta> recetas = new ArrayList<>();
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarRecetas()}";
            CallableStatement enunciado = conexion.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                recetas.add(new Receta(
                    resultado.getInt("ID"),
                    resultado.getString("DOSIS"),
                    resultado.getString("FRECUENCIA"),
                    resultado.getInt("DURACION"),
                    resultado.getString("INDICACIONES"),
                    resultado.getInt("CONSULTA"),
                    resultado.getInt("MEDICAMENTO"))); 
            }
        } catch (SQLException e) {
            System.out.println("Error al listar Recetas: ");
            e.printStackTrace();
        }
        return recetas;
    }
    
    private Receta cargarModeloReceta() {
        // Operador ternario
        int duracion = 0; 
        int codicoReceta = txtIdReceta.getText().isEmpty() ? 0 : Integer.parseInt(txtIdReceta.getText());
        Consulta consultaSeleccionada = cbxConsulta.getValue();
        Medicamento medicamentoSeleccionado = cbxMedicamento.getValue();
        
        return new Receta(codicoReceta, txtDocis.getText(), txtFrecuencia.getText(), duracion,
                txtIndicaciones.getText(), consultaSeleccionada.getIdMascota(), 
                medicamentoSeleccionado.getIdMedicamento());
    }    
    
    
     public boolean existeRecetaGuardar(int Consulta) {
        for (Receta recetas : listarRecetas()) {
            if (recetas.getIdConsulta() == Consulta) {
                return true;
            }
        }
        return false;
    }
    
    public boolean existeRecetaEditar(int Consulta, int codigoRecetas) {
        for (Receta recetas : listarRecetas()) {
            if (recetas.getIdReceta()!= codigoRecetas){
                if (recetas.getIdConsulta() == Consulta) {
                    return true;
                }
            }    
        }
        return false;
    }

    public void agregarNuevaReceta() {
       if (txtDocis.getText().isEmpty() || txtFrecuencia.getText().isEmpty() || txtDuracionDias.getText().isEmpty()
               || cbxConsulta.getValue() == null || cbxMedicamento.getValue() == null ){
            // Crear una alerta de advertencia si falta algún campo
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Receta");
            alert.showAndWait();
        } else if (existeRecetaGuardar(cbxConsulta.getValue().getIdConsulta())){
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Ya registrado");
            alerta.setHeaderText("Esta receta ya fue registrada, verifica la consuulta");
            alerta.setContentText("Por favor elija otra consulta");
            alerta.showAndWait();
            return;
        } else {
            recetas = cargarModeloReceta();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{call sp_agregarReceta(?,?,?,?,?,?)}");
                enunciado.setString(1, recetas.getDosisReceta());
                enunciado.setString(2, recetas.getFrecuenciaReceta());
                enunciado.setInt(3, recetas.getDuracionDias());
                enunciado.setString(4, recetas.getIndicacionesReceta());
                enunciado.setInt(5, recetas.getIdConsulta());
                enunciado.setInt(6, recetas.getIdMedicamento());
                cambiarOriginalCita();
                actualizarEstadoFormulario(false);
                int registrosAgregados = enunciado.executeUpdate();
                if (registrosAgregados > 0) {
                    System.out.println("Receta Agregada correctamente");
                    cargarTablaRecetas();
                    // tablaMascota.getSelectionModel().selectFirst();
                }
            } catch (SQLException e) {
                System.out.println("Error al agregar Receta: " + e.getMessage());
            }
        }
    }   

    public void editarReceta() {
        if (txtDocis.getText().isEmpty() || txtFrecuencia.getText().isEmpty() || txtDuracionDias.getText().isEmpty()
               || cbxConsulta.getValue() == null || cbxMedicamento.getValue() == null ){
            // Crear una alerta de advertencia si falta algún campo
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Receta");
            alert.showAndWait();
        } else if (existeRecetaEditar(cbxConsulta.getValue().getIdConsulta(),
                Integer.parseInt(txtIdReceta.getText()))){
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Ya registrado");
            alerta.setHeaderText("Esta receta ya fue registrada, verifica la consuulta");
            alerta.setContentText("Por favor elija otra consulta");
            alerta.showAndWait();
            return;
        } else {     
            recetas = cargarModeloReceta();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                        .prepareCall("{call sp_actualizarReceta(?,?,?,?,?,?,?)}");
                enunciado.setInt(1, recetas.getIdReceta());
                enunciado.setString(2, recetas.getDosisReceta());
                enunciado.setString(3, recetas.getFrecuenciaReceta());
                enunciado.setInt(4, recetas.getDuracionDias());
                enunciado.setString(5, recetas.getIndicacionesReceta());
                enunciado.setInt(6, recetas.getIdConsulta());
                enunciado.setInt(7, recetas.getIdMedicamento());
                enunciado.execute();
                cargarTablaRecetas();  
                cambiarOriginalCita();
                actualizarEstadoFormulario(false);
                tablaReceta.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al editar Receta: ");
                e.printStackTrace();
            }
        }    
    }

    public void eliminarReceta() {
         Alert alert = new Alert(AlertType.CONFIRMATION);
                alert.setTitle("Eliminacion de Rceta");
            alert.setHeaderText("Deceas eliminar esta Receta");
            Optional<ButtonType> resultado = alert.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK){
                recetas = tablaReceta.getSelectionModel().getSelectedItem();
            try {
                CallableStatement enucniado = Conexion.getInstancia().getConexion()
                        .prepareCall("{Call sp_eliminarReceta(?)}");
                enucniado.setInt(1, recetas.getIdConsulta());
                enucniado.execute();
                cargarTablaRecetas();
                tablaReceta.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al eliminar Receta");
                e.printStackTrace();
            }
        }
    }

    public void limpiarFormulario() {
        txtIdReceta.clear();
        txtDocis.clear();
        txtFrecuencia.clear();
        txtDuracionDias.clear();
        txtIndicaciones.clear();
        cbxConsulta.getSelectionModel().clearSelection();
        cbxMedicamento.getSelectionModel().clearSelection();
    }
    
    public void btnRegresarActionEvent(ActionEvent evento){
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
                System.out.println("Guardar nueva Consulta");
                agregarNuevaReceta();
                break; 
                
            case EDITAR:
                System.out.println("Editar nueva Consulta");
                editarReceta();
                break;
        }
    }
    
    
    @FXML private void cambiarEdicionReceta(){
        cambiarGuardarCancelar();
        estadoActual = EstadoFormulario.EDITAR;
        actualizarEstadoFormulario(true);
    }
    @FXML private void cambiarCancelarEliminarReceta() {
        if (estadoActual == EstadoFormulario.NINGUNO) {
            eliminarReceta(); 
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
        txtIdReceta.setDisable(true);
        txtDocis.setDisable(!activo);
        txtFrecuencia.setDisable(!activo);
        txtDuracionDias.setDisable(!activo);
        txtIndicaciones.setDisable(!activo);
        cbxConsulta.setDisable(!activo);
        cbxMedicamento.setDisable(!activo);
        tablaReceta.setDisable(activo);
        btnBuscar.setDisable(activo);
        txtBuscar.setDisable(activo);
    }
    
    @FXML private void btnSiguienteAccion(){
        int total  = tablaReceta.getItems().size();
        int indice = tablaReceta.getSelectionModel().getSelectedIndex();
        if (total > 0 ) {
            int siguiente = (indice + 1) % total;
            tablaReceta.getSelectionModel().select(siguiente);
            cargarRecetaFormulario();
        }
    }
    
    @FXML private void btnAnteriorAccion(){
        int total = tablaReceta.getItems().size();
        int indice = tablaReceta.getSelectionModel().getSelectedIndex();
        if (total > 0) {
            int anterior = (indice - 1 + total) % total;
            tablaReceta.getSelectionModel().select(anterior);
            cargarRecetaFormulario();
        }
    }
    
    @FXML private void buscarPorCodigo(ActionEvent evento){
        int codigo = Integer.parseInt(txtBuscar.getText());
        ArrayList<Receta> resultadoBusqueda = new ArrayList<>();
        for (Receta receta : listaRecetas ){
            if (receta.getIdConsulta() == codigo){
                resultadoBusqueda.add(receta);
            }
        }
        tablaReceta.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (!resultadoBusqueda.isEmpty()) {
            tablaReceta.getSelectionModel().selectFirst();
        }
    } 
    
    @FXML private void refrescarLIsta(ActionEvent evento) {
        txtBuscar.clear();
        tablaReceta.setItems(listaRecetas);

   }
   
    @FXML private void irAConsulta(ActionEvent evento) {
        principal.getConsultaView();
   }
    
    @FXML private void irAMedicamento(ActionEvent evento) {
        principal.getMedicamentoView();
   }
}