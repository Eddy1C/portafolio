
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
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import org.eddytucubal.database.Conexion;
import org.eddytucubal.model.Cliente;
import org.eddytucubal.model.Mascota;
import org.eddytucubal.system.Main;

/**
 * FXML Controller class
 *
 * @author edy14
 */

public class MascotaController implements Initializable {
    
    private Main principal;
    private ObservableList<Mascota>listaMascotas;
    private Mascota mascota;
    private Cliente clientes;
    private enum EstadoFormulario{
        AGREGAR, EDITAR, ELIMINAR, NINGUNO;
    }
    EstadoFormulario estadoActual = EstadoFormulario.NINGUNO;
    
    @FXML private Button btnRegresar, btnAnterior, btnSiguiente, btnNuevo, btnEditar, btnEliminar, btnBuscar;
    @FXML private TableView<Mascota> tablaMascota;
    @FXML private TableColumn colIdMascota, colNombre, colEspecie, colRaza, colSexo, colFechaNacimiento, colPesoKg, colColor, colCliente ;
    @FXML private TextField txtIdMascota, txtNombre, txtEspecie, txtRaza, txtColor, txtBuscar;
    @FXML private DatePicker dpFechaNacimiento;
    @FXML private ComboBox<Cliente> cbxCliente;
    @FXML private RadioButton rbMacho, rbHembra; 
    @FXML private  Spinner<Double> spnPesoKg; 

    public void setPrincipal(Main principal) {
        this.principal = principal;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        configuraraSpinner();
        cargarTablaMascotas();
        cargarClienteComboBox();
        tablaMascota.setOnMouseClicked(event -> cargarMascotasFormulario());
        actualizarEstadoFormulario(false);
        
    }

