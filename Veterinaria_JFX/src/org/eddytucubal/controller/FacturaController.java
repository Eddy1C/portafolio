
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
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import org.eddytucubal.database.Conexion;
import org.eddytucubal.model.Cliente;
import org.eddytucubal.model.Empleado;
import org.eddytucubal.model.Factura;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author edy14
 */
public class FacturaController implements Initializable {

    private Main principal;
    private ObservableList<Factura>listaFacturas;
    private Factura factura;
    private Cliente clientes;
    private Empleado empleados;
    private enum EstadoFormulario{
        AGREGAR, EDITAR, ELIMINAR, NINGUNO;
    }
    EstadoFormulario estadoActual = EstadoFormulario.NINGUNO;
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar;
    @FXML private TableView<Factura> tablaFactura;
    @FXML private TableColumn colIdFactura, colFechaEmision, colTotal, colMetodoPago, colCliente, colEmpleado ;
    @FXML private TextField txtIdFactura, txtTotal;
    @FXML private DatePicker dpFechaEmision, dpBuscar;
    @FXML private ComboBox<Cliente> cbxCliente;
    @FXML private ComboBox<Empleado> cbxEmpleado;
    @FXML private RadioButton rbTarjeta, rbEfectivo, rbTransferencia, rbCheque;

    public void setPrincipal(Main principal) {
        this.principal = principal;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        cargarTablaFactura();
        cargarClienteComboBox();
        cargarEmpleadoComboBox();
        tablaFactura.setOnMouseClicked(event -> cargarFacturaFormulario());
        actualizarEstadoFormulario(false);
        
    }

    private void configurarColumnas() {
        colIdFactura.setCellValueFactory(new PropertyValueFactory<Factura, Integer>("idFactura"));
        colFechaEmision.setCellValueFactory(new PropertyValueFactory<Factura, LocalDate>("fechaEmision"));
        colTotal.setCellValueFactory(new PropertyValueFactory<Factura, Double>("total"));
        colMetodoPago.setCellValueFactory(new PropertyValueFactory<Factura, String>("metodoPago"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("idCliente"));
        colEmpleado.setCellValueFactory(new PropertyValueFactory<Factura, Integer>("idEmpleado"));
    }
     
    private void cargarTablaFactura() {
        listaFacturas = FXCollections.observableArrayList(listarFacturas());
        tablaFactura.setItems(listaFacturas);
        tablaFactura.getSelectionModel().selectFirst();
        cargarFacturaFormulario();
    }
    
    public void cargarFacturaFormulario() {
        Factura facturaSeleccionada = tablaFactura.getSelectionModel().getSelectedItem();
        if (facturaSeleccionada != null) {
            txtIdFactura.setText(String.valueOf(facturaSeleccionada.getIdFactura()));
            dpFechaEmision.setValue(facturaSeleccionada.getFechaEmision());
            txtTotal.setText(String.valueOf(facturaSeleccionada.getTotal()));
            // Cliente 
            for (Cliente cliente : cbxCliente.getItems()){
                if (cliente.getId() == facturaSeleccionada.getIdCliente()) {
                    cbxCliente.setValue(cliente);
                    break; 
                }
            }
            
            // Empleado
            for (Empleado empleado : cbxEmpleado.getItems()){
                if (empleado.getId() == facturaSeleccionada.getIdEmpleado()) {
                    cbxEmpleado.setValue(empleado);
                }
            }
            
            if (facturaSeleccionada.getMetodoPago()== "Tarjeta") {
                rbTarjeta.setSelected(true);
            } else if (facturaSeleccionada.getMetodoPago() == "Efectivo"){
                rbEfectivo.setSelected(true);
            } else if (facturaSeleccionada.getMetodoPago() == "Transferencia"){
                rbTransferencia.setSelected(true);
            } else {
                rbCheque.setSelected(true);
            }
        }
    }
    
    private void cargarClienteComboBox(){
        ObservableList<Cliente> listarClientes = FXCollections.observableArrayList();
        try {
            CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_ListarClientes()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                listarClientes.add(new Cliente(
                    resultado.getInt(1),
                        resultado.getString(2),
                        resultado.getString(3),
                        resultado.getString(4),
                        resultado.getString(5),
                        resultado.getString(6),
                        resultado.getDate(7).toLocalDate()));
                    
            }
        } catch (SQLException e) {
            System.out.println("Erro al listar clientes");
            e.printStackTrace();
        }
        cbxCliente.setItems(listarClientes);
    }
    
