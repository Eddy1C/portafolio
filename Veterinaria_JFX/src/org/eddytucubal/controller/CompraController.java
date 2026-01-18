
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
import org.eddytucubal.model.Compra;
import org.eddytucubal.model.Proveedor;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author edy14
 */
public class CompraController implements Initializable {
    private Main principal;
    private ObservableList<Compra>listaCompra;
    private Compra compra;
    private Proveedor proveedor;
    private enum EstadoFormulario{
        AGREGAR, EDITAR, ELIMINAR, NINGUNO;
    }
    EstadoFormulario estadoActual = EstadoFormulario.NINGUNO;
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar;
    @FXML private TableView<Compra> tablaCompra;
    @FXML private TableColumn colIdCompra, colFechaCompra, colTotal, colDetalle, colProveedor ;
    @FXML private TextField txtIdCompra, txtTotal, txtDetalle;
    @FXML private DatePicker dpFechaCompra, dpBuscar;
    @FXML private ComboBox<Proveedor> cbxProveedor;

    public void setPrincipal(Main principal) {
        this.principal = principal;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        cargarTablaCompra();
        cargarProveedorComboBox();
        tablaCompra.setOnMouseClicked(event -> cargarCompraFormulario());
        actualizarEstadoFormulario(false);
        
    }

    private void configurarColumnas() {
        colIdCompra.setCellValueFactory(new PropertyValueFactory<Compra, Integer>("idCompra"));
        colFechaCompra.setCellValueFactory(new PropertyValueFactory<Compra, LocalDate>("fechaCompra"));
        colTotal.setCellValueFactory(new PropertyValueFactory<Compra, String>("totalCompra"));
        colDetalle.setCellValueFactory(new PropertyValueFactory<Compra, String>("detalleCompra"));
        colProveedor.setCellValueFactory(new PropertyValueFactory<Compra, Integer>("idProveedor"));
    }


    private void cargarTablaCompra() {
        listaCompra = FXCollections.observableArrayList(listarCompras());
        tablaCompra.setItems(listaCompra);
        tablaCompra.getSelectionModel().selectFirst();
        cargarCompraFormulario();
    }
    
    public void cargarCompraFormulario() {
        Compra mascotaSeleccionada = tablaCompra.getSelectionModel().getSelectedItem();
        if (mascotaSeleccionada != null) {
            txtIdCompra.setText(String.valueOf(mascotaSeleccionada.getIdCompra()));
            dpFechaCompra.setValue(mascotaSeleccionada.getFechaCompra());
            txtTotal.setText(String.valueOf(mascotaSeleccionada.getTotalCompra()));
            txtDetalle.setText(mascotaSeleccionada.getDetalleCompra());
            
            for (Proveedor proveedor : cbxProveedor.getItems()){
                if (proveedor.getId() == mascotaSeleccionada.getIdProveedor()) {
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
    
    private ArrayList<Compra> listarCompras() {
        ArrayList<Compra> compras = new ArrayList<>();
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarCompras()}";
            CallableStatement enunciado = conexion.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                compras.add(new Compra(
                    resultado.getInt("ID"),
                    resultado.getDate("FECHA").toLocalDate(),
                    resultado.getDouble("TOTAL"),
                    resultado.getString("DETALLE"),
                    resultado.getInt("PROVEEDOR")));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar compras: ");
            e.printStackTrace();
        }
        return compras;
    }
    
    private Compra cargarModeloCompra() {
        // Operador ternario
        double total = 0.0;
        int codigoCompra = txtIdCompra.getText().isEmpty() ? 0 : Integer.parseInt(txtIdCompra.getText());
        Proveedor clienteProveedor = cbxProveedor.getValue();
        
        return new Compra (codigoCompra, dpFechaCompra.getValue(), total, 
                txtDetalle.getText(), clienteProveedor.getId());
    }

    public void agregarNuevaCompra() {
        if (txtTotal.getText().isEmpty() || txtDetalle.getText().isEmpty() || dpFechaCompra.getValue() == null || 
                cbxProveedor.getValue() == null ){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Compra");
            alert.showAndWait();
        } else {
            compra = cargarModeloCompra();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{call sp_agregarCompra(?,?,?,?)}");
                    enunciado.setDate(1, Date.valueOf(compra.getFechaCompra()));
                    enunciado.setDouble(2, Double.valueOf(compra.getTotalCompra()));
                    enunciado.setString(3, compra.getDetalleCompra());
                    enunciado.setInt(4, compra.getIdProveedor());
                    cambiarOriginalCompra();
                    actualizarEstadoFormulario(false);
                    int registrosAgregados = enunciado.executeUpdate();
                if (registrosAgregados > 0) {
                    System.out.println("Compra Agregada correctamente");
                    cargarTablaCompra();
                }
            } catch (SQLException e) {
                System.out.println("Error al agregar Compra: " + e.getMessage());
            }
        }
    }

    public void editarCompra() {
        if (txtTotal.getText().isEmpty() || txtDetalle.getText().isEmpty() || dpFechaCompra.getValue() == null || 
                cbxProveedor.getValue() == null ){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Compra");
            alert.showAndWait();
        } else {    
            compra = cargarModeloCompra();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                        .prepareCall("{call sp_actualizarCompra(?,?,?,?,?)}");
                enunciado.setInt(1, compra.getIdCompra());
                enunciado.setDate(2, Date.valueOf(compra.getFechaCompra()));
                enunciado.setDouble(3, Double.valueOf(compra.getTotalCompra()));
                enunciado.setString(4, compra.getDetalleCompra());
                enunciado.setInt(5, compra.getIdProveedor());
                enunciado.execute();
                cargarTablaCompra();
                cambiarOriginalCompra();
                actualizarEstadoFormulario(false);
                tablaCompra.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al editar Compra: ");
                e.printStackTrace();
            }
        }
    }

