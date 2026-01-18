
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
import org.eddytucubal.model.Medicamento;
import org.eddytucubal.model.Proveedor;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author edy14
 */
public class MedicamentoController implements Initializable {
     private Main principal;
    private ObservableList<Medicamento>listaMedicamento;
    private Medicamento medicamento;
    private Proveedor proveedor;
    private enum EstadoFormulario{
        AGREGAR, EDITAR, ELIMINAR, NINGUNO;
    }
    EstadoFormulario estadoActual = EstadoFormulario.NINGUNO;
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar;
    @FXML private TableView<Medicamento> tablaMedicameto;
    @FXML private TableColumn colIdMedicamento, colNombreMedicamento, Coldescripcion, ColStock, colPrecioUnitario, 
            colFechaVencimiento, colIdProveedor;
    @FXML private TextField txtIdMedicamento, txtNombreMedicamento, txtDescripcion, txtStock, txtPrecioUnitario, txtBuscar;
    @FXML private DatePicker dpFechaVencimiento;
    @FXML private ComboBox<Proveedor> cbxProveedor;

    public void setPrincipal(Main principal) {
        this.principal = principal;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        cargarTablaMedicamento();
        cargarProveedorComboBox();
        tablaMedicameto.setOnMouseClicked(event -> cargarCompraFormulario());
        actualizarEstadoFormulario(false);
        
    }

    private void configurarColumnas() {
        colIdMedicamento.setCellValueFactory(new PropertyValueFactory<Medicamento, Integer>("idMedicamento"));
        colNombreMedicamento.setCellValueFactory(new PropertyValueFactory<Medicamento, String>("nombreMedicamento"));
        Coldescripcion.setCellValueFactory(new PropertyValueFactory<Medicamento, String>("descripcionMedicamento"));
        ColStock.setCellValueFactory(new PropertyValueFactory<Medicamento, Integer>("Stock"));
        colPrecioUnitario.setCellValueFactory(new PropertyValueFactory<Medicamento, Double>("precioUnitario"));
        colFechaVencimiento.setCellValueFactory(new PropertyValueFactory<Medicamento, LocalDate>("fechaVencimiento"));
        colIdProveedor.setCellValueFactory(new PropertyValueFactory<Medicamento, Integer>("idProveedor"));
    }
    
    private void cargarTablaMedicamento() {
        listaMedicamento = FXCollections.observableArrayList(listarMedicamentos());
        tablaMedicameto.setItems(listaMedicamento);
        tablaMedicameto.getSelectionModel().selectFirst();
        cargarCompraFormulario();
    }
    
    public void cargarCompraFormulario() {
        Medicamento medicamentoSeleccionado = tablaMedicameto.getSelectionModel().getSelectedItem();
        if (medicamentoSeleccionado != null) {
            txtIdMedicamento.setText(String.valueOf(medicamentoSeleccionado.getIdMedicamento()));
            txtNombreMedicamento.setText(medicamentoSeleccionado.getNombreMedicamento());
            txtDescripcion.setText(medicamentoSeleccionado.getDescripcionMedicamento());
            txtStock.setText(String.valueOf(medicamentoSeleccionado.getStock()));
            txtPrecioUnitario.setText(String.valueOf(medicamentoSeleccionado.getPrecioUnitario()));
            dpFechaVencimiento.setValue(medicamentoSeleccionado.getFechaVencimiento());
            
            for (Proveedor proveedor : cbxProveedor.getItems()){
                if (proveedor.getId() == medicamentoSeleccionado.getIdProveedor()) {
                    cbxProveedor.setValue(proveedor);
                    break; 
                }
            }
        }
    }
    