    private void cargarEmpleadoComboBox(){
        ObservableList<Empleado> listarEmpleados = FXCollections.observableArrayList();
        try {
            CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{Call sp_listarEmpleados()}");
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                listarEmpleados.add(new Empleado(
                    resultado.getInt(1),
                        resultado.getString(2),
                        resultado.getString(3),
                        resultado.getString(4),
                        resultado.getString(5),
                        resultado.getString(6)));
                    
            }
        } catch (SQLException e) {
            System.out.println("Erro al listar Empleados");
            e.printStackTrace();
        }
        cbxEmpleado.setItems(listarEmpleados);
    }
    
    private ArrayList<Factura> listarFacturas() {
        ArrayList<Factura> facturas = new ArrayList<>();
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarFacturas()}";
            CallableStatement enunciado = conexion.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                facturas.add(new Factura(
                    resultado.getInt("ID"),
                    resultado.getDate("FECHA").toLocalDate(),
                    resultado.getDouble("TOTAL"),
                    resultado.getString("METODO DE PAGO"),
                    resultado.getInt("CLIENTE"),
                    resultado.getInt("EMPLEADO")));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar mascotas: ");
            e.printStackTrace();
        }
        return facturas;
    }
    
    private Factura cargarModeloFactura() {
        double total = Double.parseDouble(txtTotal.getText());
        int codigoFactura = txtIdFactura.getText().isEmpty() ? 0 : Integer.parseInt(txtIdFactura.getText());
        Cliente clienteSeleccionado = cbxCliente.getValue();
        Empleado empleadoSeleccionado = cbxEmpleado.getValue();
        
         String metodoPago = "";
        if (rbTarjeta.isSelected()) {
            metodoPago = "Tarjeta";
        } else if (rbEfectivo.isSelected()) {
            metodoPago = "Efectivo";
        } else if (rbTransferencia.isSelected()) {
            metodoPago = "Transferencia";
        } else if (rbCheque.isSelected()){
            metodoPago = "Cheque";
        }
        
        return new Factura(codigoFactura, dpFechaEmision.getValue(), total, metodoPago,  
                clienteSeleccionado.getId(), empleadoSeleccionado.getId());
    }
    
    

    public void agregarNuevaMascota() {
        if (dpFechaEmision.getValue() == null || txtTotal.getText().isEmpty() || !rbTarjeta.isSelected() 
                && !rbEfectivo.isSelected() && !rbTransferencia.isSelected() && !rbCheque.isSelected() 
                || cbxCliente.getValue() == null || cbxEmpleado.getValue() == null ){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Factura");
            alert.showAndWait();
        } else {
            factura = cargarModeloFactura();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{call sp_agregarFactura(?,?,?,?,?)}");
                enunciado.setDate(1, Date.valueOf(factura.getFechaEmision()));
                enunciado.setDouble(2, Double.valueOf(factura.getTotal()));
                enunciado.setString(3, factura.getMetodoPago());
                enunciado.setInt(4, factura.getIdCliente());
                enunciado.setInt(5, factura.getIdEmpleado());
                cambiarOriginalMascota();
                actualizarEstadoFormulario(false);
                int registrosAgregados = enunciado.executeUpdate();
                if (registrosAgregados > 0) {
                    System.out.println("Factura Agregada correctamente");
                    cargarTablaFactura();
                }
            } catch (SQLException e) {
                System.out.println("Error al agregar Factura: " + e.getMessage());
            }
        }
    }

    public void editarFactura() {
        if (dpFechaEmision.getValue() == null || txtTotal.getText().isEmpty() || !rbTarjeta.isSelected() 
                && !rbEfectivo.isSelected() && !rbTransferencia.isSelected() && !rbCheque.isSelected() 
                || cbxCliente.getValue() == null || cbxEmpleado.getValue() == null ){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de editar la Factura");
            alert.showAndWait();
        } else {    
            factura = cargarModeloFactura();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                        .prepareCall("{call sp_actualizarFactura(?,?,?,?,?,?)}");
                enunciado.setInt(1, factura.getIdFactura());
                enunciado.setDate(2, Date.valueOf(factura.getFechaEmision()));
                enunciado.setDouble(3, Double.valueOf(factura.getTotal()));
                enunciado.setString(4, factura.getMetodoPago());
                enunciado.setInt(5, factura.getIdCliente());
                enunciado.setInt(6, factura.getIdEmpleado());
                enunciado.execute();
                cargarTablaFactura();
                cambiarOriginalMascota();
                actualizarEstadoFormulario(false);
                tablaFactura.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al editar Factura: ");
                e.printStackTrace();
            }
        }
    }

    public void eliminarFactura() {
         Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Eliminacion");
            alert.setHeaderText("Deceas eliminar esta Factura");
            Optional<ButtonType> resultado = alert.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK){
        factura = tablaFactura.getSelectionModel().getSelectedItem();
            try {
                CallableStatement enucniado = Conexion.getInstancia().getConexion()
                        .prepareCall("{Call sp_eliminarFactura(?)}");
                enucniado.setInt(1, factura.getIdFactura());
                enucniado.execute();
                cargarTablaFactura();
                tablaFactura.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al eliminar Factura");
                e.printStackTrace();
            }
        }
    }

    public void limpiarFormulario() {
        txtIdFactura.clear();
        dpFechaEmision.setValue(null);
        txtTotal.clear();
        rbEfectivo.setSelected(false);
        rbTarjeta.setSelected(false);
        rbTransferencia.setSelected(false);
        rbCheque.setSelected(false);
        cbxCliente.getSelectionModel().clearSelection();
        cbxEmpleado.getSelectionModel().clearSelection();
    }
    
    public void regresarActionEvent(ActionEvent evento){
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
                System.out.println("Guardar nueva Factura");
                agregarNuevaMascota();
                break; 
                
            case EDITAR:
                System.out.println("Editar nueva Factura");
                editarFactura();
                break;
        }
    }
    
    
    @FXML private void cambiarEdicionFactura(){
        cambiarGuardarCancelar();
        estadoActual = EstadoFormulario.EDITAR;
        actualizarEstadoFormulario(true);
    }
    @FXML private void cambiarCancelarEliminarFactura() {
        if (estadoActual == EstadoFormulario.NINGUNO) {
            eliminarFactura(); 
        } else if (estadoActual == EstadoFormulario.AGREGAR || estadoActual == EstadoFormulario.EDITAR){
            cambiarOriginalMascota();
            actualizarEstadoFormulario(false);
        }
    }
    
    private void cambiarGuardarCancelar() {
    btnNuevo.setText("Guardar");
    btnEliminar.setText("Cancelar");
    btnEditar.setDisable(true);
    }

    private void cambiarOriginalMascota() {
        btnNuevo.setText("Nuevo");
        btnEliminar.setText("Eliminar");
        btnEditar.setDisable(false);
        estadoActual = EstadoFormulario.NINGUNO;
    }
    
    private void actualizarEstadoFormulario(boolean activo){
        txtIdFactura.setDisable(true);
        dpFechaEmision.setDisable(!activo);
        txtTotal.setDisable(!activo);
        cbxCliente.setDisable(!activo);
        cbxEmpleado.setDisable(!activo);
        rbEfectivo.setDisable(!activo);
        rbTarjeta.setDisable(!activo);
        rbTransferencia.setDisable(!activo);
        rbCheque.setDisable(!activo);
        tablaFactura.setDisable(activo);
    }
    
    @FXML private void btnSiguienteAccion(){
        int total  = tablaFactura.getItems().size();
        int indice = tablaFactura.getSelectionModel().getSelectedIndex();
        if (total > 0 ) {
            int siguiente = (indice + 1) % total;
            tablaFactura.getSelectionModel().select(siguiente);
            cargarFacturaFormulario();
        }
    }
    
    @FXML private void btnAnteriorAccion(){
        int total = tablaFactura.getItems().size();
        int indice = tablaFactura.getSelectionModel().getSelectedIndex();
        if (total > 0) {
            int anterior = (indice - 1 + total) % total;
            tablaFactura.getSelectionModel().select(anterior);
            cargarFacturaFormulario();
        }
    }
    
     @FXML private void buscarPorFecha(ActionEvent evento){
        LocalDate fecha  = dpBuscar.getValue();
        ArrayList<Factura> resultadoBusqueda = new ArrayList<>();
        for (Factura factura : listaFacturas ){
            if (factura.getFechaEmision().equals(fecha)) {
                resultadoBusqueda.add(factura);
            }
        }
        tablaFactura.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (!resultadoBusqueda.isEmpty()) {
            tablaFactura.getSelectionModel().selectFirst();
        }
    }
     
     @FXML private void refrescarLIsta(ActionEvent evento) {
        dpBuscar.setValue(null);
        tablaFactura.setItems(listaFacturas);

   }
   
    @FXML private void irACliente(ActionEvent evento) {
        principal.getClienteView();
   }
    
    @FXML private void irAEmpleado(ActionEvent evento) {
        principal.getEmpleadoView();
   }
}