    public void eliminarCompra() {
         Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Eliminacion de Compra");
            alert.setHeaderText("Deceas eliminar esta Compra");
            Optional<ButtonType> resultado = alert.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK){
            compra = tablaCompra.getSelectionModel().getSelectedItem();
            try {
                CallableStatement enucniado = Conexion.getInstancia().getConexion()
                        .prepareCall("{Call sp_eliminarCompra(?)}");
                enucniado.setInt(1, compra.getIdCompra());
                enucniado.execute();
                cargarTablaCompra();
                tablaCompra.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al eliminar Mascota");
                e.printStackTrace();
            }
        }
    }

    public void limpiarFormulario() {
        txtIdCompra.clear();
        dpFechaCompra.setValue(null);
        txtTotal.clear();
        txtDetalle.clear();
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
                agregarNuevaCompra();
                break; 
                
            case EDITAR:
                System.out.println("Editar nueva compra");
                editarCompra();
                break;
        }
    }
    
    
    @FXML private void cambiarEdicionCompra(){
        cambiarGuardarCancelar();
        estadoActual = EstadoFormulario.EDITAR;
        actualizarEstadoFormulario(true);
    }
    @FXML private void cambiarCancelarEliminarCompra() {
        if (estadoActual == EstadoFormulario.NINGUNO) {
            eliminarCompra(); 
        } else if (estadoActual == EstadoFormulario.AGREGAR || estadoActual == EstadoFormulario.EDITAR){
            cambiarOriginalCompra();
            actualizarEstadoFormulario(false);
        }
    }
    
    private void cambiarGuardarCancelar() {
    btnNuevo.setText("Guardar");
    btnEliminar.setText("Cancelar");
    btnEditar.setDisable(true);
    }

    private void cambiarOriginalCompra() {
        btnNuevo.setText("Nuevo");
        btnEliminar.setText("Eliminar");
        btnEditar.setDisable(false);
        estadoActual = EstadoFormulario.NINGUNO;
    }
    
    private void actualizarEstadoFormulario(boolean activo){
        txtIdCompra.setDisable(true);
        dpFechaCompra.setDisable(!activo);
        txtTotal.setDisable(!activo);
        txtDetalle.setDisable(!activo);
        cbxProveedor.setDisable(!activo);
        tablaCompra.setDisable(activo);
        btnBuscar.setDisable(activo);
    }
    
    @FXML private void btnSiguienteAccion(){
        int total  = tablaCompra.getItems().size();
        int indice = tablaCompra.getSelectionModel().getSelectedIndex();
        if (total > 0 ) {
            int siguiente = (indice + 1) % total;
            tablaCompra.getSelectionModel().select(siguiente);
            cargarCompraFormulario();
        }
    }
    
    @FXML private void btnAnteriorAccion(){
        int total = tablaCompra.getItems().size();
        int indice = tablaCompra.getSelectionModel().getSelectedIndex();
        if (total > 0) {
            int anterior = (indice - 1 + total) % total;
            tablaCompra.getSelectionModel().select(anterior);
            cargarCompraFormulario();
        }
    }
    
    @FXML private void buscarPorFecha(ActionEvent evento){
        LocalDate fecha  = dpBuscar.getValue();
        ArrayList<Compra> resultadoBusqueda = new ArrayList<>();
        for (Compra compra : listarCompras()){
            if (compra.getFechaCompra().equals(fecha)) {
                resultadoBusqueda.add(compra);
            }
        }
        tablaCompra.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (!resultadoBusqueda.isEmpty()) {
            tablaCompra.getSelectionModel().selectFirst();
        }
    } 
    
    @FXML private void refrescarLIsta(ActionEvent evento) {
        dpBuscar.setValue(null);
        tablaCompra.setItems(listaCompra);

   }
   
    @FXML private void irAProveedor(ActionEvent evento) {
        principal.getProveedorView();
   }
}