    private void cargarProveedorComboBox(){
        ObservableList<Proveedor> listarProveedor = FXCollections.observableArrayList();
        try {
            CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_listarProveedores()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                listarProveedor.add(new Proveedor(
                    resultado.getInt(1),
                        resultado.getString(2),
                        resultado.getString(3),
                        resultado.getString(4),
                        resultado.getString(5)));
            }
        } catch (SQLException e) {
            System.out.println("Erro al listar proveedores");
            e.printStackTrace();
        }
        cbxProveedor.setItems(listarProveedor);
    }
    
    private ArrayList<Medicamento> listarMedicamentos() {
        ArrayList<Medicamento> medicamentos = new ArrayList<>();
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarMedicamentos()}";
            CallableStatement enunciado = conexion.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                medicamentos.add(new Medicamento(
                    resultado.getInt("ID"),
                    resultado.getString("NOMBRE"),
                    resultado.getString("DESCRIPCION"),
                    resultado.getInt("STOCK"),
                    resultado.getDouble("PRECIO"),
                    resultado.getDate("VENCIMIENTO").toLocalDate(),
                    resultado.getInt("PROVEEDOR")));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar compras: ");
            e.printStackTrace();
        }
        return medicamentos;
    }
    
    private Medicamento cargarModeloMedicamento() {
        // Operador ternario
        double total = 0.0;
        int stock = 0;
        int codigoMedicamento = txtIdMedicamento.getText().isEmpty() ? 0 : Integer.parseInt(txtIdMedicamento.getText());
        Proveedor Proveedor = cbxProveedor.getValue();
        
        return new Medicamento (codigoMedicamento, txtNombreMedicamento.getText(), txtDescripcion.getText(), 
                stock, total, dpFechaVencimiento.getValue(), Proveedor.getId());
    }

    public void agregarNuevoMedicamento() {
       if (txtNombreMedicamento.getText().isEmpty() || txtDescripcion.getText().isEmpty() 
                || txtStock.getText().isEmpty() || dpFechaVencimiento.getValue() == null || 
               txtPrecioUnitario.getText().isEmpty() || cbxProveedor.getValue() == null ){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar el Medicamento");
            alert.showAndWait();
        } else {
            medicamento = cargarModeloMedicamento();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{call sp_agregarMedicamento (?,?,?,?,?,?)}");
                    enunciado.setString(1, medicamento.getNombreMedicamento());
                    enunciado.setString(2, medicamento.getDescripcionMedicamento());
                    enunciado.setInt(3, medicamento.getStock());
                    enunciado.setDouble(4, Double.valueOf(medicamento.getPrecioUnitario()));
                    enunciado.setDate(5, Date.valueOf(medicamento.getFechaVencimiento()));
                    enunciado.setInt(6, medicamento.getIdProveedor());
                    cambiarOriginalMedicamento();
                    actualizarEstadoFormulario(false);
                    int registrosAgregados = enunciado.executeUpdate();
                if (registrosAgregados > 0) {
                    System.out.println("Medicamento Agregado correctamente");
                    cargarTablaMedicamento();
                }
            } catch (SQLException e) {
                System.out.println("Error al agregar Medicamento: " + e.getMessage());
            }
        }
    }

    public void editarMedicamento() {
        if (txtNombreMedicamento.getText().isEmpty() || txtDescripcion.getText().isEmpty() 
                || txtStock.getText().isEmpty() || dpFechaVencimiento.getValue() == null || 
               txtPrecioUnitario.getText().isEmpty() || cbxProveedor.getValue() == null ){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar el Medicamento");
            alert.showAndWait();
        } else {
            medicamento = cargarModeloMedicamento();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                        .prepareCall("{call sp_actualizarMedicamento(?,?,?,?,?,?,?)}");
                    enunciado.setInt(1, medicamento.getIdMedicamento());
                    enunciado.setString(2, medicamento.getNombreMedicamento());
                    enunciado.setString(3, medicamento.getDescripcionMedicamento());
                    enunciado.setInt(4, medicamento.getStock());
                    enunciado.setDouble(5, Double.valueOf(medicamento.getPrecioUnitario()));
                    enunciado.setDate(6, Date.valueOf(medicamento.getFechaVencimiento()));
                    enunciado.setInt(7, medicamento.getIdProveedor());
                enunciado.execute();
                cargarTablaMedicamento();
                cambiarOriginalMedicamento();
                actualizarEstadoFormulario(false);
                tablaMedicameto.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al editar Medicamento: ");
                e.printStackTrace();
            }
        }
    }

    public void eliminarCompra() {
         Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Eliminacion de Medicamento");
            alert.setHeaderText("Deceas eliminar este Medicamento");
            Optional<ButtonType> resultado = alert.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK){
            medicamento = tablaMedicameto.getSelectionModel().getSelectedItem();
            try {
                CallableStatement enucniado = Conexion.getInstancia().getConexion()
                        .prepareCall("{Call sp_eliminarMedicamento(?)}");
                enucniado.setInt(1, medicamento.getIdMedicamento());
                enucniado.execute();
                cargarTablaMedicamento();
                tablaMedicameto.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al eliminar Medicamento");
                e.printStackTrace();
            }
        }
    }

    public void limpiarFormulario() {
        txtIdMedicamento.clear();
        txtNombreMedicamento.clear();
        txtDescripcion.clear();
        txtStock.clear();
        txtPrecioUnitario.clear();
        dpFechaVencimiento.setValue(null);
        cbxProveedor.getSelectionModel().clearSelection();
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
                System.out.println("Guardar nueva compra");
                agregarNuevoMedicamento();
                break; 
                
            case EDITAR:
                System.out.println("Editar nueva compra");
                editarMedicamento();
                break;
        }
    }
    
    
    @FXML private void cambiarEdicionMedicamento(){
        cambiarGuardarCancelar();
        estadoActual = EstadoFormulario.EDITAR;
        actualizarEstadoFormulario(true);
    }
    @FXML private void cambiarCancelarEliminarMedicamento() {
        if (estadoActual == EstadoFormulario.NINGUNO) {
            eliminarCompra(); 
        } else if (estadoActual == EstadoFormulario.AGREGAR || estadoActual == EstadoFormulario.EDITAR){
            cambiarOriginalMedicamento();
            actualizarEstadoFormulario(false);
        }
    }
    
    private void cambiarGuardarCancelar() {
    btnNuevo.setText("Guardar");
    btnEliminar.setText("Cancelar");
    btnEditar.setDisable(true);
    }

    private void cambiarOriginalMedicamento() {
        btnNuevo.setText("Nuevo");
        btnEliminar.setText("Eliminar");
        btnEditar.setDisable(false);
        estadoActual = EstadoFormulario.NINGUNO;
    }
    
    private void actualizarEstadoFormulario(boolean activo){
        txtIdMedicamento.setDisable(true);
        txtNombreMedicamento.setDisable(!activo);
        txtDescripcion.setDisable(!activo);
        txtStock.setDisable(!activo);
        txtPrecioUnitario.setDisable(!activo);
        dpFechaVencimiento.setDisable(!activo);
        cbxProveedor.setDisable(!activo);
        tablaMedicameto.setDisable(activo);
        btnBuscar.setDisable(activo);
    }
    
    @FXML private void btnSiguienteAccion(){
        int total  = tablaMedicameto.getItems().size();
        int indice = tablaMedicameto.getSelectionModel().getSelectedIndex();
        if (total > 0 ) {
            int siguiente = (indice + 1) % total;
            tablaMedicameto.getSelectionModel().select(siguiente);
            cargarCompraFormulario();
        }
    }
    
    @FXML private void btnAnteriorAccion(){
        int total = tablaMedicameto.getItems().size();
        int indice = tablaMedicameto.getSelectionModel().getSelectedIndex();
        if (total > 0) {
            int anterior = (indice - 1 + total) % total;
            tablaMedicameto.getSelectionModel().select(anterior);
            cargarCompraFormulario();
        }
    }
    
    @FXML private void btnBuscarPorNombre(){
        ArrayList<Medicamento> resultadoBusqueda = new ArrayList<>();
        String nombreBuscado = txtBuscar.getText();
        for(Medicamento medicamento : listarMedicamentos()){
            if (medicamento.getNombreMedicamento().toLowerCase().contains(nombreBuscado.toLowerCase())) {
                resultadoBusqueda.add(medicamento);
            }
        }
        tablaMedicameto.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (resultadoBusqueda.isEmpty()) {
            tablaMedicameto.getSelectionModel().selectFirst();
        }
    }
    
    @FXML private void refrescarLIsta(ActionEvent evento) {
        txtBuscar.clear();
        tablaMedicameto.setItems(listaMedicamento);

   }
   
    @FXML private void irAProveedores(ActionEvent evento) {
        principal.getProveedorView();
   }
}