    private void configurarColumnas() {
        colIdMascota.setCellValueFactory(new PropertyValueFactory<Mascota, Integer>("idMascota"));
        colNombre.setCellValueFactory(new PropertyValueFactory<Mascota, String>("nombre"));
        colEspecie.setCellValueFactory(new PropertyValueFactory<Mascota, String>("especie"));
        colRaza.setCellValueFactory(new PropertyValueFactory<Mascota, String>("raza"));
        colSexo.setCellValueFactory(new PropertyValueFactory<Mascota, String>("sexo"));
        colFechaNacimiento.setCellValueFactory(new PropertyValueFactory<Mascota, LocalDate>("fechaNacimiento"));
        colColor.setCellValueFactory(new PropertyValueFactory<Mascota, String>("color"));
        colPesoKg.setCellValueFactory(new PropertyValueFactory<Mascota, Double>("pesoKg"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("idCliente"));
    }

     private void configuraraSpinner(){
        SpinnerValueFactory<Double> valoresDecimales = new SpinnerValueFactory.DoubleSpinnerValueFactory(0, 100, 5, 0.25);
        // minimo, maxiimo, por defecto, con paso;
        spnPesoKg.setValueFactory(valoresDecimales);
    }
     
    private void cargarTablaMascotas() {
        listaMascotas = FXCollections.observableArrayList(listarMascotas());
        tablaMascota.setItems(listaMascotas);
        tablaMascota.getSelectionModel().selectFirst();
        cargarMascotasFormulario();
    }
    
    public void cargarMascotasFormulario() {
        Mascota mascotaSeleccionada = tablaMascota.getSelectionModel().getSelectedItem();
        if (mascotaSeleccionada != null) {
            txtIdMascota.setText(String.valueOf(mascotaSeleccionada.getIdMascota()));
            txtNombre.setText(mascotaSeleccionada.getNombre());
            txtEspecie.setText(mascotaSeleccionada.getEspecie());
            txtRaza.setText(mascotaSeleccionada.getRaza());
            dpFechaNacimiento.setValue(mascotaSeleccionada.getFechaNacimiento());
            txtColor.setText(mascotaSeleccionada.getColor());
            spnPesoKg.getValueFactory().setValue(mascotaSeleccionada.getPesoKg());
            for (Cliente cliente : cbxCliente.getItems()){
                if (cliente.getId() == mascotaSeleccionada.getIdCliente()) {
                    cbxCliente.setValue(cliente);
                    break; 
                }
            }
            if (mascotaSeleccionada.getSexo() == "Macho") {
                rbMacho.setSelected(true);
            } else {
                rbHembra.setSelected(true);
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
    private ArrayList<Mascota> listarMascotas() {
        ArrayList<Mascota> mascotas = new ArrayList<>();
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            String sql = "{call sp_listarMascotas()}";
            CallableStatement enunciado = conexion.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
                mascotas.add(new Mascota(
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
            System.out.println("Error al listar mascotas: ");
            e.printStackTrace();
        }
        return mascotas;
    }

    private ArrayList<Mascota> listarClientes() {
        ArrayList<Mascota> mascotas = new ArrayList<>();
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            String sql ="{call sp_listarMascotas()}";
            CallableStatement enunciado = conexion.prepareCall(sql);
            ResultSet resultado = enunciado.executeQuery();
            while (resultado.next()) {
               mascotas.add(new Mascota(
                        resultado.getInt(1),
                        resultado.getString(2),
                        resultado.getString(3),
                        resultado.getString(4),
                        resultado.getString(5),
                        resultado.getDate(6).toLocalDate(),
                        resultado.getString(7),
                        resultado.getDouble(8),
                        resultado.getInt(9)));
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar: " + e.getMessage());
        }
        return mascotas;
    }
    
    private Mascota cargarModeloMascota() {
        // Operador ternario
        int codigoMascota = txtIdMascota.getText().isEmpty() ? 0 : Integer.parseInt(txtIdMascota.getText());
        Cliente clienteSeleccionado = cbxCliente.getValue();
        String sexo = rbMacho.isSelected() ? "Macho" : "Hembra";
        
        return new Mascota(codigoMascota, txtNombre.getText(), txtEspecie.getText(), 
            txtRaza.getText(), sexo, dpFechaNacimiento.getValue(), txtColor.getText(),
            spnPesoKg.getValueFactory().getValue(), clienteSeleccionado.getId());
    }
    
     public boolean existeMascotaGuardar(String nombre, String especie, String raza, RadioButton sexo, LocalDate nacimiento) {
         String sexoTxt = sexo.getText();
        for (Mascota mascota : listarMascotas()) {
            if (mascota.getNombre().equalsIgnoreCase(nombre) &&
                mascota.getEspecie().equalsIgnoreCase(especie) &&
                mascota.getRaza().equalsIgnoreCase(raza) && 
                mascota.getSexo().equalsIgnoreCase(sexoTxt) && 
                mascota.getFechaNacimiento().equals(nacimiento)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean existeMascotaEditar(String nombre, String especie, String raza, RadioButton sexo, 
            LocalDate nacimiento, int codigoMascota) {
        String sexoTxt = sexo.getText();
        for (Mascota mascota : listarMascotas()) {
            if (mascota.getIdMascota() != codigoMascota){
                if (mascota.getNombre().equalsIgnoreCase(nombre) &&
                    mascota.getEspecie().equalsIgnoreCase(especie) &&
                    mascota.getRaza().equalsIgnoreCase(raza) && 
                    mascota.getSexo().equalsIgnoreCase(sexoTxt) && 
                    mascota.getFechaNacimiento().equals(nacimiento)) {
                    return true;
                }
            }    
        }
        return false;
    }

    public void agregarNuevaMascota() {
        if (txtNombre.getText().isEmpty() || txtEspecie.getText().isEmpty() 
                || txtRaza.getText().isEmpty() || !rbMacho.isSelected() && !rbHembra.isSelected()
                || dpFechaNacimiento.getValue() == null || txtColor.getText().isEmpty()
                || spnPesoKg.getValue() == null || cbxCliente.getValue() == null ){
            // Crear una alerta de advertencia si falta algún campo
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Mascota");
            alert.showAndWait();
        } else if (existeMascotaGuardar( txtNombre.getText(),
            txtEspecie.getText(),
            txtRaza.getText(),
            rbMacho.isSelected() ? rbMacho : rbHembra,
            dpFechaNacimiento.getValue())){
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Duplicado");
            alerta.setHeaderText("Esta Mascota ya existe");
            alerta.setContentText("Ya hay una Mascota con el mismo nombre, especie, raza,"
                    + "sexo y fecha de Nacimiento");
            alerta.showAndWait();
            return;
        } else {
            mascota = cargarModeloMascota();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                    .prepareCall("{call sp_agregarMascota(?,?,?,?,?,?,?,?)}");
                enunciado.setString(1, mascota.getNombre());
                enunciado.setString(2, mascota.getEspecie());
                enunciado.setString(3, mascota.getRaza());
                enunciado.setString(4, mascota.getSexo());
                enunciado.setDate(5, Date.valueOf(mascota.getFechaNacimiento()));
                enunciado.setString(6, mascota.getColor());
                enunciado.setDouble(7, Double.valueOf(mascota.getPesoKg()));
                enunciado.setInt(8, mascota.getIdCliente());
                cambiarOriginalMascota();
                actualizarEstadoFormulario(false);
                int registrosAgregados = enunciado.executeUpdate();
                if (registrosAgregados > 0) {
                    System.out.println("Mascota Agregada correctamente");
                    cargarTablaMascotas();
                    // tablaMascota.getSelectionModel().selectFirst();
                }
            } catch (SQLException e) {
                System.out.println("Error al agregar mascota: " + e.getMessage());
            }
        }
    }

    public void editarMascota() {
        if (txtNombre.getText().isEmpty() || txtEspecie.getText().isEmpty() 
                || txtRaza.getText().isEmpty() || !rbMacho.isSelected() && !rbHembra.isSelected()
                || dpFechaNacimiento.getValue() == null || txtColor.getText().isEmpty()
                || spnPesoKg.getValue() == null || cbxCliente.getValue() == null ){
            // Crear una alerta de advertencia si falta algún campo
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Por favor, llena todos los campos");
            alert.setContentText("Debe completar todos los campos antes de agregar la Mascota");
            alert.showAndWait();
        } else if (existeMascotaEditar(txtNombre.getText(),
            txtEspecie.getText(),
            txtRaza.getText(),
            rbMacho.isSelected() ? rbMacho : rbHembra,
            dpFechaNacimiento.getValue(), 
            Integer.parseInt(txtIdMascota.getText()))){
            Alert alerta = new Alert(AlertType.WARNING);
            alerta.setTitle("Duplicado");
            alerta.setHeaderText("Esta Mascota ya existe");
            alerta.setContentText("Ya hay una Mascota con el mismo nombre, especie, raza,"
                    + "sexo y fecha de Nacimiento");
            alerta.showAndWait();
            return;
        } else {    
            mascota = cargarModeloMascota();
            try {
                CallableStatement enunciado = Conexion.getInstancia().getConexion()
                        .prepareCall("{call sp_actualizarMascota(?,?,?,?,?,?,?,?,?)}");
                enunciado.setInt(1, mascota.getIdMascota());
                enunciado.setString(2, mascota.getNombre());
                enunciado.setString(3, mascota.getEspecie());
                enunciado.setString(4, mascota.getRaza());
                enunciado.setString(5, mascota.getSexo());
                enunciado.setDate(6, Date.valueOf(mascota.getFechaNacimiento()));
                enunciado.setString(7, mascota.getColor());
                enunciado.setDouble(8, Double.valueOf(mascota.getPesoKg()));
                enunciado.setInt(9, mascota.getIdCliente());
                enunciado.execute();
                cargarTablaMascotas();
                cambiarOriginalMascota();
                actualizarEstadoFormulario(false);
                tablaMascota.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al editar mascota: ");
                e.printStackTrace();
            }
        }
    }

    public void eliminarMascota() {
         Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Eliminacion de Mascota");
            alert.setHeaderText("Deceas eliminar esta Mascota");
            Optional<ButtonType> resultado = alert.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK){
        mascota = tablaMascota.getSelectionModel().getSelectedItem();
            try {
                CallableStatement enucniado = Conexion.getInstancia().getConexion()
                        .prepareCall("{Call sp_eliminarMascota(?)}");
                enucniado.setInt(1, mascota.getIdMascota());
                enucniado.execute();
                cargarTablaMascotas();
                tablaMascota.getSelectionModel().selectFirst();
            } catch (SQLException e) {
                System.out.println("Error al eliminar Mascota");
                e.printStackTrace();
            }
        }
    }

    public void limpiarFormulario() {
        txtIdMascota.clear();
        txtNombre.clear();
        txtEspecie.clear();
        txtRaza.clear();
        dpFechaNacimiento.setValue(null);
        txtColor.clear();
        rbHembra.setSelected(false);
        rbMacho.setSelected(false);
        cbxCliente.getSelectionModel().clearSelection();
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
                System.out.println("Guardar nueva Mascota");
                agregarNuevaMascota();
                break; 
                
            case EDITAR:
                System.out.println("Editar nueva mascota");
                editarMascota();
                break;
        }
    }
    
    
    @FXML private void cambiarEdicionMascota(){
        cambiarGuardarCancelar();
        estadoActual = EstadoFormulario.EDITAR;
        actualizarEstadoFormulario(true);
    }
    @FXML private void cambiarCancelarEliminarMascota() {
        if (estadoActual == EstadoFormulario.NINGUNO) {
            eliminarMascota(); 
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
        txtIdMascota.setDisable(true);
        txtNombre.setDisable(!activo);
        txtEspecie.setDisable(!activo);
        txtRaza.setDisable(!activo);
        dpFechaNacimiento.setDisable(!activo);
        txtColor.setDisable(!activo);
        spnPesoKg.setDisable(!activo);
        cbxCliente.setDisable(!activo);
        rbHembra.setDisable(!activo);
        rbMacho.setDisable(!activo);
        
        tablaMascota.setDisable(activo);
        btnBuscar.setDisable(activo);
        txtBuscar.setDisable(activo);
    }
    
    @FXML private void btnSiguienteAccion(){
        int total  = tablaMascota.getItems().size();
        int indice = tablaMascota.getSelectionModel().getSelectedIndex();
        if (total > 0 ) {
            int siguiente = (indice + 1) % total;
            tablaMascota.getSelectionModel().select(siguiente);
            cargarMascotasFormulario();
        }
    }
    
    @FXML private void btnAnteriorAccion(){
        int total = tablaMascota.getItems().size();
        int indice = tablaMascota.getSelectionModel().getSelectedIndex();
        if (total > 0) {
            int anterior = (indice - 1 + total) % total;
            tablaMascota.getSelectionModel().select(anterior);
            cargarMascotasFormulario();
        }
    }
    
    @FXML private void buscarPorNombre(ActionEvent evento){
        String nombre  = txtBuscar.getText().toLowerCase();
        ArrayList<Mascota> resultadoBusqueda = new ArrayList<>();
        for (Mascota mascota : listaMascotas ){
            if (mascota.getNombre().toLowerCase().contains(nombre)) {
                resultadoBusqueda.add(mascota);
            }
        }
        tablaMascota.setItems(FXCollections.observableArrayList(resultadoBusqueda));
        if (!resultadoBusqueda.isEmpty()) {
            tablaMascota.getSelectionModel().selectFirst();
        }
    }
    
    @FXML private void refrescarLIsta(ActionEvent evento) {
        txtBuscar.clear();
        tablaMascota.setItems(listaMascotas);

   }
   
    @FXML private void irAClientes(ActionEvent evento) {
        principal.getClienteView();
   }
    
}